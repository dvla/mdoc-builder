package uk.gov.dvla.mwc.mdoc;

import java.security.PublicKey;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import uk.gov.dvla.mwc.cbor.ByteConversion;
import uk.gov.dvla.mwc.cbor.DataItem;
import uk.gov.dvla.mwc.cose.KeyCert;
import uk.gov.dvla.mwc.cose.PubKey;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.enums.DigestAlgorithm;
import uk.gov.dvla.mwc.issuersigned.IssuerSigned;
import uk.gov.dvla.mwc.mso.RevocationStatus;
import uk.gov.dvla.mwc.mso.ValidityInfo;

/**
 * Builder class for creating mobile documents (mDocs).
 * Provides a fluent interface for configuring and building mDoc instances.
 */
public final class MDoc {

    /**
     * The issuer's key and certificate.
     */
    private final List<KeyCert> keyCertList = new ArrayList<>();

    /**
     * The document to be included in the mDoc.
     */
    private Document document;

    /**
     * Validity information for the mDoc.
     */
    private ValidityInfo validityInfo;

    /**
     * The digest algorithm to use for hashing.
     * Defaults to SHA256.
     */
    private DigestAlgorithm digestAlgorithm = DigestAlgorithm.SHA256;

    /**
     * The revocation status information.
     * Null if not set.
     */
    private RevocationStatus status = null;

    /**
     * The device key.
     * Null if not set.
     */
    private PubKey deviceKey = null;

    private IssuerSigned issuerSigned;

    /**
     * Private constructor to enforce the builder pattern.
     */
    private MDoc() {
    }

    /**
     * Creates a new MDoc builder instance.
     *
     * @return A new MDoc builder
     */
    public static MDoc builder() {
        return new MDoc();
    }

    /**
     * Sets the document to be included in the mDoc.
     *
     * @param doc The document to include
     * @return This builder instance for method chaining
     */
    public MDoc setDocument(final Document doc) {
        this.document = doc;
        return this;
    }

    /**
     * Sets the validity period for the mDoc.
     * The validity period starts from now and extends for the specified duration.
     *
     * @param validFor The duration for which the mDoc will be valid
     * @return This builder instance for method chaining
     */
    public MDoc setValidFor(final Duration validFor) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime validUntil = now.plus(validFor);
        this.validityInfo = new ValidityInfo(now, now, validUntil);
        return this;
    }

    /**
     * Sets the validity period for the mDoc.
     * The validity period starts from now and extends for the specified duration.
     *
     * @param validUntil The dateTime the mDoc will expire
     * @return This builder instance for method chaining
     */
    public MDoc setValidUntil(final LocalDateTime validUntil) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        this.validityInfo = new ValidityInfo(now, now, validUntil);
        return this;
    }

    /**
     * Sets the validity period for the mDoc using an int representing days.
     * Convenience method that converts days to a Duration.
     *
     * @param validFor The number of days for which the mDoc will be valid
     * @return This builder instance for method chaining
     */
    public MDoc setValidForDays(final int validFor) {
        return setValidFor(Duration.ofDays(validFor));
    }

    /**
     * Sets the issuer's key and certificate.
     *
     * @param key The issuer's key and certificate
     * @return This builder instance for method chaining
     */
    public MDoc setIssuerKey(final KeyCert key) {
        this.keyCertList.add(key.copy());
        return this;
    }

    /**
     * Sets the issuer's key and certificate.
     *
     * @param keys The issuer's additional certificates
     * @return This builder instance for method chaining
     */
    public MDoc setAdditionalCerts(final List<KeyCert> keys) {
        this.keyCertList.addAll(keys);
        return this;
    }

    /**
     * Sets the revocation status information.
     *
     * @param statusId  The status identifier
     * @param statusUri The URI for checking the status
     * @return This builder instance for method chaining
     */
    public MDoc setStatus(final int statusId, final String statusUri) {
        this.status = new RevocationStatus(statusId, statusUri);
        return this;
    }

    /**
     * Sets the digest algorithm by name.
     *
     * @param algorithm The name of the digest algorithm
     * @return This builder instance for method chaining
     */
    public MDoc setDigestAlgorithm(final String algorithm) {
        for (DigestAlgorithm alg : DigestAlgorithm.values()) {
            if (alg.toString().equals(algorithm)) {
                this.digestAlgorithm = alg;
                break;
            }
        }
        return this;
    }

    /**
     * Sets the device key.
     *
     * @param key The device key
     * @return This builder instance for method chaining
     */
    public MDoc setDeviceKey(final PubKey key) {
        this.deviceKey = key.copy();
        return this;
    }

    public MDoc setDeviceKey(final PublicKey key) {
        this.deviceKey = new PubKey(key);
        return this;
    }

    /**
     * Sets the digest algorithm.
     *
     * @param algorithm The digest algorithm
     * @return This builder instance for method chaining
     */
    public MDoc setDigestAlgorithm(final DigestAlgorithm algorithm) {
        this.digestAlgorithm = algorithm;
        return this;
    }

    /**
     * Builds the mDoc and returns it as a byte array.
     * Build defaults as just the issuerSigned as that's the current standard
     *
     * @return The encoded mDoc as a byte array
     */
    public byte[] build() {
        return buildAsIssuerSigned();
    }

    public byte[] buildAsDeviceResponse() {
        DeviceResponse response = new DeviceResponse(build());
        return response.encodeAsMap();
    }

    public byte[] buildAsIssuerSigned() {
        return buildIssuerSigned().getEncoded();
    }

    public byte[] buildAsMdoc() {
        DataItem mdoc = new DataItem();
        mdoc.addPair("docType", mdoc.fromString(document.getDocType()));
        mdoc.addPair("issuerSigned", buildIssuerSigned().getEncoded());
        return mdoc.encodeAsMap();
    }

    /**
     * Builds the mDoc and returns it as a hexadecimal string.
     *
     * @return The encoded mDoc as a hexadecimal string
     */
    public String buildToHex() {
        return ByteConversion.toHex(build());
    }

    /**
     * Builds the mDoc and returns it as a Base64 string.
     *
     * @return The encoded mDoc as a Base64 string
     */
    public String buildToBase64() {
        return ByteConversion.toBase64(build());
    }

    public MDoc prepareForSigning() {
        issuerSigned = buildIssuerSigned();
        return this;
    }

    public byte[] getToSign() {
        return issuerSigned.getToSign();
    }

    public byte[] buildWithSignature(byte[] signature) {
        issuerSigned.attachSignature(signature);
        return issuerSigned.getEncoded();
    }

    /**
     * Builds the IssuerSigned part of the mDoc.
     *
     * @return The IssuerSigned object
     */
    private IssuerSigned buildIssuerSigned() {
        return new IssuerSigned(this.document, this.keyCertList, this.digestAlgorithm, this.validityInfo,
                this.deviceKey,
                this.status);
    }
}
