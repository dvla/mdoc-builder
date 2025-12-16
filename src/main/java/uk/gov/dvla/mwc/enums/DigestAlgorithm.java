package uk.gov.dvla.mwc.enums;

public enum DigestAlgorithm {
    SHA256("SHA-256"),
    SHA384("SHA-384"),
    SHA512("SHA-512");

    private final String realName;

    DigestAlgorithm(final String realName) {
        this.realName = realName;
    }

    @Override
    public String toString() {
        return realName;
    }
}
