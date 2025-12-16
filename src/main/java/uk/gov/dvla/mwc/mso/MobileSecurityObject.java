package uk.gov.dvla.mwc.mso;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SignatureException;
import java.security.cert.CertificateEncodingException;
import java.util.List;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import uk.gov.dvla.mwc.cbor.DataItem;
import uk.gov.dvla.mwc.cose.COSESign1;
import uk.gov.dvla.mwc.cose.KeyCert;
import uk.gov.dvla.mwc.cose.PubKey;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.enums.DigestAlgorithm;
import uk.gov.dvla.mwc.exceptions.ValidationException;

/**
 * Represents a Mobile Security Object (MSO) as defined in the ISO 18013-5 standard.
 * The MSO is a signed data structure that contains document information, validity information,
 * and cryptographic digests of document data elements.
 * It extends COSESign1 to inherit COSE signing functionality.
 */
public class MobileSecurityObject extends COSESign1 {

    private final byte[] toSign;
    private final KeyCert key;

    /**
     * Constructs a new Mobile Security Object with the specified parameters.
     *
     * @param document        The document to include in the MSO
     * @param keys            The key and certificates used for signing
     * @param digestAlgorithm The algorithm used for calculating digests
     * @param validityInfo    The validity information for the document
     * @param deviceKey       The device key (optional can be null)
     * @param status          The revocation status information (optional, can be null)
     */
    @SuppressFBWarnings("CT_CONSTRUCTOR_THROW")
    public MobileSecurityObject(Document document, List<KeyCert> keys, DigestAlgorithm digestAlgorithm,
                                ValidityInfo validityInfo, PubKey deviceKey, RevocationStatus status) {
        try {
            this.key = keys.stream()
                    .filter(KeyCert::hasPrivateKey)
                    .findFirst()
                    .orElse(keys.get(0))
                    .copy();
            DataItem payload = generatePayload(document, digestAlgorithm, validityInfo, deviceKey, status);
            addMap(fromByteString(generateProtectedHeader(key, digestAlgorithm)));
            addMap(generateUnprotectedHeader(keys));
            addMap(fromByteString(payload.encodeAsDataItem()));

            toSign = generateSigStructure(payload);
            if (this.key.hasPrivateKey()) {
                addMap(fromByteString(key.signSigStructure(toSign)));
            }
        } catch (NoSuchAlgorithmException | CertificateEncodingException | SignatureException
                 | NoSuchProviderException | InvalidKeyException | IOException exception) {
            throw new ValidationException("Failed to generate MSO: " + exception.getMessage());
        }
    }

    public byte[] getToSign() {
        return toSign.clone();
    }

    public void attachSignature(byte[] signature) {
        try {
            addMap(fromByteString(key.normaliseSignature(signature)));
        } catch (IOException exception) {
            throw new ValidationException("Failed to attach signature to MSO: " + exception.getMessage());
        }
    }

    /**
     * Generates the payload for the Mobile Security Object.
     * The payload includes document type, digest algorithm, value digests, validity information,
     * and optionally device key information and status information.
     *
     * @param document        The document to include in the payload
     * @param digestAlgorithm The algorithm used for calculating digests
     * @param validityInfo    The validity information for the document
     * @param deviceKey       The device key (optional can be null)
     * @param status          The revocation status information (optional, can be null)
     * @return A DataItem containing the encoded payload
     * @throws NoSuchAlgorithmException If the specified digest algorithm is not available
     */
    private DataItem generatePayload(Document document, DigestAlgorithm digestAlgorithm, ValidityInfo validityInfo,
                                     PubKey deviceKey, RevocationStatus status) throws NoSuchAlgorithmException {
        DataItem payload = new DataItem();
        payload.addPair("version", fromString("1.0"));
        payload.addPair("digestAlgorithm", fromString(digestAlgorithm.toString()));
        payload.addPair("docType", fromString(document.getDocType()));
        payload.addPair("valueDigests", document.generateDigests(digestAlgorithm));
        payload.addPair("validityInfo", validityInfo.encodeAsMap());
        if (deviceKey != null) {
            payload.addPair("deviceKeyInfo", deviceKey.encode(document.getNamespaceKeys()));
        }
        if (status != null) {
            payload.addPair("status", status.encodeAsMap());
        }

        return payload;
    }
}
