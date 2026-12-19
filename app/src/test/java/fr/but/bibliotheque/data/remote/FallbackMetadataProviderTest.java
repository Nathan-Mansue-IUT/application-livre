package fr.but.bibliotheque.data.remote;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.domain.model.BookMetadata;
import java.util.Optional;
import org.junit.Test;

public class FallbackMetadataProviderTest {

    private static final String ISBN = "9782871294146";
    private static final BookMetadata NARUTO = BookMetadata.builder(ISBN, "Naruto, tome 1")
            .build();
    private static final Exception QUOTA_EXCEEDED = new MetadataUnavailableException(
            MetadataUnavailableException.Reason.SERVICE_UNAVAILABLE, "429", null);

    /** Catalogue answering immediately with a fixed result or error, counting its calls. */
    private static final class FakeProvider implements BookMetadataProvider {

        private final Optional<BookMetadata> result;
        private final Exception error;
        private int calls;

        FakeProvider(Optional<BookMetadata> result, Exception error) {
            this.result = result;
            this.error = error;
        }

        @Override
        public void findByIsbn(String isbn, ResultCallback<Optional<BookMetadata>> callback) {
            calls++;
            if (error != null) {
                callback.onError(error);
            } else {
                callback.onSuccess(result);
            }
        }
    }

    /** Records what the provider delivered. */
    private static final class RecordingCallback
            implements ResultCallback<Optional<BookMetadata>> {

        private Optional<BookMetadata> result;
        private Exception error;

        @Override
        public void onSuccess(Optional<BookMetadata> value) {
            result = value;
        }

        @Override
        public void onError(Exception failure) {
            error = failure;
        }
    }

    private static FakeProvider found() {
        return new FakeProvider(Optional.of(NARUTO), null);
    }

    private static FakeProvider notFound() {
        return new FakeProvider(Optional.empty(), null);
    }

    private static FakeProvider failing(Exception error) {
        return new FakeProvider(Optional.empty(), error);
    }

    @Test
    public void findByIsbn_whenPrimaryFindsBook_doesNotAskSecondary() {
        FakeProvider secondary = found();
        RecordingCallback callback = new RecordingCallback();

        new FallbackMetadataProvider(found(), secondary).findByIsbn(ISBN, callback);

        assertSame(NARUTO, callback.result.get());
        assertEquals(0, secondary.calls);
    }

    @Test
    public void findByIsbn_whenPrimaryQuotaIsExceeded_usesSecondary() {
        // Given Google Books answering 429 and Open Library knowing the book
        RecordingCallback callback = new RecordingCallback();

        // When
        new FallbackMetadataProvider(failing(QUOTA_EXCEEDED), found()).findByIsbn(ISBN,
                callback);

        // Then
        assertSame(NARUTO, callback.result.get());
        assertNull(callback.error);
    }

    @Test
    public void findByIsbn_whenPrimaryDoesNotKnowBook_usesSecondary() {
        RecordingCallback callback = new RecordingCallback();

        new FallbackMetadataProvider(notFound(), found()).findByIsbn(ISBN, callback);

        assertTrue(callback.result.isPresent());
    }

    @Test
    public void findByIsbn_whenNobodyKnowsBook_returnsEmpty() {
        RecordingCallback callback = new RecordingCallback();

        new FallbackMetadataProvider(failing(QUOTA_EXCEEDED), notFound()).findByIsbn(ISBN,
                callback);

        assertFalse(callback.result.isPresent());
    }

    @Test
    public void findByIsbn_whenBothFail_reportsSecondaryError() {
        Exception offline = new MetadataUnavailableException(
                MetadataUnavailableException.Reason.NO_NETWORK, "offline", null);
        RecordingCallback callback = new RecordingCallback();

        new FallbackMetadataProvider(failing(QUOTA_EXCEEDED), failing(offline)).findByIsbn(ISBN,
                callback);

        assertSame(offline, callback.error);
    }
}
