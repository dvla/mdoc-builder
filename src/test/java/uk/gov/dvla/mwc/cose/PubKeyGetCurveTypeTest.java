package uk.gov.dvla.mwc.cose;

import org.bouncycastle.jce.ECNamedCurveTable;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jce.spec.ECNamedCurveParameterSpec;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import uk.gov.dvla.mwc.enums.EllipticCurves;
import uk.gov.dvla.mwc.exceptions.ValidationException;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.security.interfaces.RSAPublicKey;

import static org.junit.jupiter.api.Assertions.*;

class PubKeyGetCurveTypeTest {

    @BeforeAll
    static void addBC() {
        if (Security.getProvider("BC") == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }

    private KeyPair generateEC(String curveName) throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC", "BC");
        ECNamedCurveParameterSpec spec = ECNamedCurveTable.getParameterSpec(curveName);
        kpg.initialize(new org.bouncycastle.jce.spec.ECParameterSpec(
                spec.getCurve(), spec.getG(), spec.getN(), spec.getH(), spec.getSeed()));
        return kpg.generateKeyPair();
    }

    @Test
    void getCurveType_returnsP256_for_secp256r1_and_prime256v1() throws Exception {
        // secp256r1
        KeyPair kp1 = generateEC("secp256r1");
        PubKey pub1 = new PubKey(kp1.getPublic());
        assertEquals(EllipticCurves.P256, pub1.getCurveType());

        // prime256v1
        KeyPair kp2 = generateEC("prime256v1");
        PubKey pub2 = new PubKey(kp2.getPublic());
        assertEquals(EllipticCurves.P256, pub2.getCurveType());
    }

    @Test
    void getCurveType_returnsP384_and_P521_for_known_curves() throws Exception {
        KeyPair kp384 = generateEC("secp384r1");
        assertEquals(EllipticCurves.P384, new PubKey(kp384.getPublic()).getCurveType());

        KeyPair kp521 = generateEC("secp521r1");
        assertEquals(EllipticCurves.P521, new PubKey(kp521.getPublic()).getCurveType());
    }

    @Test
    void getCurveType_throws_for_nonEC_key() throws NoSuchAlgorithmException {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(1024);
        RSAPublicKey rsaPub = (RSAPublicKey) kpg.generateKeyPair().getPublic();
        PubKey pk = new PubKey(rsaPub);
        assertThrows(IllegalArgumentException.class, pk::getCurveType);
    }

    @Test
    void getCurveType_throwsValidation_for_unsupported_curve() throws Exception {
        // Choose a curve unlikely mapped in EllipticCurves but present in provider; if it maps, this still exercises
        // fromValue fallback
        KeyPair kp = generateEC("sect163k1"); // binary curve
        PubKey pk = new PubKey(kp.getPublic());
        // For binary curves, ECNamedCurveTable will not match to P256/P384/P521 and fromValue will throw, leading to
        // ValidationException in fallback
        assertThrows(ValidationException.class, pk::getCurveType);
    }
}
