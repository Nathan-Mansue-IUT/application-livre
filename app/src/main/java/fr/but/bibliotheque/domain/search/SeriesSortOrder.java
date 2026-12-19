package fr.but.bibliotheque.domain.search;

/** Available orders for the list of series. */
public enum SeriesSortOrder {
    /** Alphabetical order of the title. */
    NAME,
    /** Most recently created series first. */
    CREATED_AT,
    /** Highest progress first; series with an unknown total come last. */
    PROGRESS
}
