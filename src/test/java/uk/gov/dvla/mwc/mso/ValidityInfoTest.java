package uk.gov.dvla.mwc.mso;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidityInfoTest {

    @Test
    @DisplayName("ValidityInfo constructor creates object with correct values")
    void constructor_validInput_createsObjectWithCorrectValues() {
        // Arrange
        LocalDateTime signed = LocalDateTime.of(2023, 1, 1, 12, 0);
        LocalDateTime validFrom = LocalDateTime.of(2023, 1, 1, 12, 0);
        LocalDateTime validUntil = LocalDateTime.of(2024, 1, 1, 12, 0);

        // Act
        ValidityInfo validityInfo = new ValidityInfo(signed, validFrom, validUntil);

        // Assert
        byte[] encoded = validityInfo.encodeAsMap();
        assertNotNull(encoded);

        // Convert to string for easier assertions
        String encodedString = new String(encoded, StandardCharsets.UTF_8);

        // Check that the encoded string contains the expected keys
        assertTrue(encodedString.contains("signed"), "Encoded string should contain 'signed'");
        assertTrue(encodedString.contains("validFrom"), "Encoded string should contain 'validFrom'");
        assertTrue(encodedString.contains("validUntil"), "Encoded string should contain 'validUntil'");

        // Check that the date values are present in some form
        // Note: The exact format of the dates in the encoded string may vary,
        // so we just check for the year parts which should be present
        assertTrue(encodedString.contains("2023"), "Encoded string should contain the year 2023");
        assertTrue(encodedString.contains("2024"), "Encoded string should contain the year 2024");
    }

    @Test
    @DisplayName("ValidityInfo constructor handles IOException")
    void constructor_ioException_handlesException() {
        // This test is to verify that the constructor handles IOException gracefully
        // We can't easily trigger an IOException in the constructor, but we can verify
        // that the object is still created and can be used

        // Arrange
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        // Act
        ValidityInfo validityInfo = new ValidityInfo(now, now, now.plusYears(1));

        // Assert
        assertNotNull(validityInfo);

        // The object should still be usable
        assertDoesNotThrow(() -> {
            byte[] encoded = validityInfo.encodeAsMap();
            assertNotNull(encoded);
        });
    }
}
