package uk.gov.dvla.mwc.cose;

import java.io.IOException;
import java.math.BigInteger;

import org.bouncycastle.asn1.ASN1InputStream;
import org.bouncycastle.asn1.ASN1Integer;
import org.bouncycastle.asn1.ASN1Sequence;

public final class ASN1Converter {

    private ASN1Converter() {
        // Private constructor to hide the implicit public one
    }

    /**
     * Converts a DER-encoded signature to a COSE signature.
     * Which is converting from ASN.1 to the "raw" format -
     * concatenating the R and S values into a single byte array.
     */
    public static byte[] convert(byte[] signature, int coordinateSize) throws IOException {
        try (ASN1InputStream asn1InputStream = new ASN1InputStream(signature)) {
            ASN1Sequence sequence = (ASN1Sequence) asn1InputStream.readObject();
            if (sequence == null || sequence.size() != 2) {
                throw new IOException("Invalid ASN.1 signature");
            }
            BigInteger signatureR = ((ASN1Integer) sequence.getObjectAt(0)).getValue();
            BigInteger signatureS = ((ASN1Integer) sequence.getObjectAt(1)).getValue();

            byte[] rBytes = signatureR.toByteArray();
            byte[] sBytes = signatureS.toByteArray();

            byte[] rPadded = toFixedLengthByteArray(rBytes, coordinateSize);
            byte[] sPadded = toFixedLengthByteArray(sBytes, coordinateSize);

            byte[] signatureConverted = new byte[coordinateSize * 2];
            System.arraycopy(rPadded, 0, signatureConverted, 0, coordinateSize);
            System.arraycopy(sPadded, 0, signatureConverted, coordinateSize, coordinateSize);

            return signatureConverted;
        }
    }

    private static byte[] toFixedLengthByteArray(byte[] input, int length) {
        if (input.length == length) {
            return input;
        }

        byte[] output = new byte[length];

        if (input.length > length) {
            if (input.length == (length + 1) && input[0] == 0) {
                System.arraycopy(input, 1, output, 0, length);
            }
        } else {
            System.arraycopy(input, 0, output, length - input.length, input.length);
        }
        return output;
    }
}
