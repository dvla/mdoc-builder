package uk.gov.dvla.mwc.cose;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.interfaces.ECPublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.ECPoint;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import uk.gov.dvla.mwc.enums.EllipticCurves;

class PubKeyTest {
    @Test
    void constructor_withValidParameters_shouldNotThrowException() {
        // Arrange
        PublicKey mockPublicKey = mock(PublicKey.class);
        when(mockPublicKey.getAlgorithm()).thenReturn("RSA");
        BouncyCastleLoader loader = mock(BouncyCastleLoader.class);

        try (MockedStatic<BouncyCastleLoader> dummyStatic = Mockito.mockStatic(BouncyCastleLoader.class)) {
            dummyStatic.when(BouncyCastleLoader::getInstance).thenReturn(loader);

            // Act & Assert
            assertDoesNotThrow(() -> new PubKey(mockPublicKey));
            verify(loader, times(1)).ensureBouncyCastleLoaded();
        }
    }

    @Test
    void constructor_shouldCorrectlySetFields() throws NoSuchFieldException, IllegalAccessException {
        // Arrange
        PublicKey mockPublicKey = mock(PublicKey.class);
        when(mockPublicKey.getAlgorithm()).thenReturn("RSA");

        // Act
        PubKey pubKey = new PubKey(mockPublicKey);

        // Assert - Using reflection to verify private fields
        Field publicKeyField = PubKey.class.getDeclaredField("publicKey");
        publicKeyField.setAccessible(true);
        assertEquals(mockPublicKey, publicKeyField.get(pubKey), "Public key should be set correctly");
    }

    @Test
    void copy_shouldCorrectlySetFieldsInNewObject() throws NoSuchFieldException, IllegalAccessException {
        // Arrange
        PublicKey mockPublicKey = mock(PublicKey.class);
        when(mockPublicKey.getAlgorithm()).thenReturn("RSA");
        PubKey pubKey = new PubKey(mockPublicKey);

        // Act
        PubKey pubKeyCopy = pubKey.copy();

        // Assert - Using reflection to verify private fields
        Field publicKeyField = PubKey.class.getDeclaredField("publicKey");
        publicKeyField.setAccessible(true);
        assertEquals(mockPublicKey, publicKeyField.get(pubKeyCopy), "Public key should be set correctly");

        assertNotSame(pubKey, pubKeyCopy);
    }

    @Test
    void encode_ecKey_shouldEncodeAsMap() {
        // Arrange
        ECPublicKey mockPublicKey = mock(ECPublicKey.class);
        BigInteger x = new BigInteger("65961249214131043551539032663213483307658829935233634498603870284778603604563");
        BigInteger y = new BigInteger("36394889634150340254309081138739388467273335914042020804366505331633256212148");

        ECPoint point = new ECPoint(x, y);

        when(mockPublicKey.getW()).thenReturn(point);
        PubKey pubKey = spy(new PubKey(mockPublicKey));
        doReturn(EllipticCurves.P256).when(pubKey).getCurveType();

        // Act
        byte[] encoded = pubKey.encode();
        String encodedString = new String(encoded, StandardCharsets.UTF_8);

        // Assert
        assertNotNull(encoded);
        assertTrue(encoded.length > 0);

        // The map should have 1 key-value pairs
        assertEquals(5, (encoded[0] & 0xE0) >> 5); // Major type 5 (map)
        assertEquals(1, encoded[0] & 0x1F); // 1 key-value pairs
        assertTrue(encodedString.contains("deviceKey"));
    }

    @Test
    void encode_rsaKey_shouldEncodeAsMap() {
        // Arrange
        RSAPublicKey mockPublicKey = mock(RSAPublicKey.class);
        when(mockPublicKey.getModulus()).thenReturn(BigInteger.valueOf(1));
        when(mockPublicKey.getPublicExponent()).thenReturn(BigInteger.valueOf(1));
        PubKey pubKey = new PubKey(mockPublicKey);

        // Act
        byte[] encoded = pubKey.encode();
        String encodedString = new String(encoded, StandardCharsets.UTF_8);

        // Assert
        assertNotNull(encoded);
        assertTrue(encoded.length > 0);

        // The map should have 1 key-value pairs
        assertEquals(5, (encoded[0] & 0xE0) >> 5); // Major type 5 (map)
        assertEquals(1, encoded[0] & 0x1F); // 1 key-value pairs
        assertTrue(encodedString.contains("deviceKey"));
    }
}
