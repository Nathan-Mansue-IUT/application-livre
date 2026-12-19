package fr.but.bibliotheque.domain.isbn;

import java.util.Objects;
import java.util.OptionalInt;

/** A book title split into a series title and a volume number. */
public final class ParsedTitle {

    private final String seriesTitle;
    private final OptionalInt volumeNumber;

    /**
     * Creates the result.
     *
     * @param seriesTitle the series part of the title
     * @param volumeNumber the volume number, empty if the title contains none
     */
    public ParsedTitle(String seriesTitle, OptionalInt volumeNumber) {
        this.seriesTitle = Objects.requireNonNull(seriesTitle, "seriesTitle");
        this.volumeNumber = Objects.requireNonNull(volumeNumber, "volumeNumber");
    }

    public String getSeriesTitle() {
        return seriesTitle;
    }

    public OptionalInt getVolumeNumber() {
        return volumeNumber;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ParsedTitle)) {
            return false;
        }
        ParsedTitle that = (ParsedTitle) other;
        return seriesTitle.equals(that.seriesTitle) && volumeNumber.equals(that.volumeNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seriesTitle, volumeNumber);
    }

    @Override
    public String toString() {
        return "ParsedTitle{'" + seriesTitle + "', " + volumeNumber + '}';
    }
}
