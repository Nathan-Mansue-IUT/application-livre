package fr.but.bibliotheque.domain.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** Text helpers shared by the domain classes. */
public final class Texts {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern SPACES = Pattern.compile("\\s+");

    private Texts() {
    }

    /**
     * Tells whether a text is absent or only made of whitespace.
     *
     * @param text the text to check, may be {@code null}
     * @return {@code true} if the text carries no visible character
     */
    public static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    /**
     * Trims a text, turning {@code null} into an empty string.
     *
     * @param text the text to clean, may be {@code null}
     * @return the trimmed text, never {@code null}
     */
    public static String trimToEmpty(String text) {
        return text == null ? "" : text.trim();
    }

    /**
     * Builds a comparison key ignoring case only, as required to match series titles.
     *
     * @param text the text to convert, may be {@code null}
     * @return the trimmed, lower-case text with collapsed spaces
     */
    public static String caseInsensitiveKey(String text) {
        return SPACES.matcher(trimToEmpty(text)).replaceAll(" ").toLowerCase(Locale.ROOT);
    }

    /**
     * Builds a search key ignoring case and accents ("Éric" matches "eric").
     *
     * @param text the text to convert, may be {@code null}
     * @return the normalized text
     */
    public static String searchKey(String text) {
        String decomposed = Normalizer.normalize(caseInsensitiveKey(text), Normalizer.Form.NFD);
        return DIACRITICS.matcher(decomposed).replaceAll("");
    }
}
