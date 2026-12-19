package fr.but.bibliotheque.domain.form;

/** Validation errors of the series form. */
public enum SeriesFormError {
    /** The title is empty. */
    MISSING_TITLE,
    /** The total number of volumes is not a positive integer. */
    INVALID_TOTAL,
    /** The total is lower than the highest volume already recorded. */
    TOTAL_BELOW_RECORDED_VOLUMES
}
