package uk.gov.dvla.mwc.cbor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ByteConversionTest {

    @Test
    @DisplayName("toHex converts byte array to hex string correctly")
    void toHex_byteArray_correctHexString() {
        // Arrange
        byte[] input = {0x00, 0x01, 0x0A, 0x0F, (byte) 0xFF};
        String expected = "00010a0fff";

        // Act
        String result = ByteConversion.toHex(input);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toHex handles empty byte array")
    void toHex_emptyByteArray_returnsEmptyString() {
        // Arrange
        byte[] input = new byte[0];
        String expected = "";

        // Act
        String result = ByteConversion.toHex(input);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toHex handles null input")
    void toHex_nullInput_returnsEmptyString() {
        // Assert
        assertEquals("", ByteConversion.toHex(null));
    }

    @Test
    @DisplayName("toHex handles negative byte values correctly")
    void toHex_negativeByteValues_correctHexString() {
        // Arrange
        byte[] input = {(byte) 0x80, (byte) 0xA0, (byte) 0xFF};
        String expected = "80a0ff";

        // Act
        String result = ByteConversion.toHex(input);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toHex handles all possible byte values")
    void toHex_allByteValues_correctHexString() {
        // Arrange
        byte[] input = new byte[256];
        StringBuilder expected = new StringBuilder();

        for (int i = 0; i < 256; i++) {
            input[i] = (byte) i;
            expected.append(String.format("%02x", i));
        }

        // Act
        String result = ByteConversion.toHex(input);

        // Assert
        assertEquals(expected.toString(), result);
    }

    @Test
    @DisplayName("toBase64 converts byte array to Base64 string correctly")
    void toBase64_byteArray_correctBase64String() {
        // Arrange
        byte[] input = {0x00, 0x01, 0x0A, 0x0F, (byte) 0xFF};
        String expected = "AAEKD_8=";

        // Act
        String result = ByteConversion.toBase64(input);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toBase64 handles empty byte array")
    void toBase64_emptyByteArray_returnsEmptyString() {
        // Arrange
        byte[] input = new byte[0];
        String expected = "";

        // Act
        String result = ByteConversion.toBase64(input);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toBase64 handles null input")
    void toBase64_nullInput_returnsEmptyString() {
        // Assert
        assertEquals("", ByteConversion.toBase64(null));
    }

    @Test
    @DisplayName("toBase64 handles various byte values correctly")
    void toBase64_variousByteValues_correctBase64String() {
        // Arrange
        byte[] input = {(byte) 0x48, (byte) 0x65, (byte) 0x6C, (byte) 0x6C, (byte) 0x6F};  // "Hello" in ASCII
        String expected = "SGVsbG8=";

        // Act
        String result = ByteConversion.toBase64(input);

        // Assert
        assertEquals(expected, result);
    }
}
