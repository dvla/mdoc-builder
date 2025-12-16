package uk.gov.dvla.mwc.issuersigned;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import uk.gov.dvla.mwc.cbor.ByteConversion;

class IssuerSignedItemBytesTest {

    @Test
    @DisplayName("equals returns true for identical byte arrays")
    void equals_identicalByteArrays_returnsTrue() {
        // Arrange
        byte[] bytes1 = {0x01, 0x02, 0x03};
        byte[] bytes2 = {0x01, 0x02, 0x03};
        IssuerSignedItemBytes item1 = new IssuerSignedItemBytes(bytes1);
        IssuerSignedItemBytes item2 = new IssuerSignedItemBytes(bytes2);

        // Act & Assert
        assertEquals(item1, item2);
    }

    @Test
    @DisplayName("equals returns false for different byte arrays")
    void equals_differentByteArrays_returnsFalse() {
        // Arrange
        byte[] bytes1 = {0x01, 0x02, 0x03};
        byte[] bytes2 = {0x01, 0x02, 0x04};
        IssuerSignedItemBytes item1 = new IssuerSignedItemBytes(bytes1);
        IssuerSignedItemBytes item2 = new IssuerSignedItemBytes(bytes2);

        // Act & Assert
        assertNotEquals(item1, item2);
    }

    @Test
    @DisplayName("equals returns false for non-IssuerSignedItemBytes objects")
    void equals_nonIssuerSignedItemBytes_returnsFalse() {
        // Arrange
        byte[] bytes = {0x01, 0x02, 0x03};
        IssuerSignedItemBytes item = new IssuerSignedItemBytes(bytes);
        Object other = new Object();

        // Act & Assert
        assertNotEquals(item, other);
    }

    @Test
    @DisplayName("hashCode returns same value for identical byte arrays")
    void hashCode_identicalByteArrays_returnsSameValue() {
        // Arrange
        byte[] bytes1 = {0x01, 0x02, 0x03};
        byte[] bytes2 = {0x01, 0x02, 0x03};
        IssuerSignedItemBytes item1 = new IssuerSignedItemBytes(bytes1);
        IssuerSignedItemBytes item2 = new IssuerSignedItemBytes(bytes2);

        // Act & Assert
        assertEquals(item1.hashCode(), item2.hashCode());
    }

    @Test
    @DisplayName("hashCode returns different value for different byte arrays")
    void hashCode_differentByteArrays_returnsDifferentValue() {
        // Arrange
        byte[] bytes1 = {0x01, 0x02, 0x03};
        byte[] bytes2 = {0x01, 0x02, 0x04};
        IssuerSignedItemBytes item1 = new IssuerSignedItemBytes(bytes1);
        IssuerSignedItemBytes item2 = new IssuerSignedItemBytes(bytes2);

        // Act & Assert
        assertNotEquals(item1.hashCode(), item2.hashCode());
    }

    @Test
    @DisplayName("toString returns hex representation of byte array")
    void toString_byteArray_returnsHexString() {
        // Arrange
        byte[] bytes = {0x01, 0x02, 0x03};
        IssuerSignedItemBytes item = new IssuerSignedItemBytes(bytes);
        String expected = ByteConversion.toHex(bytes);

        // Act
        String result = item.toString();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("bytes returns a clone of the original byte array")
    void bytes_returnsCloneOfOriginalByteArray() {
        // Arrange
        byte[] original = {0x01, 0x02, 0x03};
        IssuerSignedItemBytes item = new IssuerSignedItemBytes(original);

        // Act
        byte[] result = item.bytes();

        // Assert
        assertArrayEquals(original, result);
        assertNotSame(original, result); // Ensure it's a clone and referencing a different object
    }

    @Test
    @DisplayName("constructor creates a defensive copy of the byte array")
    void constructor_createsDefensiveCopyOfByteArray() {
        // Arrange
        byte[] original = {0x01, 0x02, 0x03};
        IssuerSignedItemBytes item = new IssuerSignedItemBytes(original);

        // Act - modify the original array
        original[0] = 0x04;

        // Assert - the item's bytes should not be affected
        byte[] result = item.bytes();
        assertEquals(0x01, result[0]);
    }
}
