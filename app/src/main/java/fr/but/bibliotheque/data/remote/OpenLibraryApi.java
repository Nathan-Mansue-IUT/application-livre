package fr.but.bibliotheque.data.remote;

import fr.but.bibliotheque.data.remote.dto.openlibrary.OpenLibraryBook;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Query;

/** Retrofit description of the Open Library "books" endpoint (free, no key). */
public interface OpenLibraryApi {

    /** Base address of the API. */
    String BASE_URL = "https://openlibrary.org/";

    /** Open Library asks clients to identify themselves; no personal data is sent. */
    String USER_AGENT = "User-Agent: MaBibliotheque/1.0 (application Android)";

    /**
     * Looks up books.
     *
     * @param bibKeys the books, for example {@code ISBN:9782871294146}
     * @param format the answer format, always {@code json}
     * @param detail the level of detail, {@code data} gives author names and covers
     * @return the books found, indexed by key; empty if none
     */
    @Headers(USER_AGENT)
    @GET("api/books")
    Call<Map<String, OpenLibraryBook>> findBooks(@Query("bibkeys") String bibKeys,
            @Query("format") String format, @Query("jscmd") String detail);
}
