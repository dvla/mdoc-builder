package uk.gov.dvla.mwc.mso;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import uk.gov.dvla.mwc.cose.KeyCert;
import uk.gov.dvla.mwc.cose.PubKey;
import uk.gov.dvla.mwc.documents.Document;
import uk.gov.dvla.mwc.enums.DigestAlgorithm;
import uk.gov.dvla.mwc.exceptions.ValidationException;

class MobileSecurityObjectTest {

    @Test
    @DisplayName("MobileSecurityObject constructor creates object with correct values")
    void constructor_validInput_createsObjectWithCorrectValues() throws NoSuchAlgorithmException {
        // Arrange
        Document mockDocument = Mockito.mock(Document.class);
        File publicCertificate = new File("src/test/resources/x509cert.pem");
        File privateKey = new File("src/test/resources/private.pem");
        KeyCert keyCert = KeyCert.fromFiles(privateKey, publicCertificate);
        PubKey mockKey = Mockito.mock(PubKey.class);
        DigestAlgorithm digestAlgorithm = DigestAlgorithm.SHA256;
        ValidityInfo mockValidityInfo = Mockito.mock(ValidityInfo.class);

        // Set up mock behaviour
        when(mockDocument.getDocType()).thenReturn("org.iso.18013.5.1.mDL");
        byte[] mockDigests = "mock digests".getBytes(StandardCharsets.UTF_8);
        when(mockDocument.generateDigests(digestAlgorithm)).thenReturn(mockDigests);
        byte[] mockNamespaces = "mock namespaces".getBytes(StandardCharsets.UTF_8);
        when(mockDocument.encodeNamespaces()).thenReturn(mockNamespaces);

        byte[] mockValidityInfoEncoded = "mock validity info".getBytes(StandardCharsets.UTF_8);
        when(mockValidityInfo.encodeAsMap()).thenReturn(mockValidityInfoEncoded);

        // Act
        MobileSecurityObject mso = new MobileSecurityObject(mockDocument, List.of(keyCert), digestAlgorithm,
                mockValidityInfo,
                mockKey, new RevocationStatus(1, "https://gov.uk"));

        // Assert
        byte[] encoded = mso.encode();
        assertNotNull(encoded);

        // The encoded map should have major type 4 (array)
        assertEquals(4, (encoded[0] & 0xE0) >> 5);

        // Check for the presence of the expected keys and values
        String encodedString = new String(encoded, StandardCharsets.UTF_8);
        assertTrue(encodedString.contains("version"));
        assertTrue(encodedString.contains("1.0"));

        assertTrue(encodedString.contains("digestAlgorithm"));
        assertTrue(encodedString.contains(digestAlgorithm.toString()));

        assertTrue(encodedString.contains("docType"));
        assertTrue(encodedString.contains("org.iso.18013.5.1.mDL"));

        assertTrue(encodedString.contains("valueDigests"));

        assertTrue(encodedString.contains("validityInfo"));
        assertTrue(encodedString.contains("status"));
    }

    @Test
    @DisplayName("MobileSecurityObject constructor creates object with correct values")
    void constructor_validInputWithoutStatus_createsObjectWithCorrectValues() throws NoSuchAlgorithmException {
        // Arrange
        Document mockDocument = Mockito.mock(Document.class);
        File publicCertificate = new File("src/test/resources/x509cert.pem");
        File privateKey = new File("src/test/resources/private.pem");
        KeyCert keyCert = KeyCert.fromFiles(privateKey, publicCertificate);
        DigestAlgorithm digestAlgorithm = DigestAlgorithm.SHA256;
        ValidityInfo mockValidityInfo = Mockito.mock(ValidityInfo.class);

        // Set up mock behaviour
        when(mockDocument.getDocType()).thenReturn("org.iso.18013.5.1.mDL");
        byte[] mockDigests = "mock digests".getBytes(StandardCharsets.UTF_8);
        when(mockDocument.generateDigests(digestAlgorithm)).thenReturn(mockDigests);
        byte[] mockNamespaces = "mock namespaces".getBytes(StandardCharsets.UTF_8);
        when(mockDocument.encodeNamespaces()).thenReturn(mockNamespaces);

        byte[] mockValidityInfoEncoded = "mock validity info".getBytes(StandardCharsets.UTF_8);
        when(mockValidityInfo.encodeAsMap()).thenReturn(mockValidityInfoEncoded);

        // Act
        MobileSecurityObject mso = new MobileSecurityObject(mockDocument, List.of(keyCert), digestAlgorithm,
                mockValidityInfo,
                null, null);

        // Assert
        byte[] encoded = mso.encode();
        assertNotNull(encoded);

        // The encoded map should have major type 4 (array)
        assertEquals(4, (encoded[0] & 0xE0) >> 5);

        // Check for the presence of the expected keys and values
        String encodedString = new String(encoded, StandardCharsets.UTF_8);

        assertFalse(encodedString.contains("status"));
    }

    @Test
    @DisplayName("MobileSecurityObject constructor passes through NoSuchAlgorithmException")
    void constructor_noSuchAlgorithmException_passesException() throws NoSuchAlgorithmException {
        // Arrange
        Document mockDocument = Mockito.mock(Document.class);
        File publicCertificate = new File("src/test/resources/x509cert.pem");
        File privateKey = new File("src/test/resources/private.pem");
        List<KeyCert> keyCertList = List.of(KeyCert.fromFiles(privateKey, publicCertificate));
        DigestAlgorithm digestAlgorithm = DigestAlgorithm.SHA256;
        ValidityInfo mockValidityInfo = Mockito.mock(ValidityInfo.class);

        // Set up mock behaviour to throw NoSuchAlgorithmException
        when(mockDocument.getDocType()).thenReturn("org.iso.18013.5.1.mDL");
        when(mockDocument.generateDigests(digestAlgorithm)).thenThrow(new NoSuchAlgorithmException("Test exception"));
        byte[] mockNamespaces = "mock namespaces".getBytes(StandardCharsets.UTF_8);
        when(mockDocument.encodeNamespaces()).thenReturn(mockNamespaces);

        // Act & Assert - The constructor should not throw an exception
        ValidationException exception = assertThrows(ValidationException.class, () ->
                new MobileSecurityObject(mockDocument, keyCertList, digestAlgorithm,
                        mockValidityInfo, null, null));
        assertEquals("Failed to generate MSO: Test exception", exception.getMessage());
    }
}
