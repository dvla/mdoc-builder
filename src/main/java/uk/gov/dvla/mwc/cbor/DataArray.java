package uk.gov.dvla.mwc.cbor;

import java.io.ByteArrayOutputStream;

import uk.gov.dvla.mwc.enums.CBORType;

/**
 * Represents a CBOR array data item that can contain multiple values.
 * This class provides methods to add values to the array and encode it in CBOR format.
 * It extends CBOREntity to inherit basic CBOR encoding functionality.
 */
public class DataArray extends CBOREntity {

    /**
     * Stream that accumulates the encoded array values.
     */
    private final ByteArrayOutputStream itemStream = new ByteArrayOutputStream();

    /**
     * The number of values in this array.
     */
    private int count = 0;

    /**
     * Adds a byte array value to this array.
     * Typically used to add encoded maps or other CBOR structures.
     *
     * @param value The byte array value to add
     */
    public void addMap(final byte[] value) {
        itemStream.writeBytes(value);
        count++;
    }

    /**
     * Encodes this data array as a CBOR array.
     * The array includes all values that have been added to this data array.
     *
     * @return The encoded array as a byte array
     */
    public byte[] encode() {
        return concatHeaderValue(encodeMajorWithNumber(CBORType.ARRAY, count), itemStream.toByteArray());
    }
}
