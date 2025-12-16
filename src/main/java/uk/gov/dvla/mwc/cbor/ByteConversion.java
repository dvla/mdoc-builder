package uk.gov.dvla.mwc.cbor;

import java.util.Base64;

/**
 * Utility class for converting byte arrays to different string representations.
 * Provides methods for converting bytes to hexadecimal and Base64 formats.
 */
public final class ByteConversion {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private ByteConversion() {
        // Private constructor to hide the implicit public one
    }

    /**
     * Converts a byte array to a hexadecimal string representation.
     *
     * @param bytes The byte array to convert
     * @return A hexadecimal string representation of the byte array, or an empty string if input is null
     */
    public static String toHex(final byte[] bytes) {
        if (bytes == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder();

        for (byte byt : bytes) {
            sb.append(encodeToHex(byt));
        }

        return sb.toString();
    }

    /**
     * Converts a byte array to a hexadecimal string representation.
     *
     * @param hexString The hex string to convert
     * @return A byte array representing the hex string, or an empty byte array if null
     */
    public static byte[] fromHex(final String hexString) {
        if (hexString == null) {
            return new byte[0];
        }

        int len = hexString.length();

        if (len % 2 != 0) {
            throw new IllegalArgumentException("Hex string must be an even number of characters");
        }

        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) Integer.parseInt(hexString.substring(i, i + 2), 16);
        }
        return data;
    }

    /**
     * Converts a byte array to a Base64 string representation.
     *
     * @param bytes The byte array to convert
     * @return A Base64 string representation of the byte array, or an empty string if input is null
     */
    public static String toBase64(final byte[] bytes) {
        if (bytes == null) {
            return "";
        }
        return Base64.getUrlEncoder().encodeToString(bytes);
    }

    /**
     * Converts a Base64 string to byte array representation.
     *
     * @param base64String The base64 string to convert
     * @return A byte array representative of the base64 string, or an empty byte array if input is null
     */
    public static byte[] fromBase64(final String base64String) {
        if (base64String == null) {
            return new byte[0];
        }
        return Base64.getUrlDecoder().decode(base64String);
    }

    /**
     * Encodes a single byte (represented as an int) to a two-character hexadecimal string.
     *
     * @param bits The byte value to encode
     * @return A two-character hexadecimal string
     */
    private static String encodeToHex(final int bits) {
        return String.format("%02x", (0xFF & bits));
    }
}
