package uk.gov.dvla.mwc.cbor;

import java.io.ByteArrayOutputStream;

import uk.gov.dvla.mwc.enums.CBORTag;
import uk.gov.dvla.mwc.enums.CBORType;

/**
 * Represents a CBOR map data item that can contain key-value pairs.
 * This class provides methods to add pairs to the map and encode it in various CBOR formats.
 * It extends CBOREntity to inherit basic CBOR encoding functionality.
 */
public class DataItem extends CBOREntity {

    /**
     * Stream that accumulates the encoded key-value pairs.
     */
    private final ByteArrayOutputStream itemStream = new ByteArrayOutputStream();

    /**
     * The number of key-value pairs in this data item.
     */
    private int count = 0;

    /**
     * Adds a string key and byte array value pair to this data item.
     *
     * @param key   The string key
     * @param value The byte array value
     */
    public void addPair(String key, byte[] value) {
        if (value == null) {
            return;
        }
        itemStream.writeBytes(fromString(key));
        itemStream.writeBytes(value);
        count++;
    }

    /**
     * Adds an integer key and byte array value pair to this data item.
     *
     * @param key   The integer key
     * @param value The byte array value
     */
    public void addIdPair(int key, byte[] value) {
        itemStream.writeBytes(fromInteger(key));
        itemStream.writeBytes(value);
        count++;
    }

    /**
     * Encodes this data item as a tagged data item.
     * The data item is first encoded as a map, then as a byte string,
     * and finally tagged with the DATA_ITEM tag (24).
     *
     * @return The encoded tagged data item as a byte array
     */
    public byte[] encodeAsDataItem() {
        byte[] byteValue = fromByteString(encodeAsMap());

        return concatHeaderValue(encodeTag(CBORTag.DATA_ITEM), byteValue);
    }

    /**
     * Encodes this data item as a CBOR map.
     * The map includes all key-value pairs that have been added to this data item.
     *
     * @return The encoded map as a byte array
     */
    public byte[] encodeAsMap() {
        return concatHeaderValue(encodeMajorWithNumber(CBORType.MAP, count), itemStream.toByteArray());
    }
}
