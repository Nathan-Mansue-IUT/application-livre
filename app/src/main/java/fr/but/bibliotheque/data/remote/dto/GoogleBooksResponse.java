package fr.but.bibliotheque.data.remote.dto;

import java.util.Collections;
import java.util.List;

/** JSON answer of the Google Books search, read by Gson. */
public class GoogleBooksResponse {

    private List<GoogleBookItem> items;

    /** @return the books found, empty if none */
    public List<GoogleBookItem> getItems() {
        return items == null ? Collections.emptyList() : items;
    }
}
