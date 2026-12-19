package fr.but.bibliotheque.data.remote;

import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.domain.model.BookMetadata;
import java.util.Optional;

/**
 * Looks up book information by ISBN in an external catalogue. Only the ISBN leaves the device.
 *
 * <p>The application depends on this interface only, so that the catalogue (Google Books today)
 * can be replaced by another one, such as Open Library, without touching the rest of the code.
 */
public interface BookMetadataProvider {

    /**
     * Looks up a book.
     *
     * @param isbn a valid, normalized ISBN-10 or ISBN-13
     * @param callback receives the book, empty if the catalogue does not know it, or a
     *     {@link MetadataUnavailableException} if the catalogue cannot be reached
     */
    void findByIsbn(String isbn, ResultCallback<Optional<BookMetadata>> callback);
}
