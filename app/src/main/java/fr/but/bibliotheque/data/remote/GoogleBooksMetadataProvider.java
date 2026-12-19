package fr.but.bibliotheque.data.remote;

import androidx.annotation.NonNull;
import fr.but.bibliotheque.data.async.ResultCallback;
import fr.but.bibliotheque.data.remote.dto.GoogleBooksResponse;
import fr.but.bibliotheque.domain.model.BookMetadata;
import java.util.Optional;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * {@link BookMetadataProvider} using the Google Books API, which has good coverage of French
 * mangas and comics. Without API key, requests share a common daily quota that is often
 * exhausted: the provider is therefore backed by Open Library (see {@link
 * FallbackMetadataProvider}).
 */
public class GoogleBooksMetadataProvider implements BookMetadataProvider {

    private static final String ISBN_QUERY_PREFIX = "isbn:";
    private static final int MAX_RESULTS = 5;
    private static final int HTTP_NOT_FOUND = 404;

    private final GoogleBooksApi api;
    private final GoogleBooksMapper mapper;
    private final Optional<String> apiKey;

    /**
     * Creates the provider.
     *
     * @param api the Retrofit client
     * @param mapper converts the answers
     * @param apiKey the personal API key, empty to use the shared anonymous quota
     */
    public GoogleBooksMetadataProvider(GoogleBooksApi api, GoogleBooksMapper mapper,
            Optional<String> apiKey) {
        this.api = api;
        this.mapper = mapper;
        this.apiKey = apiKey;
    }

    @Override
    public void findByIsbn(String isbn, ResultCallback<Optional<BookMetadata>> callback) {
        api.search(ISBN_QUERY_PREFIX + isbn, MAX_RESULTS, apiKey.orElse(null))
                .enqueue(new Callback<GoogleBooksResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<GoogleBooksResponse> call,
                            @NonNull Response<GoogleBooksResponse> response) {
                        handleResponse(isbn, response, callback);
                    }

                    @Override
                    public void onFailure(@NonNull Call<GoogleBooksResponse> call,
                            @NonNull Throwable error) {
                        callback.onError(new MetadataUnavailableException(
                                MetadataUnavailableException.Reason.NO_NETWORK,
                                "Google Books unreachable", error));
                    }
                });
    }

    private void handleResponse(String isbn, Response<GoogleBooksResponse> response,
            ResultCallback<Optional<BookMetadata>> callback) {
        GoogleBooksResponse body = response.body();
        if (response.code() == HTTP_NOT_FOUND) {
            callback.onSuccess(Optional.empty());
        } else if (!response.isSuccessful() || body == null) {
            callback.onError(new MetadataUnavailableException(
                    MetadataUnavailableException.Reason.SERVICE_UNAVAILABLE,
                    "Google Books answered " + response.code(), null));
        } else {
            callback.onSuccess(mapper.toMetadata(isbn, body.getItems()));
        }
    }
}
