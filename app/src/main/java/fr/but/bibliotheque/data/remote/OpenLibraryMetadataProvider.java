package fr.but.bibliotheque.data.remote;

import androidx.annotation.NonNull;
import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.data.remote.dto.openlibrary.OpenLibraryBook;
import fr.but.bibliotheque.domain.model.BookMetadata;
import java.util.Map;
import java.util.Optional;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** {@link BookMetadataProvider} using the free Open Library API, which needs no key. */
public class OpenLibraryMetadataProvider implements BookMetadataProvider {

    private static final String ISBN_KEY_PREFIX = "ISBN:";
    private static final String FORMAT_JSON = "json";
    private static final String DETAIL_DATA = "data";

    private final OpenLibraryApi api;
    private final OpenLibraryMapper mapper;

    /**
     * Creates the provider.
     *
     * @param api the Retrofit client
     * @param mapper converts the answers
     */
    public OpenLibraryMetadataProvider(OpenLibraryApi api, OpenLibraryMapper mapper) {
        this.api = api;
        this.mapper = mapper;
    }

    @Override
    public void findByIsbn(String isbn, ResultCallback<Optional<BookMetadata>> callback) {
        api.findBooks(ISBN_KEY_PREFIX + isbn, FORMAT_JSON, DETAIL_DATA)
                .enqueue(new Callback<Map<String, OpenLibraryBook>>() {
                    @Override
                    public void onResponse(@NonNull Call<Map<String, OpenLibraryBook>> call,
                            @NonNull Response<Map<String, OpenLibraryBook>> response) {
                        handleResponse(isbn, response, callback);
                    }

                    @Override
                    public void onFailure(@NonNull Call<Map<String, OpenLibraryBook>> call,
                            @NonNull Throwable error) {
                        callback.onError(new MetadataUnavailableException(
                                MetadataUnavailableException.Reason.NO_NETWORK,
                                "Open Library unreachable", error));
                    }
                });
    }

    private void handleResponse(String isbn, Response<Map<String, OpenLibraryBook>> response,
            ResultCallback<Optional<BookMetadata>> callback) {
        Map<String, OpenLibraryBook> books = response.body();
        if (!response.isSuccessful() || books == null) {
            callback.onError(new MetadataUnavailableException(
                    MetadataUnavailableException.Reason.SERVICE_UNAVAILABLE,
                    "Open Library answered " + response.code(), null));
        } else {
            callback.onSuccess(mapper.toMetadata(isbn, books.values()));
        }
    }
}
