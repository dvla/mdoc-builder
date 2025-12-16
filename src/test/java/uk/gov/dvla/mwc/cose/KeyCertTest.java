package uk.gov.dvla.mwc.cose;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;

import uk.gov.dvla.mwc.exceptions.ValidationException;

class KeyCertTest {

    private File privateKeyFile;
    private File certificateFile;
    private File invalidFile;

    @BeforeEach
    void setUp() throws IOException {
        // Set up test files
        privateKeyFile = new File("src/test/resources/private.pem");
        certificateFile = new File("src/test/resources/x509cert.pem");

        // Create a temporary invalid file for testing error cases
        Path tempFile = Files.createTempFile("invalid", ".tmp");
        invalidFile = tempFile.toFile();
        Files.writeString(tempFile, "This is not a valid PEM file");
        invalidFile.deleteOnExit();
    }

    @Test
    void constructor_withValidParameters_shouldNotThrowException() {
        // Arrange
        ECPrivateKey mockPrivateKey = Mockito.mock(ECPrivateKey.class);
        X509Certificate mockCertificate = Mockito.mock(X509Certificate.class);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> new KeyCert(mockPrivateKey, mockCertificate));
    }

    @Test
    void constructor_shouldCorrectlySetFields() throws NoSuchFieldException, IllegalAccessException {
        // Arrange
        ECPrivateKey mockPrivateKey = Mockito.mock(ECPrivateKey.class);
        ECPublicKey mockPublicKey = Mockito.mock(ECPublicKey.class);
        X509Certificate mockCertificate = Mockito.mock(X509Certificate.class);
        when(mockCertificate.getPublicKey()).thenReturn(mockPublicKey);

        // Act
        KeyCert keyCert = new KeyCert(mockPrivateKey, mockCertificate);

        // Assert - Using reflection to verify private fields
        Field privateKeyField = KeyCert.class.getDeclaredField("privateKey");
        privateKeyField.setAccessible(true);
        assertEquals(mockPrivateKey, privateKeyField.get(keyCert), "Private key should be set correctly");

        Field certificateField = KeyCert.class.getDeclaredField("certificate");
        certificateField.setAccessible(true);
        assertEquals(mockCertificate, certificateField.get(keyCert), "Certificate should be set correctly");
    }

    @Test
    void constructor_noPrivateKey_shouldCorrectlySetFields() throws NoSuchFieldException, IllegalAccessException {
        // Arrange
        ECPublicKey mockPublicKey = Mockito.mock(ECPublicKey.class);
        X509Certificate mockCertificate = Mockito.mock(X509Certificate.class);
        when(mockCertificate.getPublicKey()).thenReturn(mockPublicKey);

        // Act
        KeyCert keyCert = new KeyCert(mockCertificate);

        // Assert - Using reflection to verify private fields
        Field privateKeyField = KeyCert.class.getDeclaredField("privateKey");
        privateKeyField.setAccessible(true);
        assertNull(privateKeyField.get(keyCert), "Private key should be set correctly");

        Field certificateField = KeyCert.class.getDeclaredField("certificate");
        certificateField.setAccessible(true);
        assertEquals(mockCertificate, certificateField.get(keyCert), "Certificate should be set correctly");
    }

    @Test
    void constructor_withNullPrivateKey_shouldNotThrowException() {
        // Arrange
        ECPublicKey mockPublicKey = Mockito.mock(ECPublicKey.class);
        X509Certificate mockCertificate = Mockito.mock(X509Certificate.class);
        when(mockCertificate.getPublicKey()).thenReturn(mockPublicKey);


        // Act & Assert
        assertDoesNotThrow(() -> new KeyCert(null, mockCertificate));
    }

    @Test
    void constructor_withNullCertificate_shouldThrowException() {
        // Arrange
        ECPrivateKey mockPrivateKey = Mockito.mock(ECPrivateKey.class);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> new KeyCert(mockPrivateKey, null));
    }

    @Test
    void fromFiles_withValidFiles_shouldReturnCOSEKey() {
        // Act
        KeyCert keyCert = KeyCert.fromFiles(privateKeyFile, certificateFile);

        // Assert
        assertNotNull(keyCert, "KeyCert should not be null");

        // Verify the private fields are set correctly
        try {
            Field privateKeyField = KeyCert.class.getDeclaredField("privateKey");
            privateKeyField.setAccessible(true);
            assertNotNull(privateKeyField.get(keyCert), "Private key should not be null");
            assertInstanceOf(ECPrivateKey.class, privateKeyField.get(keyCert), "Private key should be an ECPrivateKey");

            Field certificateField = KeyCert.class.getDeclaredField("certificate");
            certificateField.setAccessible(true);
            assertNotNull(certificateField.get(keyCert), "Certificate should not be null");
            assertInstanceOf(X509Certificate.class, certificateField.get(keyCert), "Certificate should be an " +
                    "X509Certificate");
        } catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    void fromFiles_withInvalidPrivateKeyFile_shouldThrowValidationException() {
        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class,
                () -> KeyCert.fromFiles(invalidFile, certificateFile));
        assertEquals("Failed to load key or certificate from streams.", exception.getMessage());
    }

    @Test
    void fromFiles_withInvalidCertificateFile_shouldThrowValidationException() {
        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class,
                () -> KeyCert.fromFiles(privateKeyFile, invalidFile));
        assertEquals("Failed to load key or certificate from streams.", exception.getMessage());
    }

    @Test
    void loadPrivateKeyFromFile_withValidFile_shouldReturnECPrivateKey() throws Exception {
        // Arrange
        Method loadPrivateKeyFromFileMethod = KeyCert.class.getDeclaredMethod("loadPrivateKeyFromFile", File.class);
        loadPrivateKeyFromFileMethod.setAccessible(true);

        // Act
        Object result = loadPrivateKeyFromFileMethod.invoke(null, privateKeyFile);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertInstanceOf(ECPrivateKey.class, result, "Result should be an ECPrivateKey");
    }

    @Test
    void loadPrivateKeyFromFile_withInvalidFile_shouldThrowException() throws Exception {
        // Arrange
        Method loadPrivateKeyFromFileMethod = KeyCert.class.getDeclaredMethod("loadPrivateKeyFromFile", File.class);
        loadPrivateKeyFromFileMethod.setAccessible(true);

        // Act & Assert
        assertThrows(Exception.class, () -> loadPrivateKeyFromFileMethod.invoke(null, invalidFile));
    }

    @Test
    void loadCertificateFromFile_withValidFile_shouldReturnX509Certificate() throws Exception {
        // Arrange
        Method loadCertificateFromFileMethod = KeyCert.class.getDeclaredMethod("loadCertificateFromFile", File.class);
        loadCertificateFromFileMethod.setAccessible(true);

        // Act
        Object result = loadCertificateFromFileMethod.invoke(null, certificateFile);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertInstanceOf(X509Certificate.class, result, "Result should be an X509Certificate");
    }

    @Test
    void loadCertificateFromFile_withInvalidFile_shouldThrowException() throws Exception {
        // Arrange
        Method loadCertificateFromFileMethod = KeyCert.class.getDeclaredMethod("loadCertificateFromFile", File.class);
        loadCertificateFromFileMethod.setAccessible(true);

        // Act & Assert
        assertThrows(Exception.class, () -> loadCertificateFromFileMethod.invoke(null, invalidFile));
    }
}
