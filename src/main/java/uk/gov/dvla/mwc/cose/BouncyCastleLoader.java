package uk.gov.dvla.mwc.cose;

import java.security.Security;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

public final class BouncyCastleLoader {
    private static BouncyCastleLoader singleInstance = null;

    /**
     * Flag indicating whether the BouncyCastle provider has been loaded.
     */
    private boolean bouncyCastleLoaded = false;

    private BouncyCastleLoader() {
    }

    public static synchronized BouncyCastleLoader getInstance() {
        if (singleInstance == null) {
            singleInstance = new BouncyCastleLoader();
        }
        return singleInstance;
    }

    /**
     * Ensures that the BouncyCastle security provider is loaded.
     * This method is idempotent and will only load the provider once.
     */
    public void ensureBouncyCastleLoaded() {
        if (!bouncyCastleLoaded) {
            Security.setProperty("crypto.policy", "unlimited");
            Security.addProvider(new BouncyCastleProvider());
            bouncyCastleLoaded = true;
        }
    }
}
