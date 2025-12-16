package uk.gov.dvla.mwc.cbor;

import java.util.Objects;

public class PassportMatches extends DataItem {

    private final boolean onsMatch;
    private final boolean stopMatch;
    private final boolean inProgressMatch;
    private final boolean recentlyCompletedMatch;

    public PassportMatches(boolean onsMatch, boolean stopMatch, boolean inProgressMatch, boolean recentlyCompletedMatch) {
        this.onsMatch = onsMatch;
        this.stopMatch = stopMatch;
        this.inProgressMatch = inProgressMatch;
        this.recentlyCompletedMatch = recentlyCompletedMatch;
    }

    public PassportMatches(Boolean onsMatch, Boolean stopMatch, Boolean inProgressMatch, Boolean recentlyCompletedMatch) {
        this.onsMatch = Objects.requireNonNullElse(onsMatch, false);
        this.stopMatch = Objects.requireNonNullElse(stopMatch, false);
        this.inProgressMatch = Objects.requireNonNullElse(inProgressMatch, false);
        this.recentlyCompletedMatch = Objects.requireNonNullElse(recentlyCompletedMatch, false);
    }

    public byte[] encode() {
        addPair("ons_match", fromBoolean(onsMatch));
        addPair("stop_match", fromBoolean(stopMatch));
        addPair("in_progress_match", fromBoolean(inProgressMatch));
        addPair("recently_completed_match", fromBoolean(recentlyCompletedMatch));

        return encodeAsMap();
    }
}
