package uk.gov.dvla.mwc.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class KeyAlgorithmTest {

    @Test
    void testGetValue() {
        // Test that getValue() returns the correct value for each enum value
        assertEquals(1, EllipticCurves.P256.getValue());
        assertEquals(2, EllipticCurves.P384.getValue());
        assertEquals(3, EllipticCurves.P521.getValue());
        assertEquals(4, EllipticCurves.X25519.getValue());
        assertEquals(5, EllipticCurves.X448.getValue());
        assertEquals(6, EllipticCurves.ED25519.getValue());
        assertEquals(7, EllipticCurves.ED448.getValue());
    }
}
