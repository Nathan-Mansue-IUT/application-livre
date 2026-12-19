package fr.but.bibliotheque.data.remote;

import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.domain.model.BookMetadata;
import java.util.Optional;

/**
 * Asks a first catalogue, then a second one when the first fails or does not know the book.
 * The rest of the application still sees a single {@link BookMetadataProvider}.
 */
public class FallbackMetadataProvider implements BookMetadataProvider {

    private final BookMetadataProvider primary;
    private final BookMetadataProvider secondary;

    /**
     * Creates the provider.
     *
     * @param primary the catalogue asked first
     * @param secondary the catalogue asked when the first one gives no result
     */
    public FallbackMetadataProvider(BookMetadataProvider primary,
            BookMetadataProvider secondary) {
        this.primary = primary;
        this.secondary = secondary;
    }

    @Override
    public void findByIsbn(String isbn, ResultCallback<Optional<BookMetadata>> callback) {
        primary.findByIsbn(isbn, new ResultCallback<Optional<BookMetadata>>() {
            @Override
            public void onSuccess(Optional<BookMetadata> result) {
                if (result.isPresent()) {
                    callback.onSuccess(result);
                } else {
                    secondary.findByIsbn(isbn, callback);
                }
            }

            @Override
            public void onError(Exception primaryError) {
                secondary.findByIsbn(isbn, callback);
            }
        });
    }
}
