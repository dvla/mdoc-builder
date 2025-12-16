package uk.gov.dvla.mwc.cbor.objects;

import uk.gov.dvla.mwc.cbor.DataItem;
import uk.gov.dvla.mwc.enums.CodeSign;

public final class RestrictionCode extends DataItem {
    private final byte[] code;
    private final byte[] value;
    private final byte[] sign;

    public RestrictionCode(String code, String value, CodeSign sign) {
        this.code = fromString(code);
        this.value = fromString(value);
        this.sign = fromString(sign.toString());
    }

    public RestrictionCode(String code, String value, String sign) {
        this.code = fromString(code);
        this.value = fromString(value);
        this.sign = fromString(CodeSign.fromString(sign).toString());
    }

    public RestrictionCode(String code) {
        this.code = fromString(code);
        this.value = null;
        this.sign = null;
    }

    public byte[] encode() {
        addPair("code", code);
        if (value != null) {
            addPair("value", value);
        }
        if (sign != null) {
            addPair("sign", sign);
        }
        return encodeAsMap();
    }
}
