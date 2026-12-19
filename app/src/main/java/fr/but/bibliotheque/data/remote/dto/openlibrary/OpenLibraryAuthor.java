package fr.but.bibliotheque.data.remote.dto.openlibrary;

import java.util.Optional;

/** An author of an Open Library book. */
public class OpenLibraryAuthor {

    private String name;

    public Optional<String> getName() {
        return Optional.ofNullable(name);
    }
}
