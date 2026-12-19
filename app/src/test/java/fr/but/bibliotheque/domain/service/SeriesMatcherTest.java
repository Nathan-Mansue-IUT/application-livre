package fr.but.bibliotheque.domain.service;

import static fr.but.bibliotheque.domain.TestData.series;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import fr.but.bibliotheque.domain.model.Series;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class SeriesMatcherTest {

    private final SeriesMatcher matcher = new SeriesMatcher();
    private final List<Series> library = Arrays.asList(series("One Piece"), series("Naruto"));

    @Test
    public void findByTitle_ignoresCaseAndSpaces() {
        assertEquals("One Piece", matcher.findByTitle(library, "  one   PIECE ").get().getTitle());
    }

    @Test
    public void findByTitle_withUnknownTitle_returnsEmpty() {
        assertFalse(matcher.findByTitle(library, "Bleach").isPresent());
    }

    @Test
    public void findByTitle_withBlankTitle_returnsEmpty() {
        assertFalse(matcher.findByTitle(library, " ").isPresent());
    }
}
