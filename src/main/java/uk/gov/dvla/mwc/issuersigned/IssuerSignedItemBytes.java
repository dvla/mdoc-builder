package uk.gov.dvla.mwc.issuersigned;

import java.math.BigInteger;

import uk.gov.dvla.mwc.cbor.ByteConversion;

public record IssuerSignedItemBytes(byte[] bytes) {
    public IssuerSignedItemBytes(byte[] bytes) {
        this.bytes = bytes.clone();
    }

    @Override
    public byte[] bytes() {
        return this.bytes.clone();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof IssuerSignedItemBytes)) {
            return false;
        }
        return this.hashCode() == obj.hashCode();
    }

    @Override
    public int hashCode() {
        return new BigInteger(bytes).hashCode();
    }

    @Override
    public String toString() {
        return ByteConversion.toHex(bytes);
    }
}
