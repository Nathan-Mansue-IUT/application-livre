package fr.but.bibliotheque.domain.isbn;

import fr.but.bibliotheque.domain.util.Texts;
import java.util.OptionalInt;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts a series title and a volume number from a catalogue title, for example
 * "One Piece - Tome 12", "Naruto T05" or "Dragon Ball, Vol. 3".
 *
 * <p>Only explicit markers (tome, t., vol., volume, n°, #) are recognised, so that titles such
 * as "Fahrenheit 451" are not mistaken for a volume.
 */
public class VolumeTitleParser {

    private static final Pattern VOLUME_MARKER = Pattern.compile(
            "^(.+?)[\\s,:.\\-–—(]*"
                    + "(?:\\b(?:tome|vol(?:ume)?\\.?|t\\.?|n°|no\\.)|#)\\s*(\\d{1,4})\\b.*$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern TRAILING_SEPARATORS = Pattern.compile("[\\s,:.\\-–—(]+$");
    private static final int SERIES_GROUP = 1;
    private static final int NUMBER_GROUP = 2;

    /**
     * Splits a title.
     *
     * @param title the catalogue title, may be {@code null}
     * @return the series title and, if found, the volume number
     */
    public ParsedTitle parse(String title) {
        String cleaned = Texts.trimToEmpty(title);
        Matcher matcher = VOLUME_MARKER.matcher(cleaned);
        if (!matcher.matches()) {
            return new ParsedTitle(cleaned, OptionalInt.empty());
        }
        String series = TRAILING_SEPARATORS.matcher(matcher.group(SERIES_GROUP)).replaceAll("");
        int number = Integer.parseInt(matcher.group(NUMBER_GROUP));
        return new ParsedTitle(series, OptionalInt.of(number));
    }
}
