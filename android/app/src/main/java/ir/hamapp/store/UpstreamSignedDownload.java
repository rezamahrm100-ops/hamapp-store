package ir.hamapp.store;

import org.fdroid.IndexFile;
import org.fdroid.download.DownloadRequest;
import org.fdroid.download.HttpManager;
import org.fdroid.download.Mirror;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.Locale;
import kotlin.Unit;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.TimeoutKt;

/**
 * Official F-Droid streaming HTTP library for full, already hash-pinned
 * repository objects. This is not an install authority. The unsigned
 * entry.jar bootstrap and exact Content-Range APK resume remain on their
 * existing strict transport paths until equivalent upstream policies exist.
 */
final class UpstreamSignedDownload {
    private static final HttpManager HTTP = new HttpManager("HamApp/0.1");
    private static final long DEADLINE_MS = 180000L;
    private UpstreamSignedDownload() {}

    static DownloadRequest request(InternalFdroidStore.Source source, String path,
            long size, String expected, long maximum) throws IOException {
        if (path == null || !path.matches("[A-Za-z0-9_.-]+\\.json") ||
                size < 1 || size > maximum || maximum > 160L * 1024 * 1024 ||
                expected == null || !expected.matches("[0-9a-fA-F]{64}"))
            throw new IOException("invalid signed full-object identity");
        try {
            URI base = URI.create(source.url);
            URI exact = URI.create(source.url + path);
            if (!"https".equals(base.getScheme()) || base.getHost() == null ||
                    base.getPort() != -1 || base.getUserInfo() != null ||
                    base.getQuery() != null || base.getFragment() != null ||
                    !base.getPath().endsWith("/") ||
                    !base.getHost().equals(exact.getHost()) ||
                    !exact.getPath().equals(base.getPath() + path) ||
                    (!source.url.equals(InternalFdroidStore.Source.official().url) &&
                            !RepoPolicy.isAllowed(source.url, source.fingerprint)))
                throw new IOException("unexpected repository origin");
            Mirror primary = new Mirror(source.url);
            if (!primary.getUrl(path).toString().equals(exact.toString()))
                throw new IOException("upstream URL differs from pinned origin");
            IndexFile descriptor = new IndexFile() {
                @Override public String getName() { return "/" + path; }
                @Override public String getSha256() { return expected.toLowerCase(Locale.ROOT); }
                @Override public Long getSize() { return size; }
                @Override public String getIpfsCidV1() { return null; }
                @Override public String serialize() {
                    throw new UnsupportedOperationException("private transfer descriptor");
                }
            };
            // One independently pinned HTTPS origin only. No credentials,
            // query string, arbitrary mirrors or automatic fallback hosts.
            return new DownloadRequest(descriptor, Collections.singletonList(primary));
        } catch (IllegalArgumentException problem) {
            throw new IOException("invalid repository URL", problem);
        }
    }

    /** Streaming byte limit and hash check, independent of upstream transport. */
    static final class SignedSink {
        private final OutputStream output;
        private final long size;
        private final String expected;
        private final MessageDigest digest;
        private long received;
        SignedSink(OutputStream output, long size, String expected) throws Exception {
            this.output = output;
            this.size = size;
            this.expected = expected;
            this.digest = MessageDigest.getInstance("SHA-256");
        }
        void receive(byte[] chunk) throws IOException {
            if (Thread.currentThread().isInterrupted())
                throw new IOException("signed transfer interrupted");
            if (chunk.length > size - received)
                throw new IOException("signed transfer exceeds exact expected size");
            output.write(chunk);
            digest.update(chunk);
            received += chunk.length;
        }
        void finish() throws IOException {
            if (received != size ||
                    !InternalFdroidStore.hex(digest.digest()).equalsIgnoreCase(expected))
                throw new IOException("signed transfer hash or size mismatch");
        }
    }

    static void fetch(InternalFdroidStore.Source source, String path, File target,
            long size, String expected, long maximum) throws Exception {
        DownloadRequest request = request(source, path, size, expected, maximum);
        try (OutputStream output = new BufferedOutputStream(new FileOutputStream(target, false))) {
            SignedSink sink = new SignedSink(output, size, expected);
            // HttpManager.get streams decoded bytes and disables redirects in
            // upstream code. A single origin and fresh offset prevent implicit
            // cross-mirror resume; the exact size/hash still decide acceptance.
            BuildersKt.<Unit>runBlocking(EmptyCoroutineContext.INSTANCE,
                    (scope, continuation) -> TimeoutKt.withTimeout(DEADLINE_MS,
                            (timedScope, done) -> {
                                try {
                                    return HTTP.get(request, null,
                                            (chunk, length, receiveDone) -> {
                                                try { sink.receive(chunk); }
                                                catch (IOException error) { throw new UncheckedIOException(error); }
                                                return Unit.INSTANCE;
                                            }, done);
                                } catch (org.fdroid.download.NoResumeException unexpected) {
                                    // No Range was requested. Reject rather than falling back.
                                    throw new IllegalStateException("unexpected resume response", unexpected);
                                }
                            }, continuation));
            sink.finish();
            output.flush();
        } catch (Exception problem) {
            target.delete();
            throw problem;
        }
    }
}
