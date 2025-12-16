package uk.gov.dvla.mwc.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CBORTagTest {

    @Test
    void testValues() {
        // Test that each enum value has the correct integer value
        assertEquals(0, CBORTag.T_DATE.getValue());
        assertEquals(1004, CBORTag.FULL_DATE.getValue());
        assertEquals(24, CBORTag.DATA_ITEM.getValue());
        assertEquals(18, CBORTag.COSE_SIGN1.getValue());
    }
}
