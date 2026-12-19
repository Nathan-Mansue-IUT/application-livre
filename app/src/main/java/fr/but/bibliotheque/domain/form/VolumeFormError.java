package fr.but.bibliotheque.domain.form;

/** Validation errors of the volume form. */
public enum VolumeFormError {
    /** Neither a series title nor a volume title was given. */
    MISSING_TITLE,
    /** The volume number is not a positive integer. */
    INVALID_NUMBER,
    /** The ISBN has a wrong format or checksum. */
    INVALID_ISBN,
    /** The volume is marked as read but not as owned. */
    READ_WITHOUT_OWNED
}
