package fr.but.bibliotheque.domain.model;

/** Reading state of a series, computed from its owned volumes. */
public enum ReadingState {
    /** No owned volume has been read. */
    NOT_STARTED,
    /** Some owned volumes have been read. */
    IN_PROGRESS,
    /** Every owned volume has been read. */
    READ
}
