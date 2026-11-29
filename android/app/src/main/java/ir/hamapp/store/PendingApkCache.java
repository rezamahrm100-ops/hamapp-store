package ir.hamapp.store;

import android.content.Context;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import org.json.JSONArray;

/** One app-private, disposable transfer slot; no persistent installation grant. */
final class PendingApkCache {
    private static final long MAX_AGE_MS = 24L * 60L * 60L * 1000L;
    private static final String DIRECTORY = "hamapp-pending-apk-v1";
    private PendingApkCache() {}

    static String identity(InternalFdroidStore.Source source, InternalFdroidStore.App app)
            throws Exception {
        ArrayList<String> pins = new ArrayList<>(app.signerSha256);
        Collections.sort(pins);
        JSONArray value = new JSONArray();
        value.put(source.url).put(source.fingerprint).put(source.personal)
                .put(app.id).put(app.code).put(app.version).put(app.apkName)
                .put(app.apkSha256.toLowerCase(Locale.ROOT)).put(app.apkBytes)
                .put(new JSONArray(pins));
        return InternalFdroidStore.hex(MessageDigest.getInstance("SHA-256")
                .digest(value.toString().getBytes(StandardCharsets.UTF_8)));
    }

    private static File directory(Context context) throws IOException {
        File base = context.getCacheDir().getCanonicalFile();
        File dir = new File(base, DIRECTORY);
        if (!dir.exists() && !dir.mkdir()) throw new IOException("partial directory unavailable");
        if (!dir.isDirectory() || Files.isSymbolicLink(dir.toPath()) ||
                !dir.equals(dir.getCanonicalFile())) throw new IOException("unsafe partial directory");
        return dir;
    }

    private static void delete(File file) throws IOException {
        if (!file.delete() && (file.exists() || Files.isSymbolicLink(file.toPath())))
            throw new IOException("partial cleanup failed");
    }

    static void clear(Context context) throws IOException {
        File[] children = directory(context).listFiles();
        if (children == null) throw new IOException("partial directory unreadable");
        for (File child : children) delete(child);
    }

    static File open(Context context, InternalFdroidStore.Source source,
            InternalFdroidStore.App app) throws Exception {
        return openSlot(context, identity(source, app), app.apkBytes, System.currentTimeMillis());
    }

    // Package-private for actual Android filesystem regression tests.
    // Called only under EmbeddedApkInstaller.ACTIVE in production.
    static File openSlot(Context context, String identity, long expected, long now)
            throws IOException {
        if (!identity.matches("[0-9a-f]{64}") || expected < 1 ||
                expected > EmbeddedApkInstaller.MAX_APK_BYTES)
            throw new IOException("invalid partial candidate identity");
        File dir = directory(context);
        File target = new File(dir, identity + ".part");
        File[] children = dir.listFiles();
        if (children == null) throw new IOException("partial directory unreadable");
        for (File child : children) {
            // One slot only; do not retain other package bytes or recursively
            // follow unexpected paths. The operating system may reclaim cache.
            if (!child.equals(target) || Files.isSymbolicLink(child.toPath()) ||
                    !child.isFile() || child.length() > expected ||
                    child.lastModified() <= 0 || child.lastModified() > now ||
                    now - child.lastModified() > MAX_AGE_MS) delete(child);
        }
        if (!target.exists() && !target.createNewFile())
            throw new IOException("partial file creation failed");
        if (!target.isFile() || Files.isSymbolicLink(target.toPath()))
            throw new IOException("unsafe partial file");
        return target;
    }
}
