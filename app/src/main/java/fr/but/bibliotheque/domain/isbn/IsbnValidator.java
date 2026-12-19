package fr.but.bibliotheque.domain.isbn;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/** Validates and normalizes ISBN-10 and ISBN-13 codes, checksum included. */
public class IsbnValidator {

    private static final int ISBN_10_LENGTH = 10;
    private static final int ISBN_13_LENGTH = 13;
    private static final int ISBN_10_MODULUS = 11;
    private static final int ISBN_13_MODULUS = 10;
    private static final int ISBN_13_ODD_WEIGHT = 3;
    private static final int CHECK_DIGIT_TEN = 10;
    private static final int DECIMAL_RADIX = 10;
    private static final Pattern SEPARATORS = Pattern.compile("[\\s-]");
    private static final Pattern ISBN_10_FORMAT = Pattern.compile("\\d{9}[\\dX]");
    private static final Pattern ISBN_13_FORMAT = Pattern.compile("97[89]\\d{10}");

    /**
     * Removes spaces and hyphens and checks the code.
     *
     * @param rawIsbn the code as typed or scanned, may be {@code null}
     * @return the normalized code (digits and possibly a final X), empty if invalid
     */
    public Optional<String> normalize(String rawIsbn) {
        if (rawIsbn == null) {
            return Optional.empty();
        }
        String isbn = SEPARATORS.matcher(rawIsbn).replaceAll("").toUpperCase(Locale.ROOT);
        return isValidNormalized(isbn) ? Optional.of(isbn) : Optional.empty();
    }

    /**
     * Tells whether a code is a valid ISBN-10 or ISBN-13.
     *
     * @param rawIsbn the code, separators allowed
     * @return {@code true} if the format and the checksum are correct
     */
    public boolean isValid(String rawIsbn) {
        return normalize(rawIsbn).isPresent();
    }

    private boolean isValidNormalized(String isbn) {
        if (isbn.length() == ISBN_10_LENGTH) {
            return ISBN_10_FORMAT.matcher(isbn).matches() && hasValidIsbn10Checksum(isbn);
        }
        if (isbn.length() == ISBN_13_LENGTH) {
            return ISBN_13_FORMAT.matcher(isbn).matches() && hasValidIsbn13Checksum(isbn);
        }
        return false;
    }

    private boolean hasValidIsbn10Checksum(String isbn) {
        int sum = 0;
        for (int index = 0; index < ISBN_10_LENGTH; index++) {
            int weight = ISBN_10_LENGTH - index;
            sum += weight * isbn10DigitValue(isbn.charAt(index));
        }
        return sum % ISBN_10_MODULUS == 0;
    }

    private int isbn10DigitValue(char character) {
        return character == 'X' ? CHECK_DIGIT_TEN : Character.digit(character, DECIMAL_RADIX);
    }

    private boolean hasValidIsbn13Checksum(String isbn) {
        int sum = 0;
        for (int index = 0; index < ISBN_13_LENGTH; index++) {
            int digit = Character.digit(isbn.charAt(index), DECIMAL_RADIX);
            sum += index % 2 == 0 ? digit : digit * ISBN_13_ODD_WEIGHT;
        }
        return sum % ISBN_13_MODULUS == 0;
    }
}
