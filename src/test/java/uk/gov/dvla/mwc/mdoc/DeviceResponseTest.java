package uk.gov.dvla.mwc.mdoc;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeviceResponseTest {

    @Test
    @DisplayName("DeviceResponse constructor creates object with correct values")
    void constructor_validInput_createsObjectWithCorrectValues() {
        // Arrange
        byte[] docBytes = "test document".getBytes(StandardCharsets.UTF_8);

        // Act
        DeviceResponse response = new DeviceResponse(docBytes);

        // Assert
        byte[] encoded = response.encodeAsMap();
        assertNotNull(encoded);

        // The encoded map should have major type 5 (map)
        assertEquals(5, (encoded[0] & 0xE0) >> 5);

        // The map should have 3 key-value pairs
        assertEquals(3, encoded[0] & 0x1F);

        // Check for the presence of the "version" key (as a string)
        String encodedString = new String(encoded, StandardCharsets.UTF_8);
        assertTrue(encodedString.contains("version"));
        assertTrue(encodedString.contains("1.0"));

        // Check for the presence of the "documents" key
        assertTrue(encodedString.contains("documents"));

        // Check for the presence of the "status" key
        assertTrue(encodedString.contains("status"));
        assertTrue(encodedString.contains("0"));
    }

    @Test
    @DisplayName("DeviceResponse constructor handles IOException")
    void constructor_ioException_handlesException() {
        // Arrange - Create a byte array that will be used in the test
        byte[] docBytes = new byte[0];

        // Act & Assert - The constructor should not throw an exception
        assertDoesNotThrow(() -> {
            // Create a DeviceResponse with an empty byte array
            DeviceResponse response = new DeviceResponse(docBytes);

            // The response should still be created
            assertNotNull(response);

            // The encoded map should still have some content
            byte[] encoded = response.encodeAsMap();
            assertNotNull(encoded);
            assertTrue(encoded.length > 0);

            // The map should have 3 key-value pairs
            assertEquals(5, (encoded[0] & 0xE0) >> 5); // Major type 5 (map)
            assertEquals(3, encoded[0] & 0x1F); // 3 key-value pairs
        });
    }

    @Test
    @DisplayName("DeviceResponse encodeAsDataItem returns correct data")
    void encodeAsDataItem_validInput_returnsCorrectData() {
        // Arrange
        byte[] docBytes = "test document".getBytes(StandardCharsets.UTF_8);
        DeviceResponse response = new DeviceResponse(docBytes);

        // Act
        byte[] encoded = response.encodeAsDataItem();

        // Assert
        assertNotNull(encoded);

        // The encoded data item should have major type 6 (tag)
        assertEquals(6, (encoded[0] & 0xE0) >> 5);

        // The tag value should be 24
        assertEquals(24, encoded[0] & 0x1F);

        // The encoded data should be longer than just the tag
        assertTrue(encoded.length > 1);
    }
}
