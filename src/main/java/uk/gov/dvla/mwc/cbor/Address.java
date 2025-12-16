package uk.gov.dvla.mwc.cbor;

public final class Address extends DataItem {
    private final byte[] line1;
    private final byte[] line2;
    private final byte[] line3;
    private final byte[] line4;
    private final byte[] line5;
    private final byte[] postcode;
    private final byte[] language;
    private final byte[] country;
    private final byte[] dps;

    public Address(String line1, String line2, String line3, String line4, String line5,
                       String postcode, String language, String country, String dps) {

        this.line1 = fromString(line1);
        this.line2 = fromString(line2);
        this.line3 = fromString(line3);
        this.line4 = fromString(line4);
        this.line5 = fromString(line5);
        this.postcode = fromString(postcode);
        this.language = fromString(language);
        this.country = fromString(country);
        this.dps = fromString(dps);

    }

    public byte[] encode() {
        addPair("line_1", line1);

        if (line2 != null) {
            addPair("line_2", line2);
        }
        if (line3 != null) {
            addPair("line_3", line3);
        }
        if (line4 != null) {
            addPair("line_4", line4);
        }
        if (line5 != null) {
            addPair("line_5", line5);
        }
        if (postcode != null) {
            addPair("postcode", postcode);
        }
        if (language != null) {
            addPair("language", language);
        }
        if (country != null) {
            addPair("country", country);
        }
        if (dps != null) {
            addPair("dps", dps);
        }

        return encodeAsMap();
    }
}
