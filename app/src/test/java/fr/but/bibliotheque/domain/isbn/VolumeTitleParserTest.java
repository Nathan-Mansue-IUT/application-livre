package fr.but.bibliotheque.domain.isbn;

import static org.junit.Assert.assertEquals;

import java.util.OptionalInt;
import org.junit.Test;

public class VolumeTitleParserTest {

    private final VolumeTitleParser parser = new VolumeTitleParser();

    private static ParsedTitle expected(String series, int number) {
        return new ParsedTitle(series, OptionalInt.of(number));
    }

    @Test
    public void parse_withTomeMarker_extractsSeriesAndNumber() {
        assertEquals(expected("One Piece", 12), parser.parse("One Piece - Tome 12"));
    }

    @Test
    public void parse_withShortMarker_extractsNumberWithoutLeadingZero() {
        assertEquals(expected("Naruto", 5), parser.parse("Naruto T05"));
    }

    @Test
    public void parse_withVolMarker_removesComma() {
        assertEquals(expected("Dragon Ball", 3), parser.parse("Dragon Ball, Vol. 3"));
    }

    @Test
    public void parse_withSubtitle_ignoresIt() {
        assertEquals(expected("Harry Potter", 1),
                parser.parse("Harry Potter Tome 1 : à l'école des sorciers"));
    }

    @Test
    public void parse_withHashMarker_extractsNumber() {
        assertEquals(expected("Bleach", 3), parser.parse("Bleach #3"));
    }

    @Test
    public void parse_withNumberWithoutMarker_keepsWholeTitle() {
        assertEquals(new ParsedTitle("Fahrenheit 451", OptionalInt.empty()),
                parser.parse("Fahrenheit 451"));
    }

    @Test
    public void parse_withWordStartingLikeMarker_keepsWholeTitle() {
        assertEquals(new ParsedTitle("Tintin au Tibet", OptionalInt.empty()),
                parser.parse("  Tintin au Tibet "));
    }

    @Test
    public void parse_withNull_returnsEmptyTitle() {
        assertEquals(new ParsedTitle("", OptionalInt.empty()), parser.parse(null));
    }
}
