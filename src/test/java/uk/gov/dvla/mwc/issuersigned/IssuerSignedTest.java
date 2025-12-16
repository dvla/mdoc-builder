package uk.gov.dvla.mwc.issuersigned;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;

import uk.gov.dvla.mwc.cose.KeyCert;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.enums.DigestAlgorithm;
import uk.gov.dvla.mwc.mso.ValidityInfo;

class IssuerSignedTest {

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
    @DisplayName("getEncoded throws before signature is attached")
    void getEncoded_beforeSigning_throws() {
        // Arrange
        Document doc = mockDocument();
        KeyCert keyCert = readKeyCert();
        ValidityInfo validityInfo = Mockito.mock(ValidityInfo.class);
        when(validityInfo.encodeAsMap()).thenReturn("validity".getBytes(StandardCharsets.UTF_8));

        IssuerSigned issuerSigned = new IssuerSigned(doc, List.of(keyCert), DigestAlgorithm.SHA256,
                validityInfo, null, null);

        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, issuerSigned::getEncoded);
        assertEquals("IssuerSigned has not been signed yet", ex.getMessage());
    }

    @Test
    @DisplayName("attachSignature attaches once and prevents double signing")
    void attachSignature_once_thenSecondTime_throws() {
        // Arrange
        Document doc = mockDocument();
        KeyCert keyCert = readKeyCert();
        ValidityInfo validityInfo = Mockito.mock(ValidityInfo.class);
        when(validityInfo.encodeAsMap()).thenReturn("validity".getBytes(StandardCharsets.UTF_8));

        IssuerSigned issuerSigned = new IssuerSigned(doc, List.of(keyCert), DigestAlgorithm.SHA256,
                validityInfo, null, null);

        byte[] toSign = issuerSigned.getToSign();
        assertNotNull(toSign);
        assertTrue(toSign.length > 0);

        // Sign using the same key material
        File publicCertificate = new File("src/test/resources/x509cert.pem");
        File privateKey = new File("src/test/resources/private.pem");
        KeyCert keyWithPriv = KeyCert.fromFiles(privateKey, publicCertificate);
        byte[] signed;
        try {
            signed = keyWithPriv.signData(toSign);
        } catch (Exception e) {
            fail("Unexpected exception while signing: " + e.getMessage());
            return; // unreachable, but required for compilation
        }

        // Act
        assertDoesNotThrow(() -> issuerSigned.attachSignature(signed));
        byte[] encoded = issuerSigned.getEncoded();

        // Assert
        assertNotNull(encoded);
        String encodedStr = new String(encoded, StandardCharsets.UTF_8);
        assertTrue(encodedStr.contains("issuerAuth"));
        assertTrue(encodedStr.contains("nameSpaces"));

        // Second attach should fail
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> issuerSigned.attachSignature(signed));
        assertEquals("IssuerSigned has already been signed", ex.getMessage());
    }
}
