package uk.gov.dvla.mwc.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class KeyTypeTest {

    @Test
    void testValues() {
        // Test that each enum value has the correct integer value
        assertEquals(1, KeyType.OKP.getValue());
        assertEquals(2, KeyType.EC2.getValue());
        assertEquals(4, KeyType.SYMMETRIC.getValue());
    }
}
