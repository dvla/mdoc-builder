package uk.gov.dvla.mwc.cbor.objects;

import java.time.LocalDate;
import java.util.Objects;

import uk.gov.dvla.mwc.cbor.DataArray;
import uk.gov.dvla.mwc.cbor.DataItem;
import uk.gov.dvla.mwc.cbor.AbstractDataItem;

public final class DrivingPrivilege extends AbstractDataItem {
    private final byte[] vehicleCategoryCode;
    private final byte[] issueDate;
    private final byte[] expiryDate;
    private final byte[] restrictionCodes;

    public DrivingPrivilege(String vehicleCategoryCode, LocalDate issueDate, LocalDate expiryDate) {
        this.vehicleCategoryCode = fromString(Objects.requireNonNull(vehicleCategoryCode));
        this.issueDate = fromDate(issueDate);
        this.expiryDate = fromDate(expiryDate);
        this.restrictionCodes = new byte[0];
    }

    public DrivingPrivilege(String vehicleCategoryCode, LocalDate issueDate, LocalDate expiryDate,
                            String[] restrictionCodes) {
        this.vehicleCategoryCode = fromString(Objects.requireNonNull(vehicleCategoryCode));
        this.issueDate = fromDate(issueDate);
        this.expiryDate = fromDate(expiryDate);

        if (restrictionCodes != null) {
            DataArray codes = new DataArray();
            for (String restrictionCode : restrictionCodes) {
                DataItem code = new DataItem();
                code.addPair("code", fromString(restrictionCode));
                codes.addMap(code.encodeAsMap());
            }
            this.restrictionCodes = codes.encode();
        } else {
            this.restrictionCodes = new byte[0];
        }
    }

    public DrivingPrivilege(String vehicleCategoryCode, LocalDate issueDate, LocalDate expiryDate,
                            RestrictionCode[] restrictionCodes) {
        this.vehicleCategoryCode = fromString(Objects.requireNonNull(vehicleCategoryCode));
        this.issueDate = fromDate(issueDate);
        this.expiryDate = fromDate(expiryDate);

        if (restrictionCodes != null) {
            DataArray codes = new DataArray();
            for (RestrictionCode restrictionCode : restrictionCodes) {
                codes.addMap(restrictionCode.encode());
            }
            this.restrictionCodes = codes.encode();
        } else {
            this.restrictionCodes = new byte[0];
        }
    }

    public byte[] encode() {
        addPair("vehicle_category_code", vehicleCategoryCode);
        addPair("issue_date", issueDate);
        addPair("expiry_date", expiryDate);

        if (restrictionCodes.length > 0) {
            addPair("codes", restrictionCodes);
        }

        return encodeAsMap();
    }
}
