package fr.but.bibliotheque.data.remote.dto.openlibrary;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** A book of an Open Library answer, read by Gson. */
public class OpenLibraryBook {

    private String title;
    private String subtitle;
    private List<OpenLibraryAuthor> authors;
    private OpenLibraryCover cover;

    public Optional<String> getTitle() {
        return Optional.ofNullable(title);
    }

    public Optional<String> getSubtitle() {
        return Optional.ofNullable(subtitle);
    }

    public List<OpenLibraryAuthor> getAuthors() {
        return authors == null ? Collections.emptyList() : authors;
    }

    public Optional<OpenLibraryCover> getCover() {
        return Optional.ofNullable(cover);
    }
}
