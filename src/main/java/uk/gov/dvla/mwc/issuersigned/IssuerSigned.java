package uk.gov.dvla.mwc.issuersigned;

import java.util.List;

import uk.gov.dvla.mwc.cbor.DataItem;
import uk.gov.dvla.mwc.cose.KeyCert;
import uk.gov.dvla.mwc.cose.PubKey;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.enums.DigestAlgorithm;
import uk.gov.dvla.mwc.mso.MobileSecurityObject;
import uk.gov.dvla.mwc.mso.RevocationStatus;
import uk.gov.dvla.mwc.mso.ValidityInfo;

/**
 * Represents the issuer-signed portion of a mobile document.
 * This class encapsulates the document type and issuer-signed data,
 * which includes namespaces and issuer authentication information.
 * It extends DataItem to inherit CBOR encoding functionality.
 */
public final class IssuerSigned extends DataItem {

    private final Document document;
    private final MobileSecurityObject mso;
    private byte[] encodedDocument;

    /**
     * Constructs a new IssuerSigned with the specified parameters.
     *
     * @param document        The document to include
     * @param keys             The key and certificates used for signing
     * @param digestAlgorithm The algorithm used for calculating digests
     * @param validityInfo    The validity information for the document
     * @param deviceKey       The device key (optional can be null)
     * @param status          The revocation status information (optional, can be null)
     */
    public IssuerSigned(final Document document, final List<KeyCert> keys, final DigestAlgorithm digestAlgorithm,
                        final ValidityInfo validityInfo, final PubKey deviceKey, final RevocationStatus status) {
        this.document = document;
        this.mso = buildMso(keys, digestAlgorithm, validityInfo, deviceKey, status);

        if (keys.stream().anyMatch(KeyCert::hasPrivateKey)) {
            this.encodedDocument = encodeDocument();
        } else {
            this.encodedDocument = null;
        }
    }

    public byte[] getEncoded() {
        if (encodedDocument == null) {
            throw new IllegalStateException("IssuerSigned has not been signed yet");
        }
        return encodedDocument.clone();
    }

    public byte[] getToSign() {
        return mso.getToSign();
    }

    public void attachSignature(byte[] signature) {
        if (encodedDocument != null) {
            throw new IllegalStateException("IssuerSigned has already been signed");
        }
        mso.attachSignature(signature);
        this.encodedDocument = encodeDocument();
    }

    /**
     * Encodes the document into a CBOR map containing namespaces and issuer authentication.
     * Creates a Mobile Security Object for issuer authentication.
     *
     * @param keys             The key and certificates used for signing
     * @param digestAlgorithm The algorithm used for calculating digests
     * @param validityInfo    The validity information for the document
     * @param deviceKey       The device key (optional can be null)
     * @param status          The revocation status information (optional, can be null)
     * @return The encoded document as a byte array
     */
    private MobileSecurityObject buildMso(final List<KeyCert> keys,
                                          final DigestAlgorithm digestAlgorithm,
                                          final ValidityInfo validityInfo, final PubKey deviceKey,
                                          final RevocationStatus status) {
        return new MobileSecurityObject(document, keys, digestAlgorithm, validityInfo, deviceKey,
                status);
    }

    private byte[] encodeDocument() {
        DataItem item = new DataItem();
        item.addPair("nameSpaces", document.encodeNamespaces());
        // We don't require it tagged, so just use encode() instead of encodeAsCOSESign1()
        item.addPair("issuerAuth", mso.encode());
        return item.encodeAsMap();
    }
}
