package uk.gov.dvla.mwc.cose;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.cert.X509Certificate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import uk.gov.dvla.mwc.cbor.DataItem;
import uk.gov.dvla.mwc.enums.DigestAlgorithm;

class COSESign1Test {

    private COSESign1 coseSign1;
    private KeyCert mockKeyCert;
    private PubKey mockPubKey;
    private X509Certificate mockCertificate;
    private DataItem mockPayload;

    @BeforeEach
    void setUp() {
        coseSign1 = new COSESign1();
        mockKeyCert = mock(KeyCert.class);
        mockPubKey = mock(PubKey.class);
        mockCertificate = mock(X509Certificate.class);
        mockPayload = mock(DataItem.class);

        when(mockKeyCert.getPublicKey()).thenReturn(mockPubKey);
        when(mockKeyCert.getCertificate()).thenReturn(mockCertificate);
    }

    @Test
    void encodeAsCOSESign1_shouldReturnEncodedBytes() throws Exception {
        // Since we can't directly test the protected methods, we'll test the public method
        // and verify it returns a non-null result

        // Arrange - Set up the necessary state for the test
        byte[] protectedHeaderBytes = new byte[]{0x01, 0x02};
        Field protectedHeaderField = COSESign1.class.getDeclaredField("protectedHeaderBytes");
        protectedHeaderField.setAccessible(true);
        protectedHeaderField.set(coseSign1, protectedHeaderBytes);

        // Act
        byte[] result = coseSign1.encodeAsCOSESign1();

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0, "Encoded result should not be empty");
    }

    @Test
    void generateProtectedHeader_withSHA256_andEC2Key_shouldGenerateCorrectHeader() throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(true);

        // Act
        Method method = COSESign1.class.getDeclaredMethod("generateProtectedHeader", KeyCert.class,
                DigestAlgorithm.class);
        method.setAccessible(true);
        byte[] result = (byte[]) method.invoke(coseSign1, mockKeyCert, DigestAlgorithm.SHA256);

        // Assert
        assertNotNull(result);
        assertEquals(1, result[0] & 0x1F); // 1 key-value pairs
        assertEquals(38, result[2]);
        verify(mockPubKey).isEC2();
    }

    @Test
    void generateProtectedHeader_withSHA256_andNonEC2Key_shouldGenerateCorrectHeader() throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(false);

        // Act
        Method method = COSESign1.class.getDeclaredMethod("generateProtectedHeader", KeyCert.class,
                DigestAlgorithm.class);
        method.setAccessible(true);
        byte[] result = (byte[]) method.invoke(coseSign1, mockKeyCert, DigestAlgorithm.SHA256);

        // Assert
        assertNotNull(result);

        // The map should have 1 key-value pairs
        assertEquals(5, (result[0] & 0xE0) >> 5); // Major type 5 (map)
        assertEquals(1, result[0] & 0x1F); // 1 key-value pairs
        assertEquals(-1 - (-37), result[3]);

        verify(mockPubKey).isEC2();
    }

    @Test
    void generateProtectedHeader_withSHA384_andEC2Key_shouldGenerateCorrectHeader() throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(true);

        // Act
        Method method = COSESign1.class.getDeclaredMethod("generateProtectedHeader", KeyCert.class,
                DigestAlgorithm.class);
        method.setAccessible(true);
        byte[] result = (byte[]) method.invoke(coseSign1, mockKeyCert, DigestAlgorithm.SHA384);

        // Assert
        assertNotNull(result);

        // The map should have 1 key-value pairs
        assertEquals(5, (result[0] & 0xE0) >> 5); // Major type 5 (map)
        assertEquals(1, result[0] & 0x1F); // 1 key-value pairs
        assertEquals(-1 - (-35), result[3]);

        verify(mockPubKey).isEC2();
    }

    @Test
    void generateProtectedHeader_withSHA384_andNonEC2Key_shouldGenerateCorrectHeader() throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(false);

        // Act
        Method method = COSESign1.class.getDeclaredMethod("generateProtectedHeader", KeyCert.class,
                DigestAlgorithm.class);
        method.setAccessible(true);
        byte[] result = (byte[]) method.invoke(coseSign1, mockKeyCert, DigestAlgorithm.SHA384);

        // Assert
        assertNotNull(result);
        assertEquals(1, result[0] & 0x1F); // 1 key-value pairs
        assertEquals(-1 - (-38), result[3]);
        verify(mockPubKey).isEC2();
    }

    @Test
    void generateProtectedHeader_withSHA512_andEC2Key_shouldGenerateCorrectHeader() throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(true);

        // Act
        Method method = COSESign1.class.getDeclaredMethod("generateProtectedHeader", KeyCert.class,
                DigestAlgorithm.class);
        method.setAccessible(true);
        byte[] result = (byte[]) method.invoke(coseSign1, mockKeyCert, DigestAlgorithm.SHA512);

        // Assert
        assertNotNull(result);
        assertEquals(1, result[0] & 0x1F); // 1 key-value pairs
        assertEquals(-1 - (-36), result[3]);
        verify(mockPubKey).isEC2();
    }

    @Test
    void generateProtectedHeader_withSHA512_andNonEC2Key_shouldGenerateCorrectHeader() throws Exception {
        // Arrange
        when(mockPubKey.isEC2()).thenReturn(false);

        // Act
        Method method = COSESign1.class.getDeclaredMethod("generateProtectedHeader", KeyCert.class,
                DigestAlgorithm.class);
        method.setAccessible(true);
        byte[] result = (byte[]) method.invoke(coseSign1, mockKeyCert, DigestAlgorithm.SHA512);

        // Assert
        assertNotNull(result);
        assertEquals(1, result[0] & 0x1F); // 1 key-value pairs
        assertEquals(-1 - (-39), result[3]);
        verify(mockPubKey).isEC2();
    }

    @Test
    void generateUnprotectedHeader_shouldIncludeCertificate() throws Exception {
        // Arrange
        byte[] certBytes = new byte[]{0x01, 0x02, 0x03}; // Example certificate bytes
        when(mockCertificate.getEncoded()).thenReturn(certBytes);

        // Act
        Method method = COSESign1.class.getDeclaredMethod("generateUnprotectedHeader", List.class);
        method.setAccessible(true);
        byte[] result = (byte[]) method.invoke(coseSign1, List.of(mockKeyCert));

        // Assert
        assertNotNull(result);
        verify(mockKeyCert).getCertificate();
        verify(mockCertificate).getEncoded();
    }

    @Test
    void generateSigStructure_shouldIncludeAllComponents() throws Exception {
        // Arrange
        byte[] protectedHeaderBytes = new byte[]{0x01, 0x02};
        byte[] payloadBytes = new byte[]{0x03, 0x04};

        // Set the protected header bytes
        Field protectedHeaderField = COSESign1.class.getDeclaredField("protectedHeaderBytes");
        protectedHeaderField.setAccessible(true);
        protectedHeaderField.set(coseSign1, protectedHeaderBytes);

        when(mockPayload.encodeAsDataItem()).thenReturn(payloadBytes);

        // Create a spy to verify the addMap calls
        COSESign1 spyCoseSign1 = spy(coseSign1);

        // Act
        Method method = COSESign1.class.getDeclaredMethod("generateSigStructure", DataItem.class);
        method.setAccessible(true);
        byte[] result = (byte[]) method.invoke(spyCoseSign1, mockPayload);

        // Assert
        assertNotNull(result);
        verify(mockPayload).encodeAsDataItem();

        // Verify that all addMap calls are made
        // We can't directly verify the addMap calls since they're on a new DataArray instance,
        // but we can verify that the payload's encodeAsDataItem method was called
    }

    @Test
    void generateSigStructure_shouldReturnEncodedArray() throws Exception {
        // Arrange
        byte[] protectedHeaderBytes = new byte[]{0x01, 0x02};
        byte[] payloadBytes = new byte[]{0x03, 0x04};

        // Set the protected header bytes
        Field protectedHeaderField = COSESign1.class.getDeclaredField("protectedHeaderBytes");
        protectedHeaderField.setAccessible(true);
        protectedHeaderField.set(coseSign1, protectedHeaderBytes);

        when(mockPayload.encodeAsDataItem()).thenReturn(payloadBytes);

        // Act
        Method method = COSESign1.class.getDeclaredMethod("generateSigStructure", DataItem.class);
        method.setAccessible(true);
        byte[] result = (byte[]) method.invoke(coseSign1, mockPayload);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
    }
}
