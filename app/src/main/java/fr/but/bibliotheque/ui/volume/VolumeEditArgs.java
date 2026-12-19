package fr.but.bibliotheque.ui.volume;

import android.os.Bundle;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.Volume;
import java.util.Optional;

/** Navigation arguments of the volume form. */
public final class VolumeEditArgs {

    private static final String ARG_VOLUME_ID = "volumeId";
    private static final String ARG_SERIES_ID = "seriesId";
    private static final String ARG_NUMBER = "number";
    private static final String ARG_ISBN = "isbn";
    private static final int NO_NUMBER = 0;

    private final long volumeId;
    private final long seriesId;
    private final int number;
    private final String isbn;

    private VolumeEditArgs(Bundle bundle) {
        this.volumeId = bundle.getLong(ARG_VOLUME_ID, Volume.NO_ID);
        this.seriesId = bundle.getLong(ARG_SERIES_ID, Series.NO_ID);
        this.number = bundle.getInt(ARG_NUMBER, NO_NUMBER);
        this.isbn = bundle.getString(ARG_ISBN);
    }

    /**
     * Reads the arguments of the screen.
     *
     * @param bundle the fragment arguments, may be {@code null}
     * @return the arguments
     */
    public static VolumeEditArgs fromBundle(Bundle bundle) {
        return new VolumeEditArgs(bundle == null ? new Bundle() : bundle);
    }

    /** @return the arguments to add a volume from scratch */
    public static Bundle forNewVolume() {
        return new Bundle();
    }

    /**
     * @param isbn the scanned ISBN, looked up as soon as the form opens
     * @return the arguments
     */
    public static Bundle forIsbn(String isbn) {
        Bundle bundle = new Bundle();
        bundle.putString(ARG_ISBN, isbn);
        return bundle;
    }

    /**
     * @param seriesId the series receiving the volume
     * @param number the volume number to propose
     * @return the arguments
     */
    public static Bundle forSeries(long seriesId, int number) {
        Bundle bundle = new Bundle();
        bundle.putLong(ARG_SERIES_ID, seriesId);
        bundle.putInt(ARG_NUMBER, number);
        return bundle;
    }

    /**
     * @param volumeId the volume to edit
     * @return the arguments
     */
    public static Bundle forVolume(long volumeId) {
        Bundle bundle = new Bundle();
        bundle.putLong(ARG_VOLUME_ID, volumeId);
        return bundle;
    }

    public long getVolumeId() {
        return volumeId;
    }

    public long getSeriesId() {
        return seriesId;
    }

    /** @return the number to propose, empty if none was given */
    public Optional<Integer> getNumber() {
        return number == NO_NUMBER ? Optional.empty() : Optional.of(number);
    }

    public Optional<String> getIsbn() {
        return Optional.ofNullable(isbn);
    }
}
