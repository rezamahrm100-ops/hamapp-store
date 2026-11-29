package ir.hamapp.store;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ApplicationProvider;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Ephemeral Android 35 instrumentation: real Android private preferences,
 * no network access, no user apps installed, no fake approval identities.
 */
@RunWith(AndroidJUnit4.class)
public final class SignedRepositoryLifecycleTest {
    private static final String A = "https://alpha.example.org/fdroid/repo/";
    private static final String B = "https://beta.example.org/fdroid/repo/";
    private static final String C = "https://gamma.example.org/fdroid/repo/";
    private static final String PIN_A =
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    private static final String PIN_B =
            "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
    private static final String PIN_C =
            "cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc";

    private void run(Work test) {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                SharedPreferences prefs = activity.getSharedPreferences(
                        "personal_fdroid_repo_v1", Context.MODE_PRIVATE);
                assertTrue("test data reset failed", prefs.edit().clear().commit());
                try {
                    test.check(activity, prefs);
                } finally {
                    prefs.edit().clear().commit();
                    InternalFdroidStore.dropCache(activity, A, PIN_A);
                    InternalFdroidStore.dropCache(activity, B, PIN_B);
                    InternalFdroidStore.dropCache(activity, C, PIN_C);
                }
            });
        }
    }

    private interface Work {
        void check(Activity activity, SharedPreferences prefs);
    }

    @Test public void independentRepositoriesKeepSeparatePinsAndDeletion() {
        run((activity, prefs) -> {
            UserRepoSettings.addForUser(activity, A, PIN_A);
            UserRepoSettings.addForUser(activity, B, PIN_B);
            List<UserRepoSettings.Repository> sources = UserRepoSettings.saved(activity);
            assertEquals(2, sources.size());
            assertEquals(A, sources.get(0).url);
            assertEquals(PIN_B, sources.get(1).fingerprint);
            assertTrue(UserRepoSettings.configured(activity));
            assertTrue(UserRepoSettings.isRegistered(activity, A, PIN_A));
            assertTrue(UserRepoSettings.isRegistered(activity, B, PIN_B));
            assertFalse(UserRepoSettings.isRegistered(activity, A, PIN_B));
            assertFalse(prefs.getString("signed_repositories_v2", "").contains("PRIVATE KEY"));
            // An in-place signer change is never interpreted as a safe update.
            try {
                UserRepoSettings.addForUser(activity, A, PIN_C);
                fail("pin switch accepted");
            } catch (IllegalArgumentException expected) {
                assertEquals(2, UserRepoSettings.saved(activity).size());
            }
            UserRepoSettings.removeForUser(activity, sources.get(0));
            assertFalse(UserRepoSettings.isRegistered(activity, A, PIN_A));
            assertEquals(1, UserRepoSettings.saved(activity).size());
            assertEquals(B, UserRepoSettings.saved(activity).get(0).url);
            try {
                UserRepoSettings.removeForUser(activity, sources.get(0));
                fail("missing repository removed twice");
            } catch (IllegalArgumentException expected) {
                assertEquals(1, UserRepoSettings.saved(activity).size());
            }
        });
    }

    @Test public void legacySingleRepositoryMigratesWithoutChangingItsPin() {
        run((activity, prefs) -> {
            assertTrue(prefs.edit().putString("repository_url", A)
                    .putString("trusted_index_fingerprint", PIN_A).commit());
            assertEquals(1, UserRepoSettings.saved(activity).size());
            UserRepoSettings.addForUser(activity, C, PIN_C);
            assertEquals(2, UserRepoSettings.saved(activity).size());
            assertEquals(PIN_A, UserRepoSettings.saved(activity).get(0).fingerprint);
            assertFalse(prefs.contains("repository_url"));
            assertFalse(prefs.contains("trusted_index_fingerprint"));
        });
    }

    @Test public void unsafeOrCorruptTrustStateFailsClosed() {
        run((activity, prefs) -> {
            try {
                UserRepoSettings.addForUser(activity, "http://unsafe.example.org/fdroid/repo/", PIN_A);
                fail("HTTP accepted");
            } catch (IllegalArgumentException expected) {
                assertFalse(UserRepoSettings.configured(activity));
            }
            assertTrue(prefs.edit().putString("signed_repositories_v2",
                    "[{\"url\":\"" + A + "\",\"fingerprint\":\"" + PIN_A + "\"}," +
                    "{\"url\":\"" + A + "\",\"fingerprint\":\"" + PIN_B + "\"}]").commit());
            try {
                UserRepoSettings.saved(activity);
                fail("ambiguous duplicate repo identity accepted");
            } catch (IllegalStateException expected) {
                assertFalse(UserRepoSettings.configured(activity));
            }
        });
    }

    @Test public void ownerOptInCreatesAndCancelsRealPeriodicWorker() throws Exception {
        Context app = ApplicationProvider.getApplicationContext();
        try (ActivityScenario<MainActivity> scenario =
                     ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                SignedRepositoryRefresh.configure(activity, false);
                assertFalse(SignedRepositoryRefresh.enabled(activity));
                SignedRepositoryRefresh.configure(activity, true);
                assertTrue(SignedRepositoryRefresh.enabled(activity));
            });
            List<WorkInfo> scheduled = WorkManager.getInstance(app)
                    .getWorkInfosForUniqueWork("hamapp-signed-repositories-daily-v1")
                    .get(20, TimeUnit.SECONDS);
            assertFalse("native periodic worker not persisted by WorkManager",
                    scheduled.isEmpty());
            scenario.onActivity(activity -> {
                SignedRepositoryRefresh.configure(activity, false);
                assertFalse(SignedRepositoryRefresh.enabled(activity));
            });
        } finally {
            SignedRepositoryRefresh.configure(app, false);
        }
    }

    @Test public void installedUpdateRequiresStrictlyNewerAndExactSignerSet() {
        InstalledPackageState.Snapshot old = new InstalledPackageState.Snapshot(7,
                java.util.Arrays.asList(PIN_A, PIN_B));
        assertTrue(old.acceptsUpdate(8, java.util.Arrays.asList(PIN_B, PIN_A)));
        assertFalse(old.acceptsUpdate(7, java.util.Arrays.asList(PIN_A, PIN_B)));
        assertFalse(old.acceptsUpdate(6, java.util.Arrays.asList(PIN_A, PIN_B)));
        assertFalse(old.acceptsUpdate(8, java.util.Arrays.asList(PIN_A, PIN_C)));
        assertFalse(old.acceptsUpdate(8, java.util.Arrays.asList(PIN_A)));
        assertFalse(old.acceptsUpdate(8, java.util.Arrays.asList(PIN_A, PIN_A)));
    }

    @Test public void nativeInventoryReadsActualInstalledHamAppSigner() throws Exception {
        Context context = ApplicationProvider.getApplicationContext();
        InstalledPackageState.Snapshot installed = InstalledPackageState.read(context)
                .get(context.getPackageName());
        assertTrue("native OS package inventory omitted HamApp", installed != null);
        assertTrue(installed.versionCode > 0);
        assertFalse(installed.signers.isEmpty());
        assertTrue(installed.acceptsUpdate(installed.versionCode + 1, installed.signers));
        assertFalse(installed.acceptsUpdate(installed.versionCode, installed.signers));
    }

    @Test public void signedIndexSelectionFindsNewestMatchingSignerNotNewestWrongSigner() throws Exception {
        Context context = ApplicationProvider.getApplicationContext();
        java.io.File file = java.io.File.createTempFile("test-update-index-", ".json", context.getCacheDir());
        try {
            org.json.JSONObject versions = new org.json.JSONObject();
            for (int code : new int[]{5, 8, 9}) {
                String signer = code == 9 ? PIN_B : PIN_A;
                org.json.JSONObject candidate = new org.json.JSONObject();
                candidate.put("file", new org.json.JSONObject()
                        .put("name", "/sample-" + code + ".apk")
                        .put("sha256", PIN_C).put("size", 100));
                candidate.put("manifest", new org.json.JSONObject().put("versionCode", code)
                        .put("versionName", "1.0." + code)
                        .put("signer", new org.json.JSONObject().put("sha256",
                                new org.json.JSONArray().put(signer))));
                versions.put("v" + code, candidate);
            }
            org.json.JSONObject doc = new org.json.JSONObject().put("packages",
                    new org.json.JSONObject().put("ir.example.sample",
                            new org.json.JSONObject().put("versions", versions)));
            java.nio.file.Files.write(file.toPath(), doc.toString().getBytes(
                    java.nio.charset.StandardCharsets.UTF_8));
            java.util.Map<String, InstalledPackageState.Snapshot> installed = new java.util.HashMap<>();
            installed.put("ir.example.sample", new InstalledPackageState.Snapshot(
                    6, java.util.Collections.singletonList(PIN_A)));
            List<InternalFdroidStore.App> updates = InternalFdroidStore.matchingUpdates(file, installed);
            assertEquals(1, updates.size());
            assertEquals(8, updates.get(0).code);
            installed.put("ir.example.sample", new InstalledPackageState.Snapshot(
                    8, java.util.Collections.singletonList(PIN_A)));
            assertTrue(InternalFdroidStore.matchingUpdates(file, installed).isEmpty());
        } finally { file.delete(); }
    }

    @Test public void officialRoomImportsAndSearchesVerifiedFormatFixture() throws Exception {
        Context context = ApplicationProvider.getApplicationContext();
        android.content.pm.PackageInfo info = context.getPackageManager().getPackageInfo(
                context.getPackageName(), android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES);
        byte[] cert = info.signingInfo.getApkContentsSigners()[0].toByteArray();
        String certificate = InternalFdroidStore.hex(cert);
        String fingerprint = InternalFdroidStore.hex(java.security.MessageDigest
                .getInstance("SHA-256").digest(cert));
        String url = "https://room-fixture.example.org/fdroid/repo/";
        java.io.File file = java.io.File.createTempFile("room-index-fixture-", ".json", context.getCacheDir());
        long timestamp = 1720000000000L;
        try {
            org.json.JSONObject manifest = new org.json.JSONObject().put("versionCode", 8)
                    .put("versionName", "1.0.8").put("signer",
                            new org.json.JSONObject().put("sha256",
                                    new org.json.JSONArray().put(fingerprint)));
            org.json.JSONObject version = new org.json.JSONObject().put("added", timestamp)
                    .put("file", new org.json.JSONObject().put("name", "/room-fixture.apk")
                            .put("sha256", PIN_C).put("size", 100)).put("manifest", manifest);
            org.json.JSONObject metadata = new org.json.JSONObject()
                    .put("added", timestamp).put("lastUpdated", timestamp)
                    .put("name", new org.json.JSONObject().put("en-US", "HamAppRoomFixture"))
                    .put("summary", new org.json.JSONObject().put("en-US", "Verified metadata test"));
            org.json.JSONObject doc = new org.json.JSONObject().put("repo",
                    new org.json.JSONObject().put("address", url).put("timestamp", timestamp))
                    .put("packages", new org.json.JSONObject().put("ir.example.roomfixture",
                            new org.json.JSONObject().put("metadata", metadata)
                                    .put("versions", new org.json.JSONObject().put(PIN_C, version))));
            byte[] raw = doc.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            java.nio.file.Files.write(file.toPath(), raw);
            String digest = InternalFdroidStore.hex(java.security.MessageDigest.getInstance("SHA-256").digest(raw));
            // Synthetic parsed index only; production caller supplies verified signed bytes.
            long repoId = VerifiedFdroidDatabase.ensure(context, PIN_A, url, fingerprint, certificate,
                    digest, 20002, timestamp, file);
            assertTrue(repoId >= 0);
            assertEquals(repoId, VerifiedFdroidDatabase.ensure(context, PIN_A, url, fingerprint,
                    certificate, digest, 20002, timestamp, file));
            assertTrue(VerifiedFdroidDatabase.search(context, repoId, "HamAppRoomFixture")
                    .contains("ir.example.roomfixture"));
            assertFalse(VerifiedFdroidDatabase.search(context, repoId + 99999, "HamAppRoomFixture")
                    .contains("ir.example.roomfixture"));
        } finally {
            VerifiedFdroidDatabase.remove(context, PIN_A, url, fingerprint);
            file.delete();
        }
    }

    @Test public void interruptedDownloadRetainsOnlyOneExactCandidateSlot() throws Exception {
        Context context = ApplicationProvider.getApplicationContext();
        PendingApkCache.clear(context);
        try {
            java.io.File first = PendingApkCache.openSlot(context, PIN_A, 20, System.currentTimeMillis());
            java.nio.file.Files.write(first.toPath(), new byte[]{1, 2, 3});
            // Reopen without any in-memory transfer state.
            java.io.File reopened = PendingApkCache.openSlot(context, PIN_A, 20, System.currentTimeMillis());
            assertEquals(first, reopened);
            assertEquals(3L, reopened.length());
            java.io.File second = PendingApkCache.openSlot(context, PIN_B, 20, System.currentTimeMillis());
            assertFalse(first.exists());
            assertEquals(0L, second.length());
            java.nio.file.Files.write(second.toPath(), new byte[21]);
            assertEquals(0L, PendingApkCache.openSlot(context, PIN_B, 20,
                    System.currentTimeMillis()).length());
            java.nio.file.Files.write(second.toPath(), new byte[]{1, 2});
            assertTrue(second.setLastModified(System.currentTimeMillis() - 25L * 3600000L));
            assertEquals(0L, PendingApkCache.openSlot(context, PIN_B, 20,
                    System.currentTimeMillis()).length());
            PendingApkCache.clear(context);
            assertFalse(second.exists());
        } finally { PendingApkCache.clear(context); }
    }

    @Test public void resumeAcceptsOnlyTheExactRemainingSignedInterval() {
        assertTrue(EmbeddedApkInstaller.exactRemainingRange("bytes 100-199/200", 100, 200));
        assertFalse(EmbeddedApkInstaller.exactRemainingRange("bytes 0-199/200", 100, 200));
        assertFalse(EmbeddedApkInstaller.exactRemainingRange("bytes 100-198/200", 100, 200));
        assertFalse(EmbeddedApkInstaller.exactRemainingRange("bytes 100-199/201", 100, 200));
        assertFalse(EmbeddedApkInstaller.exactRemainingRange(null, 100, 200));
        assertFalse(EmbeddedApkInstaller.exactRemainingRange("bytes 0-199/200", 0, 200));
        assertFalse(EmbeddedApkInstaller.exactRemainingRange("bytes 200-199/200", 200, 200));
    }

    @Test public void offlineIndexWithNoVerifiedReceiptNeverOpens() {
        run((activity, prefs) -> {
            UserRepoSettings.addForUser(activity, A, PIN_A);
            assertTrue(UserRepoSettings.isRegistered(activity, A, PIN_A));
            try {
                Method read = InternalFdroidStore.class.getDeclaredMethod(
                        "verifiedOfflineIndex", Context.class,
                        InternalFdroidStore.Source.class);
                read.setAccessible(true);
                read.invoke(null, activity, InternalFdroidStore.Source.personal(A, PIN_A));
                fail("unverified offline catalogue opened");
            } catch (InvocationTargetException expected) {
                assertTrue(expected.getCause() instanceof IOException);
            } catch (ReflectiveOperationException error) {
                throw new AssertionError("offline cache contract missing", error);
            }
        });
    }
}
