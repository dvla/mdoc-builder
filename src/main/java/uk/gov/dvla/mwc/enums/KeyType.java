package uk.gov.dvla.mwc.enums;

public enum KeyType {
    UNKNOWN(-1),
    OKP(1),
    EC2(2),
    RSA(3),
    SYMMETRIC(4),
    HSS_LMS(5),
    WALNUT_DSA(6),
    AKP(7);

    private final int value;

    KeyType(final int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
