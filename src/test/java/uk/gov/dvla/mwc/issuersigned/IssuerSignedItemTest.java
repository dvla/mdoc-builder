package uk.gov.dvla.mwc.issuersigned;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.HexFormat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import uk.gov.dvla.mwc.cbor.DataValue;

class IssuerSignedItemTest {

    @Test
    @DisplayName("encode returns valid output when digestID is set")
    void encode_testValid() throws NoSuchFieldException, IllegalAccessException {
        // Arrange
        IssuerSignedItem item = new IssuerSignedItem("test", new DataValue("test"));
        item.setDigestId(1);
        Field randomField = item.getClass().getDeclaredField("random");
        randomField.setAccessible(true);
        randomField.set(item, item.fromByteString(HexFormat.of().parseHex("a1b2c3d4e5f6a7b8")));

        byte[] expectedOut = handleSigningBit(new BigInteger(
                "110110000001100001011000010001001010010001101000011001000110100101100111011001010111001101110100010010010100010000000001011100010110010101101100011001010110110101100101011011100111010001001001011001000110010101101110011101000110100101100110011010010110010101110010011001000111010001100101011100110111010001100110011100100110000101101110011001000110111101101101010010001010000110110010110000111101010011100101111101101010011110111000011011000110010101101100011001010110110101100101011011100111010001010110011000010110110001110101011001010110010001110100011001010111001101110100", 2).toByteArray());

        // Act
        byte[] out = item.encode();

        // Assert
        assert (out.length > 0);
        assertArrayEquals(out, expectedOut);
    }

    @Test
    @DisplayName("encode throws IllegalStateException when digestID is not set")
    void encode_digestIDNotSet_throwsIllegalStateException() {
        // Arrange
        IssuerSignedItem item = new IssuerSignedItem("test", new DataValue("test"));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, item::encode);
        assertEquals("digestID must be set before encoding", exception.getMessage());
    }

    @Test
    @DisplayName("encode returns cached bytes when called multiple times")
    void encode_calledMultipleTimes_returnsCachedBytes() throws NoSuchFieldException,
            IllegalAccessException {
        // Arrange
        IssuerSignedItem item = new IssuerSignedItem("test", new DataValue("test"));
        item.setDigestId(1);
        Field randomField = item.getClass().getDeclaredField("random");
        randomField.setAccessible(true);
        randomField.set(item, item.fromByteString(HexFormat.of().parseHex("a1b2c3d4e5f6a7b8")));

        // Act
        byte[] firstResult = item.encode();
        byte[] secondResult = item.encode();

        // Assert
        assertArrayEquals(firstResult, secondResult);
    }

    private byte[] handleSigningBit(byte[] array) {
        if (array[0] == 0) {
            byte[] tmp = new byte[array.length - 1];
            System.arraycopy(array, 1, tmp, 0, tmp.length);
            return tmp;
        }
        return array;
    }
}
