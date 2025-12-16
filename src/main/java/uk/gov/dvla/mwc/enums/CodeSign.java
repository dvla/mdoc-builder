package uk.gov.dvla.mwc.enums;

import java.util.Arrays;
import java.util.Optional;

import uk.gov.dvla.mwc.exceptions.ValidationException;

public enum CodeSign {
    LESS_THAN("<"),
    LESS_EQUAL("<="),
    EQUAL("="),
    MORE_THAN(">"),
    MORE_EQUAL(">=");

    private final String realName;

    CodeSign(final String sign) {
        this.realName = sign;
    }

    public static CodeSign fromString(final String sign) throws ValidationException {
        Optional<CodeSign> found = Arrays.stream(CodeSign.values()).filter(
                value -> value.toString().equals(sign)
        ).findFirst();
        if (found.isEmpty()) {
            throw new ValidationException("Invalid CodeSign: " + sign);
        }
        return found.get();
    }

    @Override
    public String toString() {
        return realName;
    }
}
