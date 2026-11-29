package ir.hamapp.store;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.Assume;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** Real private TLS signed-index lab; not a production source or owner device. */
@RunWith(AndroidJUnit4.class)
public final class EmbeddedSignedNetworkTest {
    @Test public void actualSignedIndexTransferAndRoomCommit() throws Exception {
        String pin = InstrumentationRegistry.getArguments().getString("hamappSignedLabFingerprint");
        // Generic emulator workflow has no disposable signed lab.
        Assume.assumeTrue("dedicated isolated TLS lab only", pin != null);
        assertTrue(pin.matches("[0-9a-fA-F]{64}"));
        Context context = ApplicationProvider.getApplicationContext();
        String url = "https://127.0.0.1/fdroid/repo/";
        InternalFdroidStore.Source source = InternalFdroidStore.Source.personal(url, pin);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> UserRepoSettings.addForUser(activity, url, pin));
            try {
            Method browse = InternalFdroidStore.class.getDeclaredMethod("browseVerified",
                    Context.class, InternalFdroidStore.Source.class, String.class, boolean.class);
            browse.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<InternalFdroidStore.App> results = (List<InternalFdroidStore.App>)
                    browse.invoke(null, context, source, "", false);
            assertTrue("signed v1 lab package absent", results.stream().anyMatch(
                    app -> "ir.hamapp.store".equals(app.id) && app.code == 1));
            Method keyMethod = InternalFdroidStore.class.getDeclaredMethod("cacheKey",
                    InternalFdroidStore.Source.class);
            keyMethod.setAccessible(true);
            String key = (String) keyMethod.invoke(null, source);
            SharedPreferences signed = context.getSharedPreferences(
                    "fdroid_verified_indices_v1", Context.MODE_PRIVATE);
            SharedPreferences room = context.getSharedPreferences(
                    "hamapp_fdroid_room_receipts_v1", Context.MODE_PRIVATE);
            String digest = signed.getString(key + "-sha256", "");
            assertTrue("missing authenticated raw index receipt", digest.matches("[0-9a-f]{64}"));
            assertEquals("Room fell back instead of committing actual signed index",
                    digest, room.getString(key + "-digest", ""));
            assertTrue(room.getLong(key + "-id", -1) >= 0);
            } finally {
                scenario.onActivity(activity -> {
                    for (UserRepoSettings.Repository repo : UserRepoSettings.saved(activity))
                        if (url.equals(repo.url)) UserRepoSettings.removeForUser(activity, repo);
                });
            }
        }
    }
}
