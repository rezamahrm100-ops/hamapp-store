package ir.hamapp.store;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.ProgressBar;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.net.ssl.HttpsURLConnection;

/**
 * Embedded consent-based Android installer: verified APK -> OS PackageInstaller.
 *
 * Never installs directly from a search result. Source repository index must
 * already be JAR-signature-verified and the APK digest and manifest signing
 * certificate must both match the entry in that signed index.
 */
public final class EmbeddedApkInstaller {
    static final long MAX_APK_BYTES = 512L * 1024 * 1024;
    private static final AtomicBoolean ACTIVE = new AtomicBoolean(false);

    private EmbeddedApkInstaller() {}

    private static boolean matchesPackage(String id) {
        return id != null && id.matches("[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+");
    }

    private static void checkPermission(Activity activity) {
        if (Build.VERSION.SDK_INT < 28)
            throw new IllegalStateException("Secure APK signer inspection requires Android 9+");
        if (!activity.getPackageManager().canRequestPackageInstalls())
            throw new SecurityException("permission required");
    }

    private static File verifiedApk(Activity activity, InternalFdroidStore.Source source,
            InternalFdroidStore.App app, AtomicBoolean cancelled) throws Exception {
        if (!matchesPackage(app.id) || !app.apkName.matches("[A-Za-z0-9_.-]+\\.apk") ||
                app.apkBytes < 1 || app.apkBytes > MAX_APK_BYTES ||
                !app.apkSha256.matches("[0-9a-fA-F]{64}"))
            throw new IOException("unsafe signed package metadata");
        URL base = new URL(source.url);
        URL location = new URL(source.url + app.apkName);
        if (!"https".equals(location.getProtocol()) ||
                !base.getHost().equalsIgnoreCase(location.getHost()) ||
                !location.getPath().startsWith(base.getPath()))
            throw new IOException("package redirected away from verified repository");
        requireActive(activity, source, cancelled);
        InternalFdroidStore.requireCurrentCandidate(activity, source, app);
        File file = PendingApkCache.open(activity, source, app);
        boolean preservePartial = false;
        try {
            // A single private partial file may survive process restart. It
            // is never install authority: fresh signed metadata, exact range,
            // full digest and native signer checks still apply on every action.
            for (int attempt = 0; attempt < 3 && file.length() < app.apkBytes; attempt++) {
                requireActive(activity, source, cancelled);
                try {
                    transfer(location, file, app.apkBytes, cancelled);
                } catch (RejectedTransfer ex) {
                    throw ex;
                } catch (IOException transientFailure) {
                    requireActive(activity, source, cancelled);
                    if (attempt == 2) {
                        preservePartial = file.length() > 0 && file.length() < app.apkBytes;
                        throw new RetryableDownload(transientFailure);
                    }
                }
            }
            requireActive(activity, source, cancelled);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream input = new BufferedInputStream(new FileInputStream(file))) {
                byte[] buffer = new byte[65536];
                int n;
                while ((n = input.read(buffer)) != -1) {
                    requireActive(activity, source, cancelled);
                    digest.update(buffer, 0, n);
                }
            }
            if (file.length() != app.apkBytes ||
                    !InternalFdroidStore.hex(digest.digest()).equalsIgnoreCase(app.apkSha256))
                throw new IOException("APK digest does not match signed repository");
            validateApk(activity, file, app);
            return file;
        } catch (Exception ex) {
            if (!preservePartial || cancelled.get() ||
                    (source.personal && !UserRepoSettings.isRegistered(
                            activity, source.url, source.fingerprint))) file.delete();
            throw ex;
        }
    }

    private static final class RetryableDownload extends IOException {
        RetryableDownload(IOException cause) { super("retryable APK transfer interrupted", cause); }
    }

    public static void clearPending(Activity activity) {
        if (!ACTIVE.compareAndSet(false, true)) {
            new AlertDialog.Builder(activity).setMessage("عملیات دانلود فعال است؛ ابتدا آن را لغو کنید.")
                    .setPositiveButton("بستن", null).show();
            return;
        }
        try {
            PendingApkCache.clear(activity);
            new AlertDialog.Builder(activity).setMessage("فایل دانلود ناقص حذف شد.")
                    .setPositiveButton("بستن", null).show();
        } catch (IOException error) {
            new AlertDialog.Builder(activity).setMessage("پاک‌سازی فایل ناقص انجام نشد.")
                    .setPositiveButton("بستن", null).show();
        } finally { ACTIVE.set(false); }
    }

    private static void requireActive(Activity activity, InternalFdroidStore.Source source,
            AtomicBoolean cancelled) throws IOException {
        if (cancelled.get() || activity.isFinishing() || activity.isDestroyed())
            throw new IOException("download cancelled");
        if (source.personal && !UserRepoSettings.isRegistered(activity, source.url, source.fingerprint))
            throw new IOException("personal repository trust was removed");
    }

    private static final class RejectedTransfer extends IOException {
        RejectedTransfer(String message) { super(message); }
    }

    // Only the exact remaining signed byte interval may be appended. A 200
    // response to a Range request means restart, never append a full APK.
    static boolean exactRemainingRange(String header, long offset, long total) {
        return offset > 0 && offset < total &&
                ("bytes " + offset + "-" + (total - 1) + "/" + total).equals(header);
    }

    private static void transfer(URL location, File file, long expected,
            AtomicBoolean cancelled) throws IOException {
        long offset = file.length();
        HttpsURLConnection conn = (HttpsURLConnection) location.openConnection();
        conn.setConnectTimeout(14000);
        conn.setReadTimeout(30000);
        conn.setInstanceFollowRedirects(false);
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept-Encoding", "identity");
        if (offset > 0) conn.setRequestProperty("Range", "bytes=" + offset + "-");
        try {
            int status = conn.getResponseCode();
            if (status == 200) {
                offset = 0;
            } else if (status == 206 && exactRemainingRange(
                    conn.getHeaderField("Content-Range"), offset, expected)) {
                // A verified range can be appended; the complete SHA is checked later.
            } else if (status == 408 || status == 429 || status >= 500 && status <= 599) {
                throw new IOException("temporary repository HTTP failure");
            } else {
                throw new RejectedTransfer("invalid APK response or content range");
            }
            String encoding = conn.getHeaderField("Content-Encoding");
            if (encoding != null && !"identity".equalsIgnoreCase(encoding))
                throw new RejectedTransfer("unexpected content encoding");
            long advertised = conn.getContentLengthLong();
            if (advertised >= 0 && advertised != expected - offset)
                throw new RejectedTransfer("APK response length does not match signed size");
            long total = offset;
            // Open the response before replacing a partial file: a failed
            // connection must not destroy the valid prefix.
            try (InputStream input = new BufferedInputStream(conn.getInputStream());
                 OutputStream output = new BufferedOutputStream(new FileOutputStream(file, offset > 0))) {
                byte[] buffer = new byte[65536];
                int n;
                while ((n = input.read(buffer)) != -1) {
                    if (cancelled.get()) throw new RejectedTransfer("download cancelled");
                    total += n;
                    if (total > expected || total > MAX_APK_BYTES)
                        throw new RejectedTransfer("APK exceeds signed size");
                    output.write(buffer, 0, n);
                }
            }
            if (total != expected) throw new IOException("APK transfer interrupted");
        } finally {
            conn.disconnect();
        }
    }

    private static void validateApk(Activity activity, File file,
            InternalFdroidStore.App app) throws Exception {
        PackageManager pm = activity.getPackageManager();
        PackageInfo archive = pm.getPackageArchiveInfo(
                file.getAbsolutePath(), PackageManager.GET_SIGNING_CERTIFICATES);
        if (archive == null || !app.id.equals(archive.packageName) ||
                archive.getLongVersionCode() != app.code ||
                archive.signingInfo == null)
            throw new IOException("APK package identity or version mismatch");

        Signature[] signers = archive.signingInfo.getApkContentsSigners();
        if (signers == null || signers.length < 1 ||
                signers.length != app.signerSha256.size())
            throw new IOException("APK signer count differs from signed index");
        Set<String> pinned = new HashSet<>(app.signerSha256);
        for (Signature signer : signers) {
            String certificate = InternalFdroidStore.hex(
                    MessageDigest.getInstance("SHA-256").digest(signer.toByteArray()));
            if (!pinned.remove(certificate.toLowerCase(Locale.ROOT)))
                throw new IOException("APK publisher signing certificate mismatch");
        }
        if (!pinned.isEmpty()) throw new IOException("missing expected APK publisher");

        // Installed-version preflight, where package visibility allows it.
        // Android's OS installer independently enforces signer and downgrade
        // checks even when an installed package is invisible to this app.
        try {
            PackageInfo installed = pm.getPackageInfo(app.id, PackageManager.GET_SIGNING_CERTIFICATES);
            InstalledPackageState.Snapshot snapshot = InstalledPackageState.from(installed);
            if (snapshot == null || !snapshot.acceptsUpdate(app.code, app.signerSha256))
                throw new IOException("installed application signer or version is incompatible");
        } catch (PackageManager.NameNotFoundException notInstalledOrVisible) {
            // No existing package visible. OS session still validates update.
        }
    }

    private static void commit(Activity activity, File verified, InternalFdroidStore.App app,
            InternalFdroidStore.Source source, AtomicBoolean cancelled) throws Exception {
        PackageInstaller manager = activity.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(
                PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(app.id);
        params.setSize(app.apkBytes);
        int id = manager.createSession(params);
        boolean committed = false;
        try (PackageInstaller.Session session = manager.openSession(id)) {
            // Session.commit() MUST run after every session output stream
            // has been closed, otherwise Android rejects the transaction.
            try (InputStream input = new BufferedInputStream(new FileInputStream(verified));
                 OutputStream output = session.openWrite("base.apk", 0, app.apkBytes)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = input.read(buf)) != -1) {
                    requireActive(activity, source, cancelled);
                    output.write(buf, 0, n);
                }
                session.fsync(output);
            }
            Intent callback = new Intent(activity, InstallResultActivity.class);
            callback.setAction("ir.hamapp.store.INSTALL_COMPLETED");
            callback.putExtra("expected_package", app.id);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
            PendingIntent pending = PendingIntent.getActivity(activity, id, callback, flags);
            requireActive(activity, source, cancelled);
            session.commit(pending.getIntentSender());
            committed = true;
        } finally {
            if (!committed) manager.abandonSession(id);
        }
    }

    public static void request(Activity activity, InternalFdroidStore.Source source,
            InternalFdroidStore.App app) {
        if (source.personal && !UserRepoSettings.isRegistered(
                activity, source.url, source.fingerprint)) {
            new AlertDialog.Builder(activity).setTitle("اعتماد به مخزن حذف شده")
                    .setMessage("برای نصب باید مخزن امضاشده همچنان در تنظیمات ثبت باشد.")
                    .setPositiveButton("بستن", null).show();
            return;
        }
        if (!ACTIVE.compareAndSet(false, true)) {
            new AlertDialog.Builder(activity).setMessage("عملیات نصب قبلی هنوز فعال است.")
                    .setPositiveButton("باشه", null).show();
            return;
        }
        try {
            checkPermission(activity);
        } catch (SecurityException ex) {
            ACTIVE.set(false);
            new AlertDialog.Builder(activity)
                    .setTitle("اجازهٔ نصب از هَماپ")
                    .setMessage("اندروید باید یک‌بار اجازهٔ نصب برنامه از این منبع را صادر کند. " +
                            "این مجوز نصب خودکار نمی‌دهد؛ هر برنامه باز هم تأیید جداگانه دارد.")
                    .setNegativeButton("لغو", null)
                    .setPositiveButton("تنظیمات اندروید", (d,w) -> {
                        Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:" + activity.getPackageName()));
                        activity.startActivity(intent);
                    }).show();
            return;
        } catch (IllegalStateException ex) {
            ACTIVE.set(false);
            new AlertDialog.Builder(activity).setMessage(ex.getMessage())
                    .setPositiveButton("باشه", null).show();
            return;
        }
        AtomicBoolean cancelled = new AtomicBoolean(false);
        ProgressBar spinner = new ProgressBar(activity);
        spinner.setPadding(30, 24, 30, 24);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("دریافت و اعتبارسنجی " + app.title)
                .setMessage("در حال بررسی SHA-256 و امضای ناشر؛ در صورت قطع ارتباط، فقط یک فایل ناقص خصوصی نگهداری می‌شود. لغو، فایل ناقص را حذف می‌کند.")
                .setView(spinner)
                .setNegativeButton("لغو", (d,w) -> cancelled.set(true))
                .create();
        dialog.setOnCancelListener(d -> cancelled.set(true));
        dialog.show();
        new Thread(() -> {
            String error = null;
            File file = null;
            try {
                file = verifiedApk(activity, source, app, cancelled);
                if (cancelled.get()) throw new IOException("cancelled");
                if (source.personal && !UserRepoSettings.isRegistered(
                        activity, source.url, source.fingerprint))
                    throw new IOException("personal repository trust was removed");
                // The repository may have changed during a long download.
                InternalFdroidStore.requireCurrentCandidate(activity, source, app);
                requireActive(activity, source, cancelled);
                commit(activity, file, app, source, cancelled);
            } catch (RetryableDownload interrupted) {
                error = "دریافت بسته ناقص ماند. با انتخاب دوبارهٔ همین نسخه، دریافت از فایل موقت ادامه می‌یابد، اگر هنوز موجود و معتبر باشد.";
            } catch (Exception ex) {
                error = "بسته دریافت یا اعتبارسنجی/نصب نشد؛ هَماپ هیچ بستهٔ تأییدنشده‌ای نصب نمی‌کند.";
            } finally {
                if (file != null) file.delete();
                ACTIVE.set(false);
            }
            String problem = error;
            activity.runOnUiThread(() -> {
                dialog.dismiss();
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (problem != null && !cancelled.get())
                    new AlertDialog.Builder(activity).setTitle("عملیات متوقف شد")
                            .setMessage(problem).setPositiveButton("باشه", null).show();
            });
        }, "hamapp-verified-apk-installer").start();
    }
}
