package uk.gov.dvla.mwc.cbor;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import uk.gov.dvla.mwc.cbor.objects.DrivingPrivilege;

class DataValueTest {

    @Test
    @DisplayName("toCBOR valid false output")
    void toCBOR_booleanFalse_correctOutput() {
        // Arrange
        DataValue a = new DataValue(false);
        byte[] expectedOut = handleSigningBit(new BigInteger("11110100", 2).toByteArray());

        // Act
        byte[] out = a.toCBOR();

        // Assert
        assertArrayEquals(out, expectedOut);
    }

    @Test
    @DisplayName("toCBOR valid true output")
    void toCBOR_booleanTrue_correctOutput() {
        // Arrange
        DataValue a = new DataValue(true);
        byte[] expectedOut = handleSigningBit(new BigInteger("11110101", 2).toByteArray());

        // Act
        byte[] out = a.toCBOR();

        // Assert
        assertArrayEquals(out, expectedOut);
    }

    @Test
    @DisplayName("toCBOR invalid input to null output")
    void toCBOR_undeterminedType_correctNullOutput() {
        // Arrange
        DataValue a = new DataValue(new Exception());
        byte[] expectedOut = handleSigningBit(new BigInteger("11110110", 2).toByteArray());

        // Act
        byte[] out = a.toCBOR();

        // Assert
        assertArrayEquals(out, expectedOut);
    }

    @Test
    @DisplayName("toCBOR valid full-date output")
    void toCBOR_fullDate() throws ParseException {
        // Arrange
        Date dt = new SimpleDateFormat("yyyy-MM-dd").parse("1997-01-01");
        DataValue a = new DataValue(dt);
        byte[] expectedOut = handleSigningBit(new BigInteger(
                "1101100100000011111011000110101000110001001110010011100100110111001011010011000000110001001011010011000000110001", 2).toByteArray());

        // Act
        byte[] out = a.toCBOR();

        // Assert
        assertArrayEquals(out, expectedOut);
    }

    @Test
    @DisplayName("toCBOR valid full-date output from LocalDate")
    void toCBOR_fullDate_fromLocalDate() {
        // Arrange
        LocalDate dt = LocalDate.parse("1997-01-01");
        DataValue a = new DataValue(dt);
        byte[] expectedOut = handleSigningBit(new BigInteger(
                "1101100100000011111011000110101000110001001110010011100100110111001011010011000000110001001011010011000000110001", 2).toByteArray());

        // Act
        byte[] out = a.toCBOR();

        // Assert
        assertArrayEquals(out, expectedOut);
    }

    @Test
    @DisplayName("toCBOR valid tdate output")
    void toCBOR_tDate() {
        // Arrange
        LocalDateTime dt = LocalDateTime.of(2025, 1, 1, 0, 0);
        DataValue a = new DataValue(dt);
        byte[] expectedOut = handleSigningBit(new BigInteger(
                "11000000011101000011001000110000001100100011010100101101001100000011000100101101001100000011000101010100001100000011000000111010001100000011000000111010001100000011000001011010", 2).toByteArray());

        // Act
        byte[] out = a.toCBOR();

        // Assert
        assertArrayEquals(out, expectedOut);
    }

    @Test
    @DisplayName("toCBOR valid string output")
    void toCBOR_string() {
        // Arrange
        DataValue a = new DataValue("test");
        byte[] expectedOut =
                handleSigningBit(new BigInteger("0110010001110100011001010111001101110100", 2).toByteArray());

        // Act
        byte[] out = a.toCBOR();

        // Assert
        assertArrayEquals(out, expectedOut);
    }

    @Test
    @DisplayName("toCBOR valid bytestring output")
    void toCBOR_random() {
        // Arrange
        String randomString = "a1b2c3d4e5f6g7h8"; // A random is 16 characters, so this simulates a real random value
        DataValue a = new DataValue(randomString.getBytes(StandardCharsets.UTF_8));
        byte[] expectedOut = handleSigningBit(new BigInteger(
                "0101000001100001001100010110001000110010011000110011001101100100001101000110010100110101011001100011011001100111001101110110100000111000", 2).toByteArray());

        // Act
        byte[] out = a.toCBOR();

        // Assert
        assertArrayEquals(out, expectedOut);
    }

    @Test
    void toCBOR_drivingPrivilege() {
        // Arrange
        LocalDate issueDate = LocalDate.parse("2025-01-01");
        LocalDate expiryDate = LocalDate.parse("2026-12-31");
        DrivingPrivilege item = new DrivingPrivilege("A", issueDate, expiryDate);
        DrivingPrivilege[] privileges = List.of(item).toArray(DrivingPrivilege[]::new);
        DataValue a = new DataValue(privileges);

        byte[] expectedOut = handleSigningBit(new BigInteger(
                "1000000110100011011101010111011001100101011010000110100101100011011011000110010101011111011000110110000101110100011001010110011101101111011100100111100101011111011000110110111101100100011001010110000101000001011010100110100101110011011100110111010101100101010111110110010001100001011101000110010111011001000000111110110001101010001100100011000000110010001101010010110100110000001100010010110100110000001100010110101101100101011110000111000001101001011100100111100101011111011001000110000101110100011001011101100100000011111011000110101000110010001100000011001000110110001011010011000100110010001011010011001100110001", 2).toByteArray());

        // Act
        byte[] out = a.toCBOR();

        // Assert
        assert (out.length > 0);
        assertArrayEquals(out, expectedOut);
    }

    @Test
    @DisplayName("fromDrivingPrivileges encodes valid privileges correctly")
    void fromDrivingPrivileges_validPrivileges_correctEncoding() {
        // Arrange
        LocalDate issueDate = LocalDate.parse("2025-01-01");
        LocalDate expiryDate = LocalDate.parse("2026-12-31");

        DrivingPrivilege privilege = new DrivingPrivilege("A", issueDate, expiryDate);
        DrivingPrivilege[] privileges = new DrivingPrivilege[]{privilege};
        DataValue entity = new DataValue(privileges);

        // Act
        byte[] result = entity.toCBOR();

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        // The first byte should have major type 4 (array)
        assertEquals(4, (result[0] & 0xE0) >> 5);
    }


    private byte[] handleSigningBit(byte[] array) {
        if (array[0] == 0) {
            byte[] tmp = new byte[array.length - 1];
            System.arraycopy(array, 1, tmp, 0, tmp.length);
            return tmp;
        }
        return array;
    }
}
