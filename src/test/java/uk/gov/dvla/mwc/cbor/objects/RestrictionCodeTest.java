package uk.gov.dvla.mwc.cbor.objects;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import uk.gov.dvla.mwc.enums.CodeSign;

class RestrictionCodeTest {

    @Test
    void constructor_withValidParameters_shouldNotThrowException() {
        // Act & Assert
        assertDoesNotThrow(() -> new RestrictionCode("code"));
        assertDoesNotThrow(() -> new RestrictionCode("code", "large", CodeSign.LESS_THAN));
        assertDoesNotThrow(() -> new RestrictionCode("code", "large", "<"));
    }

    @Test
    void constructor_shouldCorrectlySetFields() throws NoSuchFieldException, IllegalAccessException {
        // Arrange & Act
        RestrictionCode code = new RestrictionCode("code", "large", CodeSign.LESS_THAN);

        // Assert - Using reflection to verify private fields
        Field codeField = RestrictionCode.class.getDeclaredField("code");
        codeField.setAccessible(true);
        String codeString = new String((byte[]) codeField.get(code), StandardCharsets.UTF_8);
        assertTrue(codeString.contains("code"));

        Field valueField = RestrictionCode.class.getDeclaredField("value");
        valueField.setAccessible(true);
        String valueString = new String((byte[]) valueField.get(code), StandardCharsets.UTF_8);
        assertTrue(valueString.contains("large"));

        Field signField = RestrictionCode.class.getDeclaredField("sign");
        signField.setAccessible(true);
        String signString = new String((byte[]) signField.get(code), StandardCharsets.UTF_8);
        assertTrue(signString.contains("<"));
    }

    @Test
    void encode_shouldEncodeAsMap_onlyCode() {
        // Arrange
        RestrictionCode code = new RestrictionCode("code");

        // Act
        byte[] encoded = code.encode();
        String encodedString = new String(encoded, StandardCharsets.UTF_8);

        // Assert
        assertNotNull(encoded);
        assertTrue(encoded.length > 0);

        // The map should have 1 key-value pairs
        assertEquals(5, (encoded[0] & 0xE0) >> 5); // Major type 5 (map)
        assertEquals(1, encoded[0] & 0x1F); // 1 key-value pairs
        assertTrue(encodedString.contains("code"));
    }

    @Test
    void encode_shouldEncodeAsMap() {
        // Arrange
        RestrictionCode code = new RestrictionCode("code", "large", CodeSign.LESS_THAN);

        // Act
        byte[] encoded = code.encode();
        String encodedString = new String(encoded, StandardCharsets.UTF_8);

        // Assert
        assertNotNull(encoded);
        assertTrue(encoded.length > 0);

        // The map should have 1 key-value pairs
        assertEquals(5, (encoded[0] & 0xE0) >> 5); // Major type 5 (map)
        assertEquals(3, encoded[0] & 0x1F); // 1 key-value pairs
        assertTrue(encodedString.contains("value"));
        assertTrue(encodedString.contains("sign"));
        assertTrue(encodedString.contains("code"));
    }
}
