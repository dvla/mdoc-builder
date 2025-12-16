package uk.gov.dvla.mwc.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CBORTypeTest {

    @Test
    void testValues() {
        // Test that each enum value has the correct integer value
        assertEquals(0, CBORType.UNSIGNED.getValue());
        assertEquals(1, CBORType.SIGNED.getValue());
        assertEquals(2, CBORType.BYTESTRING.getValue());
        assertEquals(3, CBORType.STRING.getValue());
        assertEquals(4, CBORType.ARRAY.getValue());
        assertEquals(5, CBORType.MAP.getValue());
        assertEquals(6, CBORType.TAG.getValue());
    }
}
