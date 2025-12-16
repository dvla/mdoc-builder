package uk.gov.dvla.mwc.cbor.objects;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DrivingPrivilegeTest {

    @Test
    void encode_testValid() {
        // Arrange
        LocalDate issueDate = LocalDate.parse("2025-01-01");
        LocalDate expiryDate = LocalDate.parse("2026-12-31");
        DrivingPrivilege item = new DrivingPrivilege("A", issueDate, expiryDate);

        byte[] expectedOut = handleSigningBit(new BigInteger(
                "10100011011101010111011001100101011010000110100101100011011011000110010101011111011000110110000101110100011001010110011101101111011100100111100101011111011000110110111101100100011001010110000101000001011010100110100101110011011100110111010101100101010111110110010001100001011101000110010111011001000000111110110001101010001100100011000000110010001101010010110100110000001100010010110100110000001100010110101101100101011110000111000001101001011100100111100101011111011001000110000101110100011001011101100100000011111011000110101000110010001100000011001000110110001011010011000100110010001011010011001100110001", 2).toByteArray());

        // Act
        byte[] out = item.encode();

        // Assert
        assert (out.length > 0);
        assertArrayEquals(out, expectedOut);
    }

    @Test
    void encode_withRestrictionCodes_testValid() {
        // Arrange
        LocalDate issueDate = LocalDate.parse("2025-01-01");
        LocalDate expiryDate = LocalDate.parse("2026-12-31");
        DrivingPrivilege item = new DrivingPrivilege("A", issueDate, expiryDate, new String[]{"100", "101"});

        byte[] expectedOut = handleSigningBit(new BigInteger(
                "10100100011101010111011001100101011010000110100101100011011011000110010101011111011000110110000101110100011001010110011101101111011100100111100101011111011000110110111101100100011001010110000101000001011010100110100101110011011100110111010101100101010111110110010001100001011101000110010111011001000000111110110001101010001100100011000000110010001101010010110100110000001100010010110100110000001100010110101101100101011110000111000001101001011100100111100101011111011001000110000101110100011001011101100100000011111011000110101000110010001100000011001000110110001011010011000100110010001011010011001100110001011001010110001101101111011001000110010101110011100000101010000101100100011000110110111101100100011001010110001100110001001100000011000010100001011001000110001101101111011001000110010101100011001100010011000000110001", 2).toByteArray());

        // Act
        byte[] out = item.encode();

        // Assert
        assert (out.length > 0);
        assertArrayEquals(out, expectedOut);
    }

    private byte[] handleSigningBit(byte[] array) {
        if (array[0] == 0) {
            byte[] tmp = new byte[array.length - 1];
            System.arraycopy(array, 1, tmp, 0, tmp.length);
            return tmp;
        }
        return array;
    }

    @Test
    @DisplayName("Constructor throws NullPointerException when vehicleCategoryCode is null")
    void constructor_nullVehicleCategoryCode_throwsNullPointerException() {
        // Arrange
        LocalDate issueDate = LocalDate.parse("2025-01-01");
        LocalDate expiryDate = LocalDate.parse("2026-12-31");

        // Act & Assert
        assertThrows(NullPointerException.class, () -> new DrivingPrivilege(null, issueDate, expiryDate));
    }

    @Test
    @DisplayName("Constructor throws NullPointerException when issueDate is null")
    void constructor_nullIssueDate_throwsNullPointerException() {
        // Arrange
        LocalDate expiryDate = LocalDate.now(ZoneOffset.UTC);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> new DrivingPrivilege("A", null, expiryDate));
    }

    @Test
    @DisplayName("Constructor throws NullPointerException when expiryDate is null")
    void constructor_nullExpiryDate_throwsNullPointerException() {
        // Arrange
        LocalDate issueDate = LocalDate.now(ZoneOffset.UTC);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> new DrivingPrivilege("A", issueDate, null));
    }

    @Test
    @DisplayName("Constructor handles empty restrictionCodes array")
    void constructor_emptyRestrictionCodes_handlesGracefully() {
        // Arrange
        LocalDate issueDate = LocalDate.now(ZoneOffset.UTC);
        LocalDate expiryDate = LocalDate.now(ZoneOffset.UTC);
        String[] restrictionCodes = new String[0];

        // Act & Assert
        assertDoesNotThrow(() -> {
            DrivingPrivilege privilege = new DrivingPrivilege("A", issueDate, expiryDate, restrictionCodes);
            assertNotNull(privilege);
        });
    }

    @Test
    @DisplayName("Constructor handles empty restrictionCodes array")
    void constructor_noRestrictionCodes_handlesGracefully() {
        // Arrange
        LocalDate issueDate = LocalDate.now(ZoneOffset.UTC);
        LocalDate expiryDate = LocalDate.now(ZoneOffset.UTC);

        // Act & Assert
        assertDoesNotThrow(() -> {
            DrivingPrivilege privilege = new DrivingPrivilege("A", issueDate, expiryDate);
            assertNotNull(privilege);
        });
    }

    @Test
    @DisplayName("Constructor handles empty restrictionCodes array")
    void constructor_restrictionCodeClasses_handlesGracefully() {
        // Arrange
        LocalDate issueDate = LocalDate.now(ZoneOffset.UTC);
        LocalDate expiryDate = LocalDate.now(ZoneOffset.UTC);
        RestrictionCode[] codes = new RestrictionCode[]{new RestrictionCode("A")};

        // Act & Assert
        assertDoesNotThrow(() -> {
            DrivingPrivilege privilege = new DrivingPrivilege("A", issueDate, expiryDate, codes);
            assertNotNull(privilege);
        });
    }
}
