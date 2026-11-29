package ir.hamapp.store;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.fdroid.download.DownloadRequest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class UpstreamSignedDownloadTest {
    private static String hash(byte[] bytes) throws Exception {
        return InternalFdroidStore.hex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    @Test public void actualUpstreamRequestUsesOnlyPinnedHttpsOrigin() throws Exception {
        byte[] raw = {1, 2, 3};
        DownloadRequest request = UpstreamSignedDownload.request(
                InternalFdroidStore.Source.official(), "index-v2.json", raw.length,
                hash(raw), 1024);
        assertEquals(1, request.getMirrors().size());
        assertEquals("https://f-droid.org/repo/index-v2.json",
                request.getMirrors().get(0).getUrl(request.getIndexFile().getName()).toString());
        assertEquals(Long.valueOf(raw.length), request.getIndexFile().getSize());
        assertEquals(hash(raw), request.getIndexFile().getSha256());
        assertNull(request.getUsername());
        assertNull(request.getPassword());
    }

    @Test public void signedSinkRejectsOversizeBeforeWritingAndRejectsTamper() throws Exception {
        byte[] raw = {1, 2, 3};
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        UpstreamSignedDownload.SignedSink sink =
                new UpstreamSignedDownload.SignedSink(bytes, 3, hash(raw));
        sink.receive(new byte[]{1, 2});
        try {
            sink.receive(new byte[]{3, 4});
            fail("oversized chunk accepted");
        } catch (IOException expected) { assertEquals(2, bytes.size()); }
        sink.receive(new byte[]{3});
        sink.finish();
        assertArrayEquals(raw, bytes.toByteArray());
        UpstreamSignedDownload.SignedSink bad =
                new UpstreamSignedDownload.SignedSink(new ByteArrayOutputStream(), 3, hash(raw));
        bad.receive(new byte[]{1, 2, 4});
        try { bad.finish(); fail("tampered bytes accepted"); }
        catch (IOException expected) { /* fail closed */ }
        UpstreamSignedDownload.SignedSink shortFile =
                new UpstreamSignedDownload.SignedSink(new ByteArrayOutputStream(), 3, hash(raw));
        shortFile.receive(new byte[]{1});
        try { shortFile.finish(); fail("short body accepted"); }
        catch (IOException expected) { /* fail closed */ }
    }

    @Test public void refusesUnsignedOrUnboundedObjectAndUnsafePath() throws Exception {
        InternalFdroidStore.Source source = InternalFdroidStore.Source.official();
        String digest = hash(new byte[]{1});
        for (String path : new String[]{"../index-v2.json", "https://evil.example/x.json", "entry.jar"}) {
            try {
                UpstreamSignedDownload.request(source, path, 1, digest, 1024);
                fail("unsafe or unsupported path accepted");
            } catch (IOException expected) { /* fail closed */ }
        }
        try {
            UpstreamSignedDownload.request(source, "index-v2.json", 1025, digest, 1024);
            fail("oversized signed request accepted");
        } catch (IOException expected) { /* fail closed */ }
    }
}
