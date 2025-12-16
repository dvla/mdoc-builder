package uk.gov.dvla.mwc.cose;

import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.ECPoint;
import java.util.Enumeration;
import java.util.List;

import org.bouncycastle.asn1.x9.ECNamedCurveTable;
import org.bouncycastle.jce.provider.JCEECPublicKey;
import org.bouncycastle.jce.spec.ECNamedCurveParameterSpec;
import org.bouncycastle.jce.spec.ECParameterSpec;
import org.bouncycastle.math.ec.ECCurve;
import static org.bouncycastle.asn1.x9.ECNamedCurveTable.getByName;

import uk.gov.dvla.mwc.cbor.DataArray;
import uk.gov.dvla.mwc.cbor.DataItem;
import uk.gov.dvla.mwc.enums.EllipticCurves;
import uk.gov.dvla.mwc.enums.KeyType;
import uk.gov.dvla.mwc.exceptions.ValidationException;

/**
 * Represents a COSE Key structure as defined in RFC 8152.
 * This class encapsulates a public key and provides methods to encode it in CBOR format.
 */
public final class PubKey extends DataItem {

    /**
     * The public key to be encoded.
     */
    private final PublicKey publicKey;
    private final KeyType keyType;

    /**
     * Constructs a PubKey with the specified public key.
     *
     * @param key The public key to be encoded
     */
    public PubKey(final PublicKey key) {
        BouncyCastleLoader.getInstance().ensureBouncyCastleLoaded();
        this.publicKey = key;

        if (key instanceof java.security.interfaces.ECPublicKey) {
            this.keyType = KeyType.EC2;
        } else if (key instanceof java.security.interfaces.RSAPublicKey) {
            this.keyType = KeyType.RSA;
        } else {
            String alg = key.getAlgorithm();
            KeyType temp;
            try {
                temp = KeyType.valueOf(alg);
            } catch (IllegalArgumentException e) {
                temp = KeyType.UNKNOWN;
            }
            this.keyType = temp;
        }
    }

    /**
     * Creates a copy of this PubKey instance.
     *
     * @return A new PubKey instance with the same public key
     */
    public PubKey copy() {
        return new PubKey(publicKey);
    }

    public boolean isEC2() {
        return this.keyType == KeyType.EC2;
    }

    public EllipticCurves getCurveType() {
        BouncyCastleLoader.getInstance().ensureBouncyCastleLoaded();

        if (this.keyType != KeyType.EC2) {
            throw new IllegalArgumentException("Key type must be EC2 for this method to work");
        }

        JCEECPublicKey ecKey = new JCEECPublicKey((java.security.interfaces.ECPublicKey) this.publicKey);
        ECParameterSpec spec = ecKey.getParameters();

        if (spec instanceof ECNamedCurveParameterSpec ecNamedCurveParameterSpec) {
            String crv = (ecNamedCurveParameterSpec).getName();
            return EllipticCurves.fromValue(crv);
        } else {
            // Use curve parameters to identify the curve
            org.bouncycastle.math.ec.ECCurve curve = spec.getCurve();

            // Check against known curves by comparing parameters
            if (curve.equals(getByName("secp256r1").getCurve())) {
                return EllipticCurves.P256;
            } else if (curve.equals(getByName("secp384r1").getCurve())) {
                return EllipticCurves.P384;
            } else if (curve.equals(getByName("secp521r1").getCurve())) {
                return EllipticCurves.P521;
            } else {
                return attemptCurveLookup(curve);
            }
        }
    }

    /**
     * Encodes the public key as a CBOR map.
     * The key is encoded with key type (kty) set to EC2 (2).
     *
     * @return The encoded COSE key as a byte array
     */
    public byte[] encode() {
        addDeviceKey();
        return encodeAsMap();
    }

    public byte[] encode(List<String> keyAuthorizationNamespaces) {
        addDeviceKey();
        DataItem keyAuthorizations = new DataItem();
        DataArray namespaces = new DataArray();
        for (String namespace : keyAuthorizationNamespaces) {
            namespaces.addMap(fromString(namespace));
        }
        keyAuthorizations.addPair("nameSpaces", namespaces.encode());

        addPair("keyAuthorizations", keyAuthorizations.encodeAsMap());
        return encodeAsMap();
    }

    private void addDeviceKey() {
        DataItem keyInfo = new DataItem();

        keyInfo.addIdPair(1, fromInteger(keyType.getValue()));
        switch (keyType) {
            case EC2:
                populateForEC2(keyInfo);
                break;
            case RSA:
                populateForRSA(keyInfo);
                break;
            default:
                throw new ValidationException("Unsupported key type: " + keyType.name());
        }
        addPair("deviceKey", keyInfo.encodeAsMap());
    }

    private void populateForEC2(DataItem keyInfo) {
        keyInfo.addIdPair(-1, fromInteger(getCurveType().getValue()));
        ECPoint keyW = ((java.security.interfaces.ECPublicKey) publicKey).getW();
        byte[] xCoordinate = keyW.getAffineX().toByteArray();
        byte[] yCoordinate = keyW.getAffineY().toByteArray();
        keyInfo.addIdPair(-2, fromByteString(xCoordinate));
        keyInfo.addIdPair(-3, fromByteString(yCoordinate));
    }

    private void populateForRSA(DataItem keyInfo) {
        keyInfo.addIdPair(-1, fromByteString(((RSAPublicKey) publicKey).getModulus().toByteArray()));
        keyInfo.addIdPair(-2, fromByteString(((RSAPublicKey) publicKey).getPublicExponent().toByteArray()));
    }

    private EllipticCurves attemptCurveLookup(ECCurve curve) {
        // More comprehensive approach: iterate through all named curves
        for (Enumeration<String> names = ECNamedCurveTable.getNames();
             names.hasMoreElements(); ) {
            String name = names.nextElement();
            org.bouncycastle.asn1.x9.X9ECParameters params =
                    getByName(name);

            if (curve.equals(params.getCurve())) {
                try {
                    return EllipticCurves.fromValue(name);
                } catch (IllegalArgumentException e) {
                    // Curve name doesn't map to our enum
                }
            }
        }

        throw new ValidationException("Unsupported elliptic curve");
    }
}
