package fr.but.bibliotheque.domain.model;

/** Collection status of a series, used by the home screen filters. */
public enum SeriesStatus {
    /** The total number of volumes is unknown: the series is still being published. */
    ONGOING,
    /** The total number of volumes is known but some volumes are not owned yet. */
    FINISHED,
    /** Every volume of a finished series is owned. */
    COMPLETE
}
