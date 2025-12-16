package uk.gov.dvla.mwc.cbor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.HexFormat;

import uk.gov.dvla.mwc.enums.CBORTag;
import uk.gov.dvla.mwc.enums.CBORType;
import uk.gov.dvla.mwc.exceptions.ValidationException;

/**
 * A class for encoding various data types into CBOR (Concise Binary Object Representation) format.
 * CBOR is a binary data serialisation format based on RFC 7049.
 * This class provides methods to encode different data types like booleans, dates, integers, strings, etc.
 * into their CBOR binary representation.
 */
public class CBOREntity {

    /**
     * Value indicating that 1 byte of additional data follows.
     */
    private static final int ADDITIONAL_INFO_ONE_BYTE = 24;

    /**
     * Value indicating that 2 bytes of additional data follow.
     */
    private static final int ADDITIONAL_INFO_TWO_BYTES = 25;

    /**
     * Value indicating that 4 bytes of additional data follow.
     */
    private static final int ADDITIONAL_INFO_FOUR_BYTES = 26;

    /**
     * Value indicating that 8 bytes of additional data follow.
     */
    private static final int ADDITIONAL_INFO_EIGHT_BYTES = 27;

    /**
     * Number of bits to shift for 1 byte.
     */
    private static final int SHIFT_BITS_8 = 8;

    /**
     * Number of bits to shift for 2 bytes.
     */
    private static final int SHIFT_BITS_16 = 16;

    /**
     * Number of bits to shift for 3 bytes.
     */
    private static final int SHIFT_BITS_24 = 24;

    /**
     * Number of bits to shift for 4 bytes.
     */
    private static final int SHIFT_BITS_32 = 32;

    /**
     * Number of bits to shift for 5 bytes.
     */
    private static final int SHIFT_BITS_40 = 40;

    /**
     * Number of bits to shift for 6 bytes.
     */
    private static final int SHIFT_BITS_48 = 48;

    /**
     * Number of bits to shift for 7 bytes.
     */
    private static final int SHIFT_BITS_56 = 56;

    /**
     * Maximum value that can be stored in a single byte (255).
     */
    private static final int MAX_BYTE_VALUE = 0xFF;

    /**
     * Maximum value that can be stored in two bytes (65,535).
     */
    private static final int MAX_SHORT_VALUE = 0xFFFF;

    /**
     * Maximum value that can be stored in four bytes (4,294,967,295).
     */
    private static final long MAX_INT_VALUE = 0xFFFF_FFFFL;

    /**
     * Number of bits to shift for CBOR major type.
     */
    private static final int MAJOR_TYPE_SHIFT_BITS = 5;

    /**
     * Encodes a CBOR tag with its associated value.
     *
     * @param tag The CBOR tag to encode
     * @return The encoded tag as a byte array
     */
    protected byte[] encodeTag(final CBORTag tag) {
        return encodeMajorWithNumber(CBORType.TAG, tag.getValue());
    }

