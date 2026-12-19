package fr.but.bibliotheque.data.repository;

/** Groups the repositories of the library, to keep constructor signatures short. */
public final class LibraryRepositories {

    private final SeriesRepository series;
    private final VolumeRepository volumes;

    /**
     * Creates the group.
     *
     * @param series the series repository
     * @param volumes the volume repository
     */
    public LibraryRepositories(SeriesRepository series, VolumeRepository volumes) {
        this.series = series;
        this.volumes = volumes;
    }

    public SeriesRepository series() {
        return series;
    }

    public VolumeRepository volumes() {
        return volumes;
    }
}
