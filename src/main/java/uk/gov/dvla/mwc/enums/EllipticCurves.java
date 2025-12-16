package uk.gov.dvla.mwc.enums;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

@SuppressWarnings("checkstyle:JavadocVariable")
public enum EllipticCurves {
    P256(1),
    P384(2),
    P521(3),
    X25519(4),
    X448(5),
    ED25519(6),
    ED448(7);

    private final int value;

    EllipticCurves(final int value) {
        this.value = value;
    }

    public static EllipticCurves fromValue(final String value) {
        EnumMap<EllipticCurves, String[]> map = new EnumMap<>(EllipticCurves.class);
        map.put(P256, new String[]{"prime256v1", "secp256r1"});
        map.put(P384, new String[]{"prime384v1", "secp384r1"});
        map.put(P521, new String[]{"prime521v1", "secp521r1"});

        for (Map.Entry<EllipticCurves, String[]> entry : map.entrySet()) {
            if (Arrays.stream(entry.getValue()).anyMatch(value::equalsIgnoreCase)) {
                return entry.getKey();
            }
        }

        try {
            return EllipticCurves.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown Elliptic Curve value: " + value);
        }
    }

    public int getValue() {
        return value;
    }
}
