package fr.but.bibliotheque.data.remote.dto.openlibrary;

import java.util.Optional;

/** Cover addresses of an Open Library book. */
public class OpenLibraryCover {

    private String medium;
    private String large;
    private String small;

    /** @return the medium cover, otherwise the large one, otherwise the small one */
    public Optional<String> getBestCover() {
        if (medium != null) {
            return Optional.of(medium);
        }
        return Optional.ofNullable(large == null ? small : large);
    }
}
