package uk.gov.dvla.mwc.cose;

import java.io.IOException;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.util.Arrays;

import org.bouncycastle.asn1.ASN1EncodableVector;
import org.bouncycastle.asn1.ASN1Integer;
import org.bouncycastle.asn1.DERSequence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ASN1ConverterTest {

    private byte[] validSignature;
    private int coordinateSize;

    @BeforeEach
    void setUp() throws IOException {
        // Create a valid ASN.1 signature with r and s values
        ASN1EncodableVector vector = new ASN1EncodableVector();
        vector.add(new ASN1Integer(BigInteger.valueOf(123456789L)));
        vector.add(new ASN1Integer(BigInteger.valueOf(987654321L)));
        DERSequence sequence = new DERSequence(vector);
        validSignature = sequence.getEncoded();
        coordinateSize = 32; // Common size for a P-256 curve
    }

    @Test
    void convert_validSignature_returnsCorrectByteArray() throws IOException {
        // Act
        byte[] result = ASN1Converter.convert(validSignature, coordinateSize);

        // Assert
        assertNotNull(result);
        assertEquals(coordinateSize * 2, result.length);
    }

    @Test
    void convert_nullSequence_throwsIOException() {
        // Arrange - Create a byte array that will result in null when read as ASN1Sequence
        byte[] invalidSignature = new byte[]{0x01, 0x02, 0x03}; // Not a valid ASN.1 sequence

        // Act & Assert
        assertThrows(IOException.class,
                () -> ASN1Converter.convert(invalidSignature, coordinateSize));
        // The exact exception message may vary depending on the underlying implementation
        // so we just verify that an IOException is thrown
    }

    @Test
    void convert_invalidSequenceSize_throwsIOException() throws IOException {
        // Arrange - Create a sequence with only one element
        ASN1EncodableVector vector = new ASN1EncodableVector();
        vector.add(new ASN1Integer(BigInteger.valueOf(123456789L)));
        DERSequence sequence = new DERSequence(vector);
        byte[] invalidSignature = sequence.getEncoded();

        // Act & Assert
        IOException exception = assertThrows(IOException.class,
                () -> ASN1Converter.convert(invalidSignature, coordinateSize));
        assertEquals("Invalid ASN.1 signature", exception.getMessage());
    }

    @Test
    void convert_ensureArrayCopyIsNecessary() throws Exception {
        // This test verifies that the System.arraycopy calls are necessary
        // by checking that the result contains the correct values from both r and s

        // Arrange - Create signature with distinct r and s values
        BigInteger r = new BigInteger("1234567890123456789012345678901234567890");
        BigInteger s = new BigInteger("9876543210987654321098765432109876543210");

        ASN1EncodableVector vector = new ASN1EncodableVector();
        vector.add(new ASN1Integer(r));
        vector.add(new ASN1Integer(s));
        DERSequence sequence = new DERSequence(vector);
        byte[] signature = sequence.getEncoded();

        // Act
        byte[] result = ASN1Converter.convert(signature, coordinateSize);

        // Assert
        // Extract r and s parts from the result
        byte[] rPart = Arrays.copyOfRange(result, 0, coordinateSize);
        byte[] sPart = Arrays.copyOfRange(result, coordinateSize, coordinateSize * 2);

        // Convert back to BigInteger for comparison (ignoring leading zeros)
        BigInteger extractedR = new BigInteger(1, rPart);
        BigInteger extractedS = new BigInteger(1, sPart);

        // Verify both r and s values are correctly copied
        assertEquals(r, extractedR);
        assertEquals(s, extractedS);
    }

    @Test
    void toFixedLengthByteArray_inputLengthEqualsTargetLength() throws Exception {
        // Arrange
        byte[] input = new byte[]{1, 2, 3, 4, 5};
        int length = 5;

        // Access the private method using reflection
        Method method = ASN1Converter.class.getDeclaredMethod("toFixedLengthByteArray", byte[].class, int.class);
        method.setAccessible(true);

        // Act
        byte[] result = (byte[]) method.invoke(null, input, length);

        // Assert
        assertSame(input, result, "When input length equals target length, the same array should be returned");
    }

    @Test
    void toFixedLengthByteArray_inputLengthGreaterWithLeadingZero() throws Exception {
        // Arrange
        byte[] input = new byte[]{0, 1, 2, 3, 4, 5}; // One byte longer with leading zero
        int length = 5;

        // Access the private method using reflection
        Method method = ASN1Converter.class.getDeclaredMethod("toFixedLengthByteArray", byte[].class, int.class);
        method.setAccessible(true);

        // Act
        byte[] result = (byte[]) method.invoke(null, input, length);

        // Assert
        assertArrayEquals(new byte[]{1, 2, 3, 4, 5}, result,
                "Should remove leading zero when input is one byte longer with leading zero");
    }

    @Test
    void toFixedLengthByteArray_inputLengthGreaterWithoutLeadingZero() throws Exception {
        // Arrange
        byte[] input = new byte[]{1, 2, 3, 4, 5, 6}; // One byte longer without leading zero
        int length = 5;

        // Access the private method using reflection
        Method method = ASN1Converter.class.getDeclaredMethod("toFixedLengthByteArray", byte[].class, int.class);
        method.setAccessible(true);

        // Act
        byte[] result = (byte[]) method.invoke(null, input, length);

        // Assert
        // In this case, the method doesn't handle this scenario explicitly, so the result should be a new array
        assertNotSame(input, result);
        assertEquals(length, result.length);
    }

    @Test
    void toFixedLengthByteArray_inputLengthLessThanTargetLength() throws Exception {
        // Arrange
        byte[] input = new byte[]{1, 2, 3};
        int length = 5;

        // Access the private method using reflection
        Method method = ASN1Converter.class.getDeclaredMethod("toFixedLengthByteArray", byte[].class, int.class);
        method.setAccessible(true);

        // Act
        byte[] result = (byte[]) method.invoke(null, input, length);

        // Assert
        assertArrayEquals(new byte[]{0, 0, 1, 2, 3}, result,
                "Should pad with leading zeros when input is shorter than target length");
    }
}
