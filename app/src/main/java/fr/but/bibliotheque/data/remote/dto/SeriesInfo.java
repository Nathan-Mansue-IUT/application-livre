package fr.but.bibliotheque.data.remote.dto;

import java.util.Optional;

/** Series information sometimes given by Google Books. */
public class SeriesInfo {

    private String bookDisplayNumber;

    /** @return the volume number as displayed by Google Books, for example "12" */
    public Optional<String> getBookDisplayNumber() {
        return Optional.ofNullable(bookDisplayNumber);
    }
}
