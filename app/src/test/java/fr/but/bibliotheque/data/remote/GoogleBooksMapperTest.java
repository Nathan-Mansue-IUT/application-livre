package fr.but.bibliotheque.data.remote;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import com.google.gson.Gson;
import fr.but.bibliotheque.data.remote.dto.GoogleBooksResponse;
import fr.but.bibliotheque.domain.isbn.VolumeTitleParser;
import fr.but.bibliotheque.domain.model.BookMetadata;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.Test;

public class GoogleBooksMapperTest {

    private static final String ISBN = "9782723488525";

    private final GoogleBooksMapper mapper = new GoogleBooksMapper(new VolumeTitleParser());

    private Optional<BookMetadata> map(String json) {
        GoogleBooksResponse response = new Gson().fromJson(json, GoogleBooksResponse.class);
        return mapper.toMetadata(ISBN, response.getItems());
    }

    @Test
    public void toMetadata_withMangaTitle_extractsSeriesNumberAndSecureCover() {
        // Given
        String json = "{\"items\":[{\"volumeInfo\":{\"title\":\"One Piece\","
                + "\"subtitle\":\"Tome 12\",\"authors\":[\"Eiichiro Oda\"],"
                + "\"imageLinks\":{\"thumbnail\":\"http://books.google.com/c.jpg\"}}}]}";

        // When
        BookMetadata metadata = map(json).get();

        // Then
        assertEquals("One Piece - Tome 12", metadata.getTitle());
        assertEquals("One Piece", metadata.getSeriesTitle().get());
        assertEquals(OptionalInt.of(12), metadata.getVolumeNumber());
        assertEquals("Eiichiro Oda", metadata.getAuthor());
        assertEquals("https://books.google.com/c.jpg", metadata.getCoverUrl().get());
    }

    @Test
    public void toMetadata_withSeriesInfo_usesDisplayNumber() {
        String json = "{\"items\":[{\"volumeInfo\":{\"title\":\"Le Grand Voyage\","
                + "\"seriesInfo\":{\"bookDisplayNumber\":\"3\"}}}]}";

        assertEquals(OptionalInt.of(3), map(json).get().getVolumeNumber());
    }

    @Test
    public void toMetadata_withSeveralAuthors_joinsThem() {
        String json = "{\"items\":[{\"volumeInfo\":{\"title\":\"Astérix\","
                + "\"authors\":[\"René Goscinny\",\"Albert Uderzo\"]}}]}";

        assertEquals("René Goscinny, Albert Uderzo", map(json).get().getAuthor());
    }

    @Test
    public void toMetadata_withoutItems_returnsEmpty() {
        assertFalse(map("{\"totalItems\":0}").isPresent());
    }

    @Test
    public void toMetadata_skipsItemsWithoutTitle() {
        String json = "{\"items\":[{\"volumeInfo\":{}},{\"volumeInfo\":{\"title\":\"Dune\"}}]}";

        BookMetadata metadata = map(json).get();

        assertEquals("Dune", metadata.getTitle());
        assertFalse(metadata.getVolumeNumber().isPresent());
        assertFalse(metadata.getCoverUrl().isPresent());
    }
}
