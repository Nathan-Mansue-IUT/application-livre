package fr.but.bibliotheque.data.remote;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import fr.but.bibliotheque.data.remote.dto.openlibrary.OpenLibraryBook;
import fr.but.bibliotheque.domain.isbn.VolumeTitleParser;
import fr.but.bibliotheque.domain.model.BookMetadata;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.Test;

public class OpenLibraryMapperTest {

    private static final String ISBN = "9782871294146";
    private static final Type ANSWER_TYPE = new TypeToken<Map<String, OpenLibraryBook>>() {
    }.getType();

    private final OpenLibraryMapper mapper = new OpenLibraryMapper(new VolumeTitleParser());

    private Optional<BookMetadata> map(String json) {
        Map<String, OpenLibraryBook> books = new Gson().fromJson(json, ANSWER_TYPE);
        return mapper.toMetadata(ISBN, books.values());
    }

    @Test
    public void toMetadata_withRealNarutoAnswer_extractsSeriesNumberAuthorAndCover() {
        // Given the answer of api/books?bibkeys=ISBN:9782871294146&format=json&jscmd=data
        String json = "{\"ISBN:9782871294146\":{\"title\":\"Naruto, tome 1\","
                + "\"authors\":[{\"url\":\"http://openlibrary.org/authors/OL2980579A\","
                + "\"name\":\"岸本斉史\"}],\"cover\":{"
                + "\"small\":\"https://covers.openlibrary.org/b/id/992006-S.jpg\","
                + "\"medium\":\"https://covers.openlibrary.org/b/id/992006-M.jpg\","
                + "\"large\":\"https://covers.openlibrary.org/b/id/992006-L.jpg\"},"
                + "\"number_of_pages\":208}}";

        // When
        BookMetadata metadata = map(json).get();

        // Then
        assertEquals("Naruto", metadata.getSeriesTitle().get());
        assertEquals(OptionalInt.of(1), metadata.getVolumeNumber());
        assertEquals("岸本斉史", metadata.getAuthor());
        assertEquals("https://covers.openlibrary.org/b/id/992006-M.jpg",
                metadata.getCoverUrl().get());
    }

    @Test
    public void toMetadata_withSubtitle_keepsItInTitle() {
        String json = "{\"ISBN:1\":{\"title\":\"Les Innommables, tome 10\","
                + "\"subtitle\":\"A l'est de Roswell\",\"authors\":[{\"name\":\"Yann\"},"
                + "{\"name\":\"Conrad\"}]}}";

        BookMetadata metadata = map(json).get();

        assertEquals("Les Innommables, tome 10 - A l'est de Roswell", metadata.getTitle());
        assertEquals("Les Innommables", metadata.getSeriesTitle().get());
        assertEquals("Yann, Conrad", metadata.getAuthor());
        assertFalse(metadata.getCoverUrl().isPresent());
    }

    @Test
    public void toMetadata_withUnknownIsbn_returnsEmpty() {
        assertFalse(map("{}").isPresent());
    }
}
