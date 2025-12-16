package uk.gov.dvla.mwc.cbor;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import uk.gov.dvla.mwc.enums.CBORType;

class CBOREntityTest {

    static Stream<Arguments> encodingTestCases() {
        return Stream.of(
                Arguments.of("fromBoolean encodes true correctly", true, (byte) 0xF5),
                Arguments.of("fromBoolean encodes false correctly", false, (byte) 0xF4),
                Arguments.of("fromNull encodes null correctly", null, (byte) 0xF6)
        );
    }

    @Test
    @DisplayName("encodeMajorWithNumber handles Long values correctly")
    void encodeMajorWithNumber_longValue_correctOutput() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        long value = Integer.MAX_VALUE + 1L;

        // Act
        byte[] result = entity.testEncodeMajorWithNumber(CBORType.UNSIGNED, value);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        // Major type 0 (unsigned integer) with 4 bytes of additional data (26)
        assertEquals(26, result[0] & 0x1F);
        // Check that the value is correctly encoded in the next 4 bytes
        assertEquals((byte) ((value >> 24) & 0xFF), result[1]);
        assertEquals((byte) (0), result[2]);
        assertEquals((byte) (0), result[3]);
        assertEquals((byte) (0), result[4]);
    }

    @Test
    @DisplayName("encodeMajorWithNumber handles BigInteger values correctly")
    void encodeMajorWithNumber_bigIntegerValue_correctOutput() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        BigInteger value = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE);

        // Act
        byte[] result = entity.testEncodeMajorWithNumber(CBORType.UNSIGNED, value);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        // Major type 0 (unsigned integer) with 8 bytes of additional data (27)
        assertEquals(27, result[0] & 0x1F);
        // Check that the value is correctly encoded in the next 8 bytes
        long longValue = value.longValue();
        assertEquals((byte) ((longValue >> 56) & 0xFF), result[1]);
        assertEquals((byte) ((longValue >> 48) & 0xFF), result[2]);
        assertEquals((byte) ((longValue >> 40) & 0xFF), result[3]);
        assertEquals((byte) ((longValue >> 32) & 0xFF), result[4]);
        assertEquals((byte) ((longValue >> 24) & 0xFF), result[5]);
        assertEquals((byte) ((longValue >> 16) & 0xFF), result[6]);
        assertEquals((byte) ((longValue >> 8) & 0xFF), result[7]);
        assertEquals((byte) (longValue & 0xFF), result[8]);
    }

    @Test
    @DisplayName("encodeMajorWithNumber handles small Integer values correctly")
    void encodeMajorWithNumber_smallIntegerValue_correctOutput() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        Integer value = 23; // Small enough to fit in the additional info bits

        // Act
        byte[] result = entity.testEncodeMajorWithNumber(CBORType.UNSIGNED, value);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.length);
        // Major type 0 (unsigned integer) with value directly in the additional info bits
        assertEquals(value.intValue(), result[0] & 0x1F);
    }

    @Test
    @DisplayName("encodeMajorWithNumber handles medium Integer values correctly")
    void encodeMajorWithNumber_mediumIntegerValue_correctOutput() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        int value = 100; // Requires 1 additional byte

        // Act
        byte[] result = entity.testEncodeMajorWithNumber(CBORType.UNSIGNED, value);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.length);
        // Major type 0 (unsigned integer) with 1 byte of additional data (24)
        assertEquals(24, result[0] & 0x1F);
        // Check that the value is correctly encoded in the next byte
        assertEquals((byte) (value & 0xFF), result[1]);
    }

    @Test
    @DisplayName("encodeMajorWithNumber handles large Integer values correctly")
    void encodeMajorWithNumber_largeIntegerValue_correctOutput() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        int value = 1000; // Requires 2 additional bytes

        // Act
        byte[] result = entity.testEncodeMajorWithNumber(CBORType.UNSIGNED, value);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.length);
        // Major type 0 (unsigned integer) with 2 bytes of additional data (25)
        assertEquals(25, result[0] & 0x1F);
        // Check that the value is correctly encoded in the next 2 bytes
        assertEquals((byte) ((value >> 8) & 0xFF), result[1]);
        assertEquals((byte) (value & 0xFF), result[2]);
    }

    @Test
    @DisplayName("encodeMajorWithNumber handles very large Integer values correctly")
    void encodeMajorWithNumber_veryLargeIntegerValue_correctOutput() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        int value = 100000; // Requires 4 additional bytes

        // Act
        byte[] result = entity.testEncodeMajorWithNumber(CBORType.UNSIGNED, value);

        // Assert
        assertNotNull(result);
        assertEquals(5, result.length);
        // Major type 0 (unsigned integer) with 4 bytes of additional data (26)
        assertEquals(26, result[0] & 0x1F);
        // Check that the value is correctly encoded in the next 4 bytes
        assertEquals((byte) (0), result[1]);
        assertEquals((byte) ((value >> 16) & 0xFF), result[2]);
        assertEquals((byte) ((value >> 8) & 0xFF), result[3]);
        assertEquals((byte) (value & 0xFF), result[4]);
    }

    @Test
    @DisplayName("fromUnsignedNumber throws exception for negative numbers")
    void fromUnsignedNumber_negativeNumber_throwsException() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> entity.testFromUnsignedNumber(-1));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("encodingTestCases")
    void testEncoding(String testName, Boolean value, byte expectedFirstByte) {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();

        // Act
        byte[] result;
        if (value == null) {
            result = entity.testFromNull();
        } else {
            result = entity.testFromBoolean(value);
        }

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        assertEquals(expectedFirstByte, result[0]);
    }

    @Test
    @DisplayName("fromDate encodes date correctly")
    void fromDate_validDate_correctEncoding() throws ParseException {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = dateFormat.parse("2023-01-15");
        String expectedDateString = "2023-01-15";

        // Act
        byte[] result = entity.testFromDate(date);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);

        // Check that the first byte has major type 6 (tag)
        assertEquals(6, (result[0] & 0xE0) >> 5);

        // Check that the tag value is 1004 (0x03EC)
        // Tag 1004 should be encoded with additional info 25 (2 bytes follow)
        assertEquals(25, result[0] & 0x1F);
        assertEquals(0x03, result[1] & 0xFF);
        assertEquals(0xEC, result[2] & 0xFF);

        // Check that the string is encoded with major type 3 (text string)
        assertEquals(3, (result[3] & 0xE0) >> 5);

        // Check that the string length is 10
        assertEquals(10, result[3] & 0x1F);

        // Check that the string content matches the expected date string
        byte[] dateBytes = expectedDateString.getBytes(StandardCharsets.UTF_8);
        for (int i = 0; i < dateBytes.length; i++) {
            assertEquals(dateBytes[i], result[i + 4]);
        }
    }

    @Test
    @DisplayName("fromLocalDateTime encodes LocalDateTime correctly")
    void fromLocalDateTime_validDateTime_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        LocalDateTime dateTime = LocalDateTime.of(2023, 1, 15, 12, 30, 45);
        String expectedDateTimeString = "2023-01-15T12:30:45Z";

        // Act
        byte[] result = entity.testFromLocalDateTime(dateTime);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);

        // Check that the first byte has major type 6 (tag)
        assertEquals(6, (result[0] & 0xE0) >> 5);

        // Check that the tag value is 0
        // Tag 0 should be encoded directly in the additional info
        assertEquals(0, result[0] & 0x1F);

        // Check that the string is encoded with major type 3 (text string)
        assertEquals(3, (result[1] & 0xE0) >> 5);

        // Check that the string length is 20
        assertEquals(20, result[1] & 0x1F);

        // Check that the string content matches the expected date-time string
        byte[] dateTimeBytes = expectedDateTimeString.getBytes(StandardCharsets.UTF_8);
        for (int i = 0; i < dateTimeBytes.length; i++) {
            assertEquals(dateTimeBytes[i], result[i + 2]);
        }
    }

    @Test
    @DisplayName("fromString encodes string correctly")
    void fromString_validString_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        String text = "Test String";
        byte[] textBytes = text.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] result = entity.testFromString(text);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);

        // The first byte should have major type 3 (text string)
        assertEquals(3, (result[0] & 0xE0) >> 5);

        // Check that the string length is encoded correctly
        assertEquals(textBytes.length, result[0] & 0x1F);

        // Check that the string content matches the expected string
        for (int i = 0; i < textBytes.length; i++) {
            assertEquals(textBytes[i], result[i + 1]);
        }
    }

    @Test
    @DisplayName("fromString encodes empty string correctly")
    void fromString_emptyString_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        String text = "";

        // Act
        byte[] result = entity.testFromString(text);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.length);

        // The first byte should have major type 3 (text string) and length 0
        assertEquals(3, (result[0] & 0xE0) >> 5);
        assertEquals(0, result[0] & 0x1F);
    }

    @Test
    @DisplayName("fromString encodes long string correctly")
    void fromString_longString_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        String text = "Test".repeat(30);
        byte[] textBytes = text.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] result = entity.testFromString(text);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);

        // The first byte should have major type 3 (text string)
        assertEquals(3, (result[0] & 0xE0) >> 5);

        // For strings longer than 23 bytes, the length is encoded in the following bytes
        // Check that the length indicator is 24 (1 byte follows with length)
        assertEquals(24, result[0] & 0x1F);

        // Check that the string length is encoded correctly in the next byte
        assertEquals(textBytes.length, result[1] & 0xFF);

        // Check that the string content matches the expected string
        for (int i = 0; i < textBytes.length; i++) {
            assertEquals(textBytes[i], result[i + 2]);
        }
    }

    @Test
    @DisplayName("fromByteString encodes byte array correctly")
    void fromByteString_validByteArray_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        byte[] bytes = {0x01, 0x02, 0x03};

        // Act
        byte[] result = entity.testFromByteString(bytes);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);

        // The first byte should have major type 2 (byte string)
        assertEquals(2, (result[0] & 0xE0) >> 5);

        // Check that the byte string length is encoded correctly
        assertEquals(bytes.length, result[0] & 0x1F);

        // Check that the byte string content matches the expected bytes
        for (int i = 0; i < bytes.length; i++) {
            assertEquals(bytes[i], result[i + 1]);
        }
    }

    @Test
    @DisplayName("fromByteString encodes empty byte array correctly")
    void fromByteString_emptyByteArray_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        byte[] bytes = new byte[0];

        // Act
        byte[] result = entity.testFromByteString(bytes);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.length);

        // The first byte should have major type 2 (byte string) and length 0
        assertEquals(2, (result[0] & 0xE0) >> 5);
        assertEquals(0, result[0] & 0x1F);
    }

    @Test
    @DisplayName("fromByteString encodes long byte array correctly")
    void fromByteString_longByteArray_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        byte[] bytes = new byte[30];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) (i % 256);
        }

        // Act
        byte[] result = entity.testFromByteString(bytes);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);

        // The first byte should have major type 2 (byte string)
        assertEquals(2, (result[0] & 0xE0) >> 5);

        // For byte strings longer than 23 bytes, the length is encoded in the following bytes
        // Check that the length indicator is 24 (1 byte follows with length)
        assertEquals(24, result[0] & 0x1F);

        // Check that the byte string length is encoded correctly in the next byte
        assertEquals(bytes.length, result[1] & 0xFF);

        // Check that the byte string content matches the expected bytes
        for (int i = 0; i < bytes.length; i++) {
            assertEquals(bytes[i], result[i + 2]);
        }
    }

    @Test
    @DisplayName("concatHeaderValue concatenates arrays correctly")
    void concatHeaderValue_validArrays_correctConcatenation() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        byte[] header = {0x01, 0x02};
        byte[] body = {0x03, 0x04, 0x05};

        // Act
        byte[] result = entity.testConcatHeaderValue(header, body);

        // Assert
        assertNotNull(result);
        assertEquals(header.length + body.length, result.length);
        assertArrayEquals(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05}, result);
    }

    @Test
    @DisplayName("fromUnsignedNumber encodes small number correctly")
    void fromUnsignedNumber_smallNumber_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        Integer number = 10; // Small enough to fit in the additional info bits

        // Act
        byte[] result = entity.testFromUnsignedNumber(number);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.length);

        // The first byte should have major type 0 (unsigned integer)
        assertEquals(0, (result[0] & 0xE0) >> 5);

        // Check that the number is encoded correctly in the additional info bits
        assertEquals(number.intValue(), result[0] & 0x1F);
    }

    @Test
    @DisplayName("fromUnsignedNumber encodes medium number correctly")
    void fromUnsignedNumber_mediumNumber_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        Integer number = 100; // Requires 1 additional byte

        // Act
        byte[] result = entity.testFromUnsignedNumber(number);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.length);

        // The first byte should have major type 0 (unsigned integer)
        assertEquals(0, (result[0] & 0xE0) >> 5);

        // Check that the length indicator is 24 (1 byte follows)
        assertEquals(24, result[0] & 0x1F);

        // Check that the number is encoded correctly in the next byte
        assertEquals(number.intValue(), result[1] & 0xFF);
    }

    @Test
    @DisplayName("fromUnsignedNumber encodes large number correctly")
    void fromUnsignedNumber_largeNumber_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        int number = 1000; // Requires 2 additional bytes

        // Act
        byte[] result = entity.testFromUnsignedNumber(number);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.length);

        // The first byte should have major type 0 (unsigned integer)
        assertEquals(0, (result[0] & 0xE0) >> 5);

        // Check that the length indicator is 25 (2 bytes follow)
        assertEquals(25, result[0] & 0x1F);

        // Check that the number is encoded correctly in the next 2 bytes
        assertEquals((byte) ((number >> 8) & 0xFF), result[1]);
        assertEquals((byte) (number & 0xFF), result[2]);
    }

    @Test
    @DisplayName("fromUnsignedNumber encodes very large number correctly")
    void fromUnsignedNumber_veryLargeNumber_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        int number = 100000; // Requires 4 additional bytes

        // Act
        byte[] result = entity.testFromUnsignedNumber(number);

        // Assert
        assertNotNull(result);
        assertEquals(5, result.length);

        // The first byte should have major type 0 (unsigned integer)
        assertEquals(0, (result[0] & 0xE0) >> 5);

        // Check that the length indicator is 26 (4 bytes follow)
        assertEquals(26, result[0] & 0x1F);

        // Check that the number is encoded correctly in the next 4 bytes
        assertEquals((byte) (0), result[1]);
        assertEquals((byte) ((number >> 16) & 0xFF), result[2]);
        assertEquals((byte) ((number >> 8) & 0xFF), result[3]);
        assertEquals((byte) (number & 0xFF), result[4]);
    }

    @Test
    @DisplayName("fromUnsignedNumber encodes zero correctly")
    void fromUnsignedNumber_zero_correctEncoding() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        Integer number = 0;

        // Act
        byte[] result = entity.testFromUnsignedNumber(number);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.length);

        // The first byte should have major type 0 (unsigned integer)
        assertEquals(0, (result[0] & 0xE0) >> 5);

        // Check that the number is encoded correctly in the additional info bits
        assertEquals(0, result[0] & 0x1F);
    }

    @Test
    @DisplayName("encodeMajorWithNumber throws exception for unexpected number type")
    void encodeMajorWithNumber_unexpectedNumberType_throwsException() {
        // Arrange
        TestCBOREntity entity = new TestCBOREntity();
        // Use Float which is a Number but not one of the expected types (Integer, Long, BigInteger)
        Number customNumber = 42.0f;

        // Act & Assert
        assertThrows(AssertionError.class, () -> entity.testEncodeMajorWithNumber(CBORType.UNSIGNED, customNumber));
    }

    // Create a test subclass to access protected methods
    private static final class TestCBOREntity extends CBOREntity {
        public byte[] testEncodeMajorWithNumber(CBORType major, Number number) {
            return encodeMajorWithNumber(major, number);
        }

        public byte[] testFromBoolean(boolean bool) {
            return fromBoolean(bool);
        }

        public byte[] testFromNull() {
            return fromNull();
        }

        public byte[] testFromDate(Date date) {
            return fromDate(date);
        }

        public byte[] testFromLocalDateTime(LocalDateTime dt) {
            return fromLocalDateTime(dt);
        }

        public byte[] testFromUnsignedNumber(Integer number) {
            return fromUnsignedNumber(number);
        }

        public byte[] testFromString(String string) {
            return fromString(string);
        }

        public byte[] testFromByteString(byte[] bS) {
            return fromByteString(bS);
        }

        public byte[] testConcatHeaderValue(byte[] header, byte[] body) {
            return concatHeaderValue(header, body);
        }
    }
}
