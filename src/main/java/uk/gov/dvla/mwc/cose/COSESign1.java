package uk.gov.dvla.mwc.cose;

import java.security.cert.CertificateEncodingException;
import java.util.List;

import uk.gov.dvla.mwc.cbor.DataArray;
import uk.gov.dvla.mwc.cbor.DataItem;
import uk.gov.dvla.mwc.enums.CBORTag;
import uk.gov.dvla.mwc.enums.DigestAlgorithm;

/**
 * Represents a COSE_Sign1 structure as defined in RFC 8152.
 * This class provides functionality to create and encode COSE_Sign1 messages,
 * which are used for single signature operations.
 */
public class COSESign1 extends DataArray {

    // Unused field for mDoc, but required for COSESign1, so default to empty byte string
    protected final byte[] externalAad = new byte[0];
    protected byte[] protectedHeaderBytes;

    /**
     * Encodes this object as a COSE_Sign1 tagged message.
     * Applies the COSE_Sign1 tag (18) to the encoded data array.
     *
     * @return The encoded COSE_Sign1 message as a byte array
     */
    public byte[] encodeAsCOSESign1() {
        return concatHeaderValue(encodeTag(CBORTag.COSE_SIGN1), encode());
    }

    /**
     * Generates a protected header for the COSE_Sign1 structure.
     * The header includes the algorithm identifier from the provided key.
     *
     * @param key             The key and certificate containing the algorithm information
     * @param digestAlgorithm The algorithm to be used to generate the protected header
     * @return The encoded protected header as a byte array
     */
    protected byte[] generateProtectedHeader(KeyCert key, DigestAlgorithm digestAlgorithm) {
        int coseAlgorithm = switch (digestAlgorithm) {
            case SHA256 -> key.getPublicKey().isEC2() ? -7 : -37;
            case SHA384 -> key.getPublicKey().isEC2() ? -35 : -38;
            case SHA512 -> key.getPublicKey().isEC2() ? -36 : -39;
        };
        DataItem header = new DataItem();
        header.addIdPair(1, fromInteger(coseAlgorithm));
        protectedHeaderBytes = header.encodeAsMap();
        return protectedHeaderBytes;
    }

    protected byte[] generateUnprotectedHeader(List<KeyCert> keys) throws CertificateEncodingException {
        DataItem header = new DataItem();
        // COSE Header parameter x5Chain: 33

        if (keys.size() > 1) {
            // For multiple certificates
            DataArray x5chain = new DataArray();
            for (KeyCert key : keys) {
                x5chain.addMap(fromByteString(key.getCertificate().getEncoded()));
            }
            header.addIdPair(33, x5chain.encode());
        } else if (keys.size() == 1) {
            // Singular certificate can be encoded as a byte string
            header.addIdPair(33, fromByteString(keys.getFirst().getCertificate().getEncoded()));
        }

        return header.encodeAsMap();
    }

    protected byte[] generateSigStructure(DataItem payload) {
        DataArray sigStructure = new DataArray();
        sigStructure.addMap(fromString("Signature1"));
        sigStructure.addMap(fromByteString(this.protectedHeaderBytes));
        sigStructure.addMap(fromByteString(this.externalAad));
        sigStructure.addMap(fromByteString(payload.encodeAsDataItem()));
        return sigStructure.encode();
    }
}
