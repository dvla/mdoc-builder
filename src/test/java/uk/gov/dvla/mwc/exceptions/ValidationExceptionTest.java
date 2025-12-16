package uk.gov.dvla.mwc.exceptions;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ValidationExceptionTest {
    @Test
    void getMessage_test() {
        ValidationException e = new ValidationException("test");
        assertEquals("test", e.getMessage());
    }
}
