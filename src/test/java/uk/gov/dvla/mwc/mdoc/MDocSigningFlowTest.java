package uk.gov.dvla.mwc.mdoc;

import java.io.File;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;

import uk.gov.dvla.mwc.cose.KeyCert;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.enums.DigestAlgorithm;

class MDocSigningFlowTest {

    private KeyCert readKeyCert() {
        File publicCertificate = new File("src/test/resources/x509cert.pem");
        return KeyCert.fromFiles(null, publicCertificate);
    }

    private Document mockDocument() {
        Document mockDocument = Mockito.mock(Document.class);
        when(mockDocument.getDocType()).thenReturn("org.iso.18013.5.1.mDL");
        when(mockDocument.encodeNamespaces()).thenReturn("mock namespaces".getBytes(StandardCharsets.UTF_8));
        try {
            when(mockDocument.generateDigests(DigestAlgorithm.SHA256))
                    .thenReturn("mock digests".getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            fail("Unexpected exception in mock setup: " + e.getMessage());
        }
        return mockDocument;
    }

    @Test
    @DisplayName("prepareForSigning/getToSign/buildWithSignature produces encoded issuerSigned")
    void endToEnd_signing_flow_success() {
        // Arrange
        Document doc = mockDocument();
        KeyCert keyCert = readKeyCert();

        MDoc builder = MDoc.builder()
                .setDocument(doc)
                .setIssuerKey(keyCert)
                .setValidForDays(1);

        // Act
        builder.prepareForSigning();
        byte[] toSign = builder.getToSign();
        assertNotNull(toSign);
        assertTrue(toSign.length > 0);

        byte[] signature;
        try {
            File publicCertificate = new File("src/test/resources/x509cert.pem");
            File privateKey = new File("src/test/resources/private.pem");
            KeyCert keyWithPriv = KeyCert.fromFiles(privateKey, publicCertificate);
            signature = keyWithPriv.signData(toSign);
        } catch (Exception e) {
            fail("Unexpected exception while signing: " + e.getMessage());
            return;
        }

        byte[] encoded = builder.buildWithSignature(signature);

        // Assert
        assertNotNull(encoded);
        String encodedStr = new String(encoded, StandardCharsets.UTF_8);
        assertTrue(encodedStr.contains("issuerAuth"));
        assertTrue(encodedStr.contains("nameSpaces"));
    }

    @Test
    @DisplayName("buildWithSignature twice throws due to double signing prevention")
    void buildWithSignature_twice_throws() {
        // Arrange
        Document doc = mockDocument();
        KeyCert keyCert = readKeyCert();

        MDoc builder = MDoc.builder()
                .setDocument(doc)
                .setIssuerKey(keyCert)
                .setValidForDays(1)
                .prepareForSigning();

        byte[] toSign = builder.getToSign();
        byte[] signature;
        try {
            File publicCertificate = new File("src/test/resources/x509cert.pem");
            File privateKey = new File("src/test/resources/private.pem");
            KeyCert keyWithPriv = KeyCert.fromFiles(privateKey, publicCertificate);
            signature = keyWithPriv.signData(toSign);
        } catch (Exception e) {
            fail("Unexpected exception while signing: " + e.getMessage());
            return;
        }

        byte[] first = builder.buildWithSignature(signature);
        assertNotNull(first);

        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> builder.buildWithSignature(signature));
        assertEquals("IssuerSigned has already been signed", ex.getMessage());
    }
}
