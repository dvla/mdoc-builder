package uk.gov.dvla.mwc.enums;

/**
 * Enumeration of CBOR tag values as defined in RFC 7049 and related specifications.
 * Tags provide additional semantic information about the tagged data item.
 */
public enum CBORTag {
    /**
     * Tag for date with time values in standard format.
     */
    T_DATE(0),

    /**
     * Tag for just date values (tag 1004).
     */
    FULL_DATE(1004),

    /**
     * Tag for encoded data items (tag 24).
     */
    DATA_ITEM(24),

    /**
     * Tag for COSE_Sign1 tagged message (tag 18).
     */
    COSE_SIGN1(18);

    /**
     * The integer value representing the tag in CBOR encoding.
     */
    private final int value;

    public static CBORTag fromValue(int value) {
        for (CBORTag tag : values()) {
            if (tag.value == value) {
                return tag;
            }
        }
        throw new IllegalArgumentException("Unknown CBOR tag: " + value);
    }

    /**
     * Constructor for CBORTag enum.
     *
     * @param value The integer value representing the tag
     */
    CBORTag(final int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
