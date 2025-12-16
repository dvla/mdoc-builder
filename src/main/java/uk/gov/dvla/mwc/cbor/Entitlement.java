package uk.gov.dvla.mwc.cbor;

import java.time.LocalDate;

public final class Entitlement extends DataItem {
    private final byte[] lgv;
    private final byte[] lgvEffectiveDate;
    private final byte[] lgvExpiryDate;
    private final byte[] pcv;
    private final byte[] pcvEffectiveDate;
    private final byte[] pcvExpiryDate;

    public Entitlement(boolean lgv, LocalDate lgvEffectiveDate, LocalDate lgvExpiryDate,
                       boolean pcv, LocalDate pcvEffectiveDate, LocalDate pcvExpiryDate) {
        this.lgv = fromBoolean(lgv);
        if (lgv) {
            this.lgvEffectiveDate = fromDate(lgvEffectiveDate);
            this.lgvExpiryDate = fromDate(lgvExpiryDate);
        } else {
            this.lgvEffectiveDate = null;
            this.lgvExpiryDate = null;
        }

        this.pcv = fromBoolean(pcv);
        if (pcv) {
            this.pcvEffectiveDate = fromDate(pcvEffectiveDate);
            this.pcvExpiryDate = fromDate(pcvExpiryDate);
        } else {
            this.pcvEffectiveDate = null;
            this.pcvExpiryDate = null;
        }
    }

    public byte[] encode() {
        addPair("lgv", lgv);
        if (lgvEffectiveDate != null) {
            addPair("lgv_effective_date", lgvEffectiveDate);
        }
        if (lgvExpiryDate != null) {
            addPair("lgv_expiry_date", lgvExpiryDate);
        }
        addPair("pcv", pcv);
        if (pcvEffectiveDate != null) {
            addPair("pcv_effective_date", pcvEffectiveDate);
        }
        if (pcvExpiryDate != null) {
            addPair("pcv_expiry_date", pcvExpiryDate);
        }

        return encodeAsMap();
    }
}
