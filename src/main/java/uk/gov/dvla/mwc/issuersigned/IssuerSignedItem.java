package uk.gov.dvla.mwc.issuersigned;

import java.security.SecureRandom;

import uk.gov.dvla.mwc.cbor.DataItem;
import uk.gov.dvla.mwc.cbor.DataValue;

/**
 * Represents an individual data element in the issuer-signed portion of a mobile document.
 * Each item contains an element identifier, a random value for uniqueness,
 * the actual element value, and a digest ID for verification.
 * It extends DataItem to inherit CBOR encoding functionality.
 */
public final class IssuerSignedItem extends DataItem {
    /**
     * A secure random number generator for creating random bytes.
     */
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * The encoded identifier for this element.
     */
    private final byte[] elementIdentifier;

    /**
     * Random bytes to ensure uniqueness.
     */
    private final byte[] random;

    /**
     * The encoded value of this element.
     */
    private final byte[] elementValue;

    /**
     * The ID of the digest for this item in the Mobile Security Object.
     * The default value of -1 indicates that the digest ID has not been set.
     */
    private int digestID = -1;

    /**
     * Cached bytes of the encoded item to avoid recomputation.
     */
    private IssuerSignedItemBytes issuerSignedItemBytes;

    /**
     * Constructs a new IssuerSignedItem with the specified identifier and value.
     * Generates random bytes for uniqueness.
     *
     * @param identifier The string identifier for this element
     * @param value      The data value for this element
     */
    public IssuerSignedItem(String identifier, DataValue value) {
        elementIdentifier = fromString(identifier);
        elementValue = value.toCBOR();
        random = fromByteString(getRandomBytes());
    }

    /**
     * Gets the digest ID for this item.
     *
     * @return The digest ID, or -1 if not set
     */
    public int getDigestId() {
        return this.digestID;
    }

    /**
     * Sets the digest ID for this item.
     * The digest ID must be set before encoding.
     *
     * @param digestIDInt The digest ID to set
     */
    public void setDigestId(int digestIDInt) {
        this.digestID = digestIDInt;
    }

    /**
     * Generates random bytes for uniqueness.
     * Creates a 16-byte random value using the secure random number generator.
     *
     * @return A 16-byte random value
     */
    private byte[] getRandomBytes() {
        byte[] randomBytes = new byte[16];
        secureRandom.nextBytes(randomBytes);
        return randomBytes;
    }

    /**
     * Encodes this item as a CBOR data item.
     * IssuerSignedItems are encoded as DataItems, which are CBOR tagged type with value 24.
     * The individual items inside are mapped data (key-value pairs) with major type 5.
     * If the item has already been encoded, returns the cached bytes.
     *
     * @return The encoded item as a byte array
     * @throws IllegalStateException If the digest ID has not been set
     */
    public byte[] encode() {
        if (issuerSignedItemBytes != null) {
            return issuerSignedItemBytes.bytes();
        }

        if (digestID == -1) {
            throw new IllegalStateException("digestID must be set before encoding");
        }
        addPair("digestID", fromUnsignedNumber(digestID));
        addPair("elementIdentifier", elementIdentifier);
        addPair("random", random);
        addPair("elementValue", elementValue);

        issuerSignedItemBytes = new IssuerSignedItemBytes(encodeAsDataItem());
        return issuerSignedItemBytes.bytes();
    }
}
