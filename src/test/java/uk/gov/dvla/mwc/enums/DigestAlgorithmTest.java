package uk.gov.dvla.mwc.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DigestAlgorithmTest {

    @Test
    void testToString() {
        // Test that toString() returns the correct value for each enum value
        assertEquals("SHA-256", DigestAlgorithm.SHA256.toString());
        assertEquals("SHA-384", DigestAlgorithm.SHA384.toString());
        assertEquals("SHA-512", DigestAlgorithm.SHA512.toString());
    }
}
