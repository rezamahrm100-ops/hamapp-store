package ir.hamapp.store;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.core.os.LocaleListCompat;
import org.fdroid.database.AppSearchItem;
import org.fdroid.database.FDroidDatabase;
import org.fdroid.database.FDroidDatabaseHolder;
import org.fdroid.database.NewRepository;
import org.fdroid.database.Repository;
import org.fdroid.index.IndexParser;
import org.fdroid.index.v2.IndexV2FullStreamProcessor;
import org.fdroid.index.v2.IndexV2StreamReceiver;
import org.fdroid.index.v2.PackageV2;
import org.fdroid.index.v2.RepoV2;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.Unit;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.BuildersKt;

/**
 * Official F-Droid 0.2.0 Room and v2 streaming libraries.
 * Derived private catalogue only; the signed raw index remains the sole
 * installation authority. No remote request, mirrors, or package install here.
 */
final class VerifiedFdroidDatabase {
    private static final int MAX_PACKAGES = 16000;
    private static final int MAX_VERSIONS_PER_PACKAGE = 200;
    private static final LocaleListCompat LOCALES = LocaleListCompat.forLanguageTags("fa,en");
    private VerifiedFdroidDatabase() {}

    private static FDroidDatabase db(Context context) {
        return FDroidDatabaseHolder.getDb(context.getApplicationContext(), "hamapp_fdroid_room_v1");
    }

    private static SharedPreferences receipts(Context context) {
        return context.getSharedPreferences("hamapp_fdroid_room_receipts_v1", Context.MODE_PRIVATE);
    }

    private static boolean sameSource(Repository repo, String url, String fingerprint) {
        return repo != null && url.equals(repo.getAddress()) &&
                fingerprint.equalsIgnoreCase(repo.getFingerprint());
    }

    static synchronized long ensure(Context context, String key, String url, String fingerprint,
            String certificate, String digest, long version, long timestamp, File verified)
            throws Exception {
        if (!key.matches("[a-f0-9]{64}") || !digest.matches("[a-fA-F0-9]{64}") ||
                version <= 0 || timestamp <= 0 || !verified.isFile() ||
                verified.length() <= 0 || verified.length() > 160L * 1024 * 1024)
            throw new IOException("invalid verified database import");
        FDroidDatabase database = db(context);
        SharedPreferences prefs = receipts(context);
        long previous = prefs.getLong(key + "-id", -1);
        if (previous >= 0 && digest.equalsIgnoreCase(prefs.getString(key + "-digest", "")) &&
                sameSource(database.getRepositoryDao().getRepository(previous), url, fingerprint))
            return previous;

        // Import all packages and versions through upstream Room DAOs in one
        // transaction. The old derived index stays intact on any parser failure.
        long id = database.runInTransaction((java.util.concurrent.Callable<Long>) () -> {
            for (Repository old : database.getRepositoryDao().getRepositories()) {
                if (sameSource(old, url, fingerprint))
                    database.getRepositoryDao().deleteRepository(old.getRepoId());
            }
            long repoId = database.getRepositoryDao().insert(new NewRepository(
                    Collections.singletonMap("en", "Verified HamApp repository"),
                    Collections.emptyMap(), url, null, certificate, null, null));
            if (!sameSource(database.getRepositoryDao().getRepository(repoId), url, fingerprint))
                throw new IllegalStateException("Room repository fingerprint mismatch");
            final int[] count = {0};
            final boolean[] header = {false};
            final boolean[] ended = {false};
            IndexV2StreamReceiver receiver = new IndexV2StreamReceiver() {
                @Override public void receive(String packageName, PackageV2 pkg) {
                    if (++count[0] > MAX_PACKAGES || pkg.getVersions().size() > MAX_VERSIONS_PER_PACKAGE)
                        throw new IllegalStateException("Room import exceeds catalogue policy");
                    if (!packageName.matches("[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+"))
                        throw new IllegalStateException("invalid package identity");
                    database.getAppDao().insert(repoId, packageName, pkg.getMetadata(), LOCALES);
                    database.getVersionDao().insert(repoId, packageName, pkg.getVersions(),
                            InternalFdroidStore::compatibleRoomVersion);
                }
                @Override public void receive(RepoV2 repo, long actualVersion) {
                    if (header[0] || repo.getTimestamp() != timestamp || actualVersion != version)
                        throw new IllegalStateException("signed index descriptor mismatch");
                    header[0] = true;
                }
                @Override public void onStreamEnded() { ended[0] = true; }
            };
            try (BufferedInputStream input = new BufferedInputStream(new FileInputStream(verified))) {
                new IndexV2FullStreamProcessor(receiver, IndexParser.INSTANCE.getJson())
                        .process(version, input, ignored -> Unit.INSTANCE);
            }
            if (!header[0] || !ended[0])
                throw new IllegalStateException("incomplete upstream index stream");
            database.getAppDao().updateCompatibility(repoId);
            return repoId;
        });
        if (!prefs.edit().putLong(key + "-id", id)
                .putString(key + "-digest", digest.toLowerCase(Locale.ROOT)).commit())
            throw new IOException("derived Room receipt not committed");
        return id;
    }

    static synchronized Set<String> search(Context context, long repoId, String query)
            throws Exception {
        if (query == null || query.trim().isEmpty() || query.length() > 80)
            return Collections.emptySet();
        FDroidDatabase database = db(context);
        List<AppSearchItem> results = BuildersKt.<List<AppSearchItem>>runBlocking(
                EmptyCoroutineContext.INSTANCE,
                (scope, continuation) -> database.getAppDao().getAppSearchItems(query, continuation));
        Set<String> ids = new HashSet<>();
        for (AppSearchItem result : results) {
            if (result.getRepoId() == repoId) ids.add(result.getPackageName());
            if (ids.size() > MAX_PACKAGES) throw new IOException("unbounded Room search");
        }
        return ids;
    }

    static synchronized void remove(Context context, String key, String url, String fingerprint) {
        try {
            FDroidDatabase database = db(context);
            for (Repository repo : database.getRepositoryDao().getRepositories()) {
                if (sameSource(repo, url, fingerprint))
                    database.getRepositoryDao().deleteRepository(repo.getRepoId());
            }
            receipts(context).edit().remove(key + "-id").remove(key + "-digest").commit();
        } catch (Exception problem) {
            // Source trust was already removed before this best-effort
            // derived-cache cleanup. No repository query can authorize install.
            android.util.Log.w("HamAppRoom", "Derived cache cleanup unavailable: " +
                    problem.getClass().getSimpleName());
        }
    }
}
