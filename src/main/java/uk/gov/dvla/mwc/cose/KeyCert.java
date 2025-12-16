package uk.gov.dvla.mwc.cose;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import uk.gov.dvla.mwc.exceptions.ValidationException;

/**
 * Class for managing EC private keys and X.509 certificates.
 * Provides functionality to load keys and certificates from PEM files
 * and access their properties.
 */
public final class KeyCert {
    /**
     * The EC private key used for signing.
     */
    private final PrivateKey privateKey;

    /**
     * The X.509 certificate associated with the private key.
     */
    private final X509Certificate certificate;

    private final PubKey pubKey;

    /**
     * Constructs a KeyCert with the specified private key and certificate.
     *
     * @param privateKey  The EC private key
     * @param certificate The X.509 certificate
     */
    @SuppressFBWarnings("EI_EXPOSE_REP2")
    public KeyCert(final PrivateKey privateKey, final X509Certificate certificate) {
        this.privateKey = privateKey;
        this.certificate = certificate;
        this.pubKey = new PubKey(certificate.getPublicKey());
    }

    @SuppressFBWarnings("EI_EXPOSE_REP2")
    public KeyCert(final X509Certificate certificate) {
        this.privateKey = null;
        this.certificate = certificate;
        this.pubKey = new PubKey(certificate.getPublicKey());
    }

    /**
     * Creates a KeyCert from PEM files containing a private key and certificate.
     *
     * @param privateFile The file containing the PEM-encoded private key
     * @param certFile    The file containing the PEM-encoded certificate
     * @return A new KeyCert instance
     * @throws ValidationException If loading the key or certificate fails
     */
    public static KeyCert fromFiles(final File privateFile, final File certFile) {
        try {
            PrivateKey privateKey = loadPrivateKeyFromFile(privateFile);
            X509Certificate certificate = loadCertificateFromFile(certFile);
            return new KeyCert(privateKey, certificate);
        } catch (IOException | IllegalArgumentException | CertificateException e) {
            throw new ValidationException("Failed to load key or certificate from streams.");
        }
    }

    public static KeyCert fromStreams(final InputStream privateFile, final InputStream certFile) {
        try {
            PrivateKey privateKey = loadPrivateKeyFromStream(privateFile);
            X509Certificate certificate = loadCertificateFromStream(certFile);
            return new KeyCert(privateKey, certificate);
        } catch (IOException | IllegalArgumentException | CertificateException e) {
            throw new ValidationException("Failed to load key or certificate from streams.");
        }
    }

    /**
     * Loads an EC private key from a PEM file.
     *
     * @param file The file containing the PEM-encoded private key
     * @return The loaded EC private key
     * @throws IOException If an I/O error occurs while reading the file
     */
    public static PrivateKey loadPrivateKeyFromFile(final File file) throws IOException {
        if (file == null) {
            return null;
        }
        try (Reader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            return readerToPrivateKey(reader);
        }
    }

    /**
     * Loads an X.509 certificate from a PEM file.
     *
     * @param file The file containing the PEM-encoded certificate
     * @return The loaded X.509 certificate
     * @throws IOException              If an I/O error occurs while reading the file
     * @throws CertificateException     If the certificate cannot be parsed
     * @throws IllegalArgumentException If the file does not contain a valid certificate
     */
    public static X509Certificate loadCertificateFromFile(final File file) throws IOException, CertificateException {
        try (Reader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            return readerToCertificate(reader);
        }
    }

