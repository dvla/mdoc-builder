package uk.gov.dvla.mwc.enums;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import uk.gov.dvla.mwc.exceptions.ValidationException;

class CodeSignTest {

    static Stream<Arguments> encodingTestCases() {
        return Stream.of(
                Arguments.of("fromString encodes < correctly", "<", CodeSign.LESS_THAN),
                Arguments.of("fromString encodes <= correctly", "<=", CodeSign.LESS_EQUAL),
                Arguments.of("fromString encodes > correctly", ">", CodeSign.MORE_THAN),
                Arguments.of("fromString encodes >= correctly", ">=", CodeSign.MORE_EQUAL),
                Arguments.of("fromString encodes = correctly", "=", CodeSign.EQUAL)
        );
    }

    @Test
    void testToString() {
        // Test that toString() returns the correct value for each enum value
        assertEquals("<", CodeSign.LESS_THAN.toString());
        assertEquals("<=", CodeSign.LESS_EQUAL.toString());
        assertEquals("=", CodeSign.EQUAL.toString());
        assertEquals(">", CodeSign.MORE_THAN.toString());
        assertEquals(">=", CodeSign.MORE_EQUAL.toString());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("encodingTestCases")
    void testFromString(String testName, String signValue, CodeSign expectedCodeSign) {
        // Arrange & Act
        CodeSign codeSign = CodeSign.fromString(signValue);

        // Assert
        assertEquals(expectedCodeSign, codeSign);
    }

    @Test
    void testFromString_badData() {
        assertThrows(ValidationException.class, () -> CodeSign.fromString("-"));
    }
}
