package ir.hamapp.store;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import java.security.MessageDigest;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Scoped native OS inventory adapter. Only OS-visible packages are returned.
 * Never transfers package names off the device. No broad inventory permission. */
final class InstalledPackageState {
    private InstalledPackageState() {}

    static final class Snapshot {
        final long versionCode;
        final Set<String> signers;
        Snapshot(long versionCode, Collection<String> signers) {
            this.versionCode = versionCode;
            Set<String> normalized = new HashSet<>();
            for (String signer : signers) {
                if (signer != null && signer.matches("[0-9a-fA-F]{64}"))
                    normalized.add(signer.toLowerCase(Locale.ROOT));
            }
            this.signers = Collections.unmodifiableSet(normalized);
        }
        boolean acceptsUpdate(long candidate, Collection<String> candidateSigners) {
            if (candidate <= versionCode || signers.isEmpty() ||
                    candidateSigners.size() != signers.size()) return false;
            Set<String> normalized = new HashSet<>();
            for (String signer : candidateSigners) {
                if (signer == null || !signer.matches("[0-9a-fA-F]{64}")) return false;
                normalized.add(signer.toLowerCase(Locale.ROOT));
            }
            return normalized.equals(signers);
        }
    }

    static Snapshot from(PackageInfo info) throws Exception {
        if (info == null || info.signingInfo == null) return null;
        Signature[] raw = info.signingInfo.getApkContentsSigners();
        if (raw == null || raw.length < 1 || raw.length > 4) return null;
        Set<String> hashes = new HashSet<>();
        for (Signature signature : raw)
            hashes.add(InternalFdroidStore.hex(MessageDigest.getInstance("SHA-256")
                    .digest(signature.toByteArray())));
        return new Snapshot(info.getLongVersionCode(), hashes);
    }

    static Map<String, Snapshot> read(Context context) throws Exception {
        Map<String, Snapshot> result = new HashMap<>();
        for (PackageInfo info : context.getPackageManager()
                .getInstalledPackages(PackageManager.GET_SIGNING_CERTIFICATES)) {
            Snapshot snapshot = from(info);
            if (snapshot != null && !snapshot.signers.isEmpty())
                result.put(info.packageName, snapshot);
        }
        return result;
    }
}