    /**
     * Loads an EC private key from a PEM file.
     *
     * @param inputStream The file containing the PEM-encoded private key
     * @return The loaded EC private key
     * @throws IOException If an I/O error occurs while reading the file
     */
    public static PrivateKey loadPrivateKeyFromStream(final InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return null;
        }
        try (Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
            return readerToPrivateKey(reader);
        }
    }

    /**
     * Loads an X.509 certificate from a PEM file.
     *
     * @param inputStream The file containing the PEM-encoded certificate
     * @return The loaded X.509 certificate
     * @throws IOException              If an I/O error occurs while reading the file
     * @throws CertificateException     If the certificate cannot be parsed
     * @throws IllegalArgumentException If the file does not contain a valid certificate
     */
    public static X509Certificate loadCertificateFromStream(final InputStream inputStream) throws IOException,
            CertificateException {
        try (Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
            return readerToCertificate(reader);
        }
    }

    /**
     * Loads an EC private key from a PEM file.
     *
     * @param reader The reader of the PEM-encoded private key
     * @return The loaded EC private key
     * @throws IOException If an I/O error occurs while reading the file
     */
    private static PrivateKey readerToPrivateKey(final Reader reader) throws IOException {
        BouncyCastleLoader.getInstance().ensureBouncyCastleLoaded();

        try (PEMParser pemParser = new PEMParser(reader)) {
            JcaPEMKeyConverter converter = new JcaPEMKeyConverter();
            PrivateKeyInfo privateKeyInfo = PrivateKeyInfo.getInstance(pemParser.readObject());

            return converter.setProvider("BC").getPrivateKey(privateKeyInfo);
        }
    }

    /**
     * Loads an X.509 certificate from a PEM file.
     *
     * @param reader The reader of the PEM-encoded certificate
     * @return The loaded X.509 certificate
     * @throws IOException              If an I/O error occurs while reading the file
     * @throws CertificateException     If the certificate cannot be parsed
     * @throws IllegalArgumentException If the file does not contain a valid certificate
     */
    private static X509Certificate readerToCertificate(final Reader reader) throws IOException, CertificateException {
        BouncyCastleLoader.getInstance().ensureBouncyCastleLoaded();

        try (PEMParser pemParser = new PEMParser(reader)) {

            Object pemObject = pemParser.readObject();
            if (pemObject instanceof X509CertificateHolder certHolder) {
                return new JcaX509CertificateConverter().setProvider("BC").getCertificate(certHolder);
            } else {
                throw new IllegalArgumentException("Not a valid certificate PEM file");
            }
        }
    }

    /**
     * Creates a copy of this KeyCert instance.
     *
     * @return A new KeyCert instance with the same private key and certificate
     */
    public KeyCert copy() {
        return new KeyCert(privateKey, certificate);
    }

    /**
     * Gets the signature algorithm name from the certificate.
     *
     * @return The signature algorithm name
     */
    public String getAlgorithm() {
        return certificate.getSigAlgName();
    }

    public PubKey getPublicKey() {
        return this.pubKey.copy();
    }

    public boolean hasPrivateKey() {
        return this.privateKey != null;
    }

    @SuppressFBWarnings("EI_EXPOSE_REP")
    public X509Certificate getCertificate() {
        return this.certificate;
    }

    public byte[] signSigStructure(byte[] sigStructure) throws NoSuchAlgorithmException, NoSuchProviderException,
            InvalidKeyException, SignatureException, IOException {
        if (this.privateKey == null) {
            throw new IllegalStateException("Cannot sign without a private key");
        }
        byte[] signed = signData(sigStructure);

        return normaliseSignature(signed);
    }

    public byte[] signData(byte[] data) throws NoSuchAlgorithmException, NoSuchProviderException, InvalidKeyException
            , SignatureException {
        if (this.privateKey == null) {
            throw new IllegalStateException("Cannot sign without a private key");
        }
        BouncyCastleLoader.getInstance().ensureBouncyCastleLoaded();

        Signature signature = Signature.getInstance(getAlgorithm(), "BC");
        signature.initSign(this.privateKey);
        signature.update(data);
        return signature.sign();
    }

    public byte[] normaliseSignature(byte[] signature) throws IOException {
        // Need to convert signature to COSE compatible
        if (this.pubKey.isEC2()) {
            int coordinateSize = switch (this.pubKey.getCurveType()) {
                case P256 -> 32;
                case P384 -> 48;
                case P521 -> 66;
                default -> 0;
            };
            if (coordinateSize > 0) {
                return ASN1Converter.convert(signature, coordinateSize);
            }
        }

        // No conversion needed, return original
        return signature;
    }
}
