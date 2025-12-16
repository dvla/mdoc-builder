package uk.gov.dvla.mwc.cbor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

public class DataValue extends CBOREntity {

    private final Object value;

    public DataValue(Object value) {
        this.value = value;
    }

    /*
        All types have a header of length 8 bits
        The higher order 3 bits refer to type
        The lower 5 bits refer to the size of data
        Then data is appended to this header
     */
    public byte[] toCBOR() {
        return switch (this.value) {
            case Integer i -> fromInteger(i);
            case Boolean b -> fromBoolean(b);
            case String s -> fromString(s);
            case byte[] bS -> fromByteString(bS);
            case Date d -> fromDate(d);
            case LocalDate d -> fromDate(d);
            case LocalDateTime ldt -> fromLocalDateTime(ldt);
            case AbstractDataItem aDataItem -> aDataItem.encode();
            case AbstractDataItem[] aDataItemArray -> fromDataItemArray(aDataItemArray);
            case DrivingPrivilege[] dp -> fromDrivingPrivileges(dp);
            case DQC[] dqcs -> fromDQCs(dqcs);
            case Entitlement e -> fromEntitlement(e);
            case String[] sA -> fromStringArray(sA);
            case PassportMatches pM -> pM.encode();
            default -> fromNull();
        };
    }

    /**
     * Encodes an array of AbstractDataItems to its CBOR representation.
     *
     * @param aDataItemArray The array of AbstractDataItems to encode
     * @return The encoded array as a byte array, or an empty byte array if an error occurs
     */
    protected byte[] fromDataItemArray(final AbstractDataItem[] aDataItemArray) {
        DataArray dataArray = new DataArray();

        for (AbstractDataItem dataItem : aDataItemArray) {
            dataArray.addMap(dataItem.encode());
        }

        return dataArray.encode();
    }

    /**
     * Encodes an array of DQC objects to its CBOR representation.
     * The array is encoded with major type 4.
     *
     * @param dqcs The array of DQC objects to encode
     * @return The encoded array as a byte array, or an empty byte array if an error occurs
     */
    protected byte[] fromDQCs(final DQC[] dqcs) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            outputStream.write(encodeMajorWithNumber(CBORType.ARRAY, dqcs.length));
            for (DQC dqc : dqcs) {
                outputStream.write(dqc.encode());
            }
        } catch (IOException e) {
            return new byte[0];
        }

        return outputStream.toByteArray();
    }

    /**
     * Encodes an Entitlement object to its CBOR representation.
     * The object is encoded with major type 4.
     *
     * @param entitlement The Entitlement object to encode
     * @return The encoded object as a byte, or an empty byte if an error occurs
     */
    protected byte[] fromEntitlement(final Entitlement entitlement) {
        return entitlement.encode();
    }
}
