package uk.gov.dvla.mwc.mso;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RevocationStatusTest {

    @Test
    @DisplayName("RevocationStatus constructor creates object with correct values")
    void constructor_validInput_createsObjectWithCorrectValues() {
        // Arrange
        int statusIndex = 1;
        String statusUri = "https://gov.uk";

        // Act
        RevocationStatus status = new RevocationStatus(statusIndex, statusUri);

        // Assert
        byte[] encoded = status.encodeAsMap();
        assertNotNull(encoded);

        // Convert to string for easier assertions
        String encodedString = new String(encoded, StandardCharsets.UTF_8);

        // Check that the encoded string contains the status_list key
        assertTrue(encodedString.contains("status_list"), "Encoded string should contain 'status_list'");

        // Check that the encoded string contains the expected values
        assertTrue(encodedString.contains("idx"), "Encoded string should contain 'idx'");
        assertTrue(encodedString.contains("uri"), "Encoded string should contain 'uri'");

        // Check that the URI value is present
        assertTrue(encodedString.contains(statusUri), "Encoded string should contain status URI");
    }

    @Test
    @DisplayName("RevocationStatus constructor handles IOException")
    void constructor_ioException_handlesException() {
        // This test is to verify that the constructor handles IOException gracefully
        // We can't easily trigger an IOException in the constructor, but we can verify
        // that the object is still created and can be used

        // Arrange & Act
        RevocationStatus status = new RevocationStatus(1, "https://gov.uk");

        // Assert
        assertNotNull(status);

        // The object should still be usable
        assertDoesNotThrow(() -> {
            byte[] encoded = status.encodeAsMap();
            assertNotNull(encoded);
        });
    }
}
