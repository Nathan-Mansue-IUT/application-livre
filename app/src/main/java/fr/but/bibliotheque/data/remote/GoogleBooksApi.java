package fr.but.bibliotheque.data.remote;

import fr.but.bibliotheque.data.remote.dto.GoogleBooksResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/** Retrofit description of the Google Books "volumes" endpoint. */
public interface GoogleBooksApi {

    /** Base address of the API. */
    String BASE_URL = "https://www.googleapis.com/books/v1/";

    /**
     * Searches books.
     *
     * @param query the search, for example {@code isbn:9782723488525}
     * @param maxResults the maximum number of results
     * @param apiKey the API key; Retrofit leaves the parameter out when it is {@code null}
     * @return the pending call
     */
    @GET("volumes")
    Call<GoogleBooksResponse> search(@Query("q") String query,
            @Query("maxResults") int maxResults, @Query("key") String apiKey);
}
