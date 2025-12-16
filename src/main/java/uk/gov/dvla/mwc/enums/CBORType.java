package uk.gov.dvla.mwc.enums;

/**
 * Enumeration of CBOR major types as defined in RFC 7049.
 * Each type represents a different data format in the CBOR encoding.
 */
public enum CBORType {
    /**
     * Major type 0: Unsigned integer.
     */
    UNSIGNED(0),

    /**
     * Major type 1: Negative integer.
     */
    SIGNED(1),

    /**
     * Major type 2: Byte string.
     */
    BYTESTRING(2),

    /**
     * Major type 3: Text string.
     */
    STRING(3),

    /**
     * Major type 4: Array of data items.
     */
    ARRAY(4),

    /**
     * Major type 5: Map of key-pair items.
     */
    MAP(5),

    /**
     * Major type 6: Tagged data item.
     */
    TAG(6),

    /**
     * Major type 7: Boolean value (true/false/null).
     */
    BOOLEAN(7);

    /**
     * The integer value representing the major type in CBOR encoding.
     */
    private final int value;

    public static CBORType fromValue(int value) {
        for (CBORType type : values()) {
            if (type.value == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown CBOR type: " + value);
    }
    /**
     * Constructor for CBORType enum.
     *
     * @param value The integer value representing the major type
     */
    CBORType(final int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