    /**
     * Generates the CBOR header data with a major 3 bits and lower 5 bits of info.
     * It also handles larger numbers to append extra bytes required.
     * The major type occupies the leftmost 3 bits, which are bit-shifted 5 to the left.
     *
     * @param major  The CBOR major type
     * @param number The number to encode
     * @return The encoded CBOR header as a byte array
     * @throws ValidationException If an I/O error occurs during encoding
     */
    protected byte[] encodeMajorWithNumber(final CBORType major, final Number number) {
        int shiftedMajor = (major.getValue() << MAJOR_TYPE_SHIFT_BITS);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            switch (number) {
                case Integer i ->
                    // Integer
                        encodeMajorWithInteger(outputStream, shiftedMajor, i);
                case Long l ->
                    // Long
                        encodeMajorWithLong(outputStream, shiftedMajor, l);
                case BigInteger bigInteger ->
                    // BigInteger
                        encodeMajorWithBigInteger(outputStream, shiftedMajor, bigInteger);
                default -> throw new AssertionError(String.format(
                        "The number given to encodeMajorWithNumber() is unexpected: %s",
                        number.getClass().getSimpleName()));
            }

            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new ValidationException(e.getMessage());
        }
    }

    /**
     * Encodes an integer value with the specified major type.
     * Handles different integer sizes (1, 2, or 4 bytes) based on the value.
     *
     * @param outputStream The output stream to write to
     * @param shiftedMajor The shifted major type bits
     * @param value        The integer value to encode
     * @throws IOException If an I/O error occurs
     */
    private void encodeMajorWithInteger(
            final OutputStream outputStream,
            final int shiftedMajor,
            final int value) throws IOException {
        if (value < ADDITIONAL_INFO_ONE_BYTE) {
            // Only 1 byte
            // Up to value 24 as 24-27 is used for the following outcomes and 28-31 is unused
            outputStream.write(shiftedMajor | value);
        } else if (value <= MAX_BYTE_VALUE) {
            // Major and following 1 byte
            // MAX_BYTE_VALUE is the maximum value 1 byte can take
            encodeMajorWith8Bits(outputStream, shiftedMajor, value);
        } else if (value <= MAX_SHORT_VALUE) {
            // Major and following 2 bytes
            // MAX_SHORT_VALUE is the maximum value 2 bytes can take
            encodeMajorWith16Bits(outputStream, shiftedMajor, value);
        } else {
            // Major and following 4 bytes
            // This is the maximum an integer can take
            encodeMajorWith32Bits(outputStream, shiftedMajor, value);
        }
    }

    /**
     * Encodes a long value with the specified major type.
     * Delegates to the appropriate method based on the value's size.
     *
     * @param outputStream The output stream to write to
     * @param shiftedMajor The shifted major type bits
     * @param value        The long value to encode
     * @throws IOException If an I/O error occurs
     */
    private void encodeMajorWithLong(
            final OutputStream outputStream,
            final int shiftedMajor,
            final long value) throws IOException {
        if (value <= Integer.MAX_VALUE) {
            // Integer
            encodeMajorWithInteger(outputStream, shiftedMajor, (int) value);
        } else if (value <= MAX_INT_VALUE) {
            // Major and following 4 bytes
            encodeMajorWith32Bits(outputStream, shiftedMajor, (int) value);
        } else {
            // Major and following 8 bytes
            encodeMajorWith64Bits(outputStream, shiftedMajor, value);
        }
    }

    /**
     * Encodes a BigInteger value with the specified major type.
     * Delegates to the appropriate method based on the value's size.
     *
     * @param outputStream The output stream to write to
     * @param shiftedMajor The shifted major type bits
     * @param number       The BigInteger value to encode
     * @throws IOException If an I/O error occurs
     */
    private void encodeMajorWithBigInteger(
            final OutputStream outputStream,
            final int shiftedMajor,
            final BigInteger number) throws IOException {
        // 64 bits at most.
        long value = number.longValue();

        if (number.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) <= 0) {
            // Long
            encodeMajorWithLong(outputStream, shiftedMajor, value);
        } else {
            // Major and following 8 bytes
            encodeMajorWith64Bits(outputStream, shiftedMajor, value);
        }
    }

    /**
     * Encodes an 8-bit value with the specified major type.
     * Uses the magic number 24 to signify 1 byte of additional data.
     *
     * @param outputStream The output stream to write to
     * @param shiftedMajor The shifted major type bits
     * @param value        The value to encode (using only the lowest 8 bits)
     * @throws IOException If an I/O error occurs
     */
    private void encodeMajorWith8Bits(
            final OutputStream outputStream,
            final int shiftedMajor,
            final int value) throws IOException {
        // ADDITIONAL_INFO_ONE_BYTE signifies that there is 1 byte of additional data
        outputStream.write(shiftedMajor | ADDITIONAL_INFO_ONE_BYTE);
        outputStream.write(value);
    }

    /**
     * Encodes a 16-bit value with the specified major type.
     * Uses the ADDITIONAL_INFO_TWO_BYTES to signify 2 bytes of additional data.
     *
     * @param outputStream The output stream to write to
     * @param shiftedMajor The shifted major type bits
     * @param value        The value to encode (using only the lowest 16 bits)
     * @throws IOException If an I/O error occurs
     */
    private void encodeMajorWith16Bits(
            final OutputStream outputStream,
            final int shiftedMajor,
            final int value) throws IOException {
        // ADDITIONAL_INFO_TWO_BYTES signifies that there are 2 bytes of additional data
        outputStream.write(shiftedMajor | ADDITIONAL_INFO_TWO_BYTES);
        // Write the higher order byte first
        outputStream.write(value >> SHIFT_BITS_8);
        // Write the lower order byte
        outputStream.write(value);
    }

    /**
     * Encodes a 32-bit value with the specified major type.
     * Uses the ADDITIONAL_INFO_FOUR_BYTES to signify 4 bytes of additional data.
     *
     * @param outputStream The output stream to write to
     * @param shiftedMajor The shifted major type bits
     * @param value        The value to encode (using all 32 bits)
     * @throws IOException If an I/O error occurs
     */
    private void encodeMajorWith32Bits(
            final OutputStream outputStream,
            final int shiftedMajor,
            final int value
    ) throws IOException {
        // ADDITIONAL_INFO_FOUR_BYTES signifies that there are 4 bytes of additional data
        outputStream.write(shiftedMajor | ADDITIONAL_INFO_FOUR_BYTES);
        outputStream.write(value >> SHIFT_BITS_24);
        outputStream.write(value >> SHIFT_BITS_16);
        outputStream.write(value >> SHIFT_BITS_8);
        outputStream.write(value);
    }

    /**
     * Encodes a 64-bit value with the specified major type.
     * Uses the ADDITIONAL_INFO_EIGHT_BYTES to signify 8 bytes of additional data.
     *
     * @param outputStream The output stream to write to
     * @param shiftedMajor The shifted major type bits
     * @param value        The value to encode (using all 64 bits)
     * @throws IOException If an I/O error occurs
     */
    private void encodeMajorWith64Bits(
            final OutputStream outputStream,
            final int shiftedMajor,
            final long value
    ) throws IOException {
        // ADDITIONAL_INFO_EIGHT_BYTES signifies that there are 8 bytes of additional data
        outputStream.write(shiftedMajor | ADDITIONAL_INFO_EIGHT_BYTES);
        outputStream.write((int) (value >> SHIFT_BITS_56));
        outputStream.write((int) (value >> SHIFT_BITS_48));
        outputStream.write((int) (value >> SHIFT_BITS_40));
        outputStream.write((int) (value >> SHIFT_BITS_32));
        outputStream.write((int) (value >> SHIFT_BITS_24));
        outputStream.write((int) (value >> SHIFT_BITS_16));
        outputStream.write((int) (value >> SHIFT_BITS_8));
        outputStream.write((int) (value));
    }

    /**
     * Encodes a boolean value to its CBOR representation.
     * Boolean is a special type where there is no content.
     * The lower 5 bits contain whether it's true or false.
     * High-order bits are 0b111 (7).
     * True value has lower bits 0b10101.
     * False value has lower bits 0b10100.
     * Combined data for true is 0b11110101 which is 0xF5.
     *
     * @param bool The boolean value to encode
     * @return The encoded boolean as a byte array
     */
    protected byte[] fromBoolean(final boolean bool) {
        if (bool) {
            return HexFormat.of().parseHex("f5");
        } else {
            return HexFormat.of().parseHex("f4");
        }
    }

    /**
     * Encodes a null value to its CBOR representation.
     * Null acts exactly the same as a boolean.
     * Null value has lower bits 0b10110.
     * Combined data for null is 0b11110110 which is 0xF6.
     *
     * @return The encoded null as a byte array
     */
    protected byte[] fromNull() {
        return HexFormat.of().parseHex("f6");
    }

    /**
     * Encodes a Date object to its CBOR representation as a full date.
     * Full-date is represented as a tagged type with value 1004.
     * The date is formatted as "yyyy-MM-dd" and encoded as a string.
     *
     * @param date The Date object to encode
     * @return The encoded date as a byte array
     */
    protected byte[] fromDate(final Date date) {
        String dt = new SimpleDateFormat("yyyy-MM-dd").format(date);
        // Use constant for date string length
        byte[] byteValue = concatHeaderValue(
                encodeMajorWithNumber(CBORType.STRING, dt.length()),
                dt.getBytes(StandardCharsets.UTF_8));

        return concatHeaderValue(encodeTag(CBORTag.FULL_DATE), byteValue);
    }

    protected byte[] fromDate(final LocalDate date) {
        String dt = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        // Use constant for date string length
        byte[] byteValue = concatHeaderValue(
                encodeMajorWithNumber(CBORType.STRING, dt.length()),
                dt.getBytes(StandardCharsets.UTF_8));

        return concatHeaderValue(encodeTag(CBORTag.FULL_DATE), byteValue);
    }

    /**
     * Encodes a LocalDateTime object to its CBOR representation.
     * The date-time is formatted as "yyyy-MM-ddTHH:mm:ssZ" and encoded as a string.
     *
     * @param dt The LocalDateTime object to encode
     * @return The encoded date-time as a byte array
     */
    protected byte[] fromLocalDateTime(final LocalDateTime dt) {
        String dtString = dt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"));
        // Use constant for date-time string length
        byte[] byteValue = concatHeaderValue(
                encodeMajorWithNumber(CBORType.STRING, dtString.length()),
                dtString.getBytes(StandardCharsets.UTF_8));

        return concatHeaderValue(encodeTag(CBORTag.T_DATE), byteValue);
    }

    /**
     * Encodes an Integer value to its CBOR representation.
     * Delegates to either fromNegativeNumber or fromUnsignedNumber based on the sign of the number.
     *
     * @param number The Integer value to encode
     * @return The encoded integer as a byte array
     */
    protected byte[] fromInteger(final Integer number) {
        if (number < 0) {
            return fromNegativeNumber(number);
        } else {
            return fromUnsignedNumber(number);
        }
    }

    /**
     * Encodes an unsigned (positive) Integer value to its CBOR representation.
     * Uses major type 0 for unsigned integers.
     *
     * @param number The unsigned Integer value to encode
     * @return The encoded unsigned integer as a byte array
     * @throws IllegalArgumentException If the number is negative
     */
    protected byte[] fromUnsignedNumber(final Integer number) {
        if (number < 0) {
            throw new IllegalArgumentException("Cannot encode a negative number");
        }

        return encodeMajorWithNumber(CBORType.UNSIGNED, number);
    }

    /**
     * Encodes a negative Integer value to its CBOR representation.
     * Uses major type 1 for negative integers.
     *
     * @param number The negative Integer value to encode
     * @return The encoded negative integer as a byte array
     * @throws IllegalArgumentException If the number is zero or positive
     */
    protected byte[] fromNegativeNumber(final Integer number) {
        if (number > -1) {
            throw new IllegalArgumentException("Cannot encode a positive number");
        }

        /*
            The value of the item is -1 minus the argument.
            https://www.rfc-editor.org/rfc/rfc8949.html#name-major-types
         */
        return encodeMajorWithNumber(CBORType.SIGNED, -1 - number);
    }

    /**
     * Encodes a String value to its CBOR representation.
     * The high-order bits for string are 0b011 Bitwise-OR with string length as low-order bits.
     * An example string of "test" would have the header 0b01100000 OR (|) 0b100 => 0b01100100.
     * If the string is null, it is encoded as a CBOR null value.
     *
     * @param string The String value to encode
     * @return The encoded string as a byte array
     */
    public byte[] fromString(final String string) {
        if (string == null) {
            return fromNull();
        }
        byte[] byteValue = string.getBytes(StandardCharsets.UTF_8);

        return concatHeaderValue(encodeMajorWithNumber(CBORType.STRING, byteValue.length), byteValue);
    }

    /**
     * Encodes a byte array to its CBOR representation as a byte string.
     * Uses major type 2 for byte strings.
     *
     * @param bS The byte array to encode
     * @return The encoded byte string as a byte array
     */
    public byte[] fromByteString(final byte[] bS) {
        return concatHeaderValue(encodeMajorWithNumber(CBORType.BYTESTRING, bS.length), bS);
    }

    /**
     * Encodes a string array to its CBOR representation.
     *
     * @param sA The string array to encode
     * @return The encoded string array as a byte array
     */
    public byte[] fromStringArray(final String[] sA) {
        DataArray dataArray = new DataArray();
        for (String s : sA) {
            dataArray.addMap(fromString(s));
        }

        return dataArray.encode();
    }

    /**
     * Concatenates a header byte array with a body byte array.
     * Used to combine CBOR headers with their associated values.
     *
     * @param header The header byte array
     * @param body   The body byte array
     * @return The concatenated byte array
     */
    protected byte[] concatHeaderValue(final byte[] header, final byte[] body) {
        byte[] result = Arrays.copyOf(header, header.length + body.length);
        System.arraycopy(body, 0, result, header.length, body.length);
        return result;
    }
}
