package fr.but.bibliotheque.domain.isbn;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Optional;
import org.junit.Test;

public class IsbnValidatorTest {

    private final IsbnValidator validator = new IsbnValidator();

    @Test
    public void isValid_withCorrectIsbn13_returnsTrue() {
        assertTrue(validator.isValid("9782723488525"));
    }

    @Test
    public void isValid_withHyphensAndSpaces_returnsTrue() {
        assertTrue(validator.isValid("978-2-7234 8852-5"));
    }

    @Test
    public void isValid_withWrongIsbn13Checksum_returnsFalse() {
        assertFalse(validator.isValid("9782723488526"));
    }

    @Test
    public void isValid_withCorrectIsbn10_returnsTrue() {
        assertTrue(validator.isValid("2723488527"));
    }

    @Test
    public void isValid_withIsbn10EndingWithX_returnsTrue() {
        assertTrue(validator.isValid("080442957x"));
    }

    @Test
    public void isValid_withWrongIsbn10Checksum_returnsFalse() {
        assertFalse(validator.isValid("2723488528"));
    }

    @Test
    public void isValid_withEanThatIsNotABook_returnsFalse() {
        assertFalse(validator.isValid("4006381333931"));
    }

    @Test
    public void isValid_withGarbage_returnsFalse() {
        assertFalse(validator.isValid("abc"));
        assertFalse(validator.isValid(""));
        assertFalse(validator.isValid(null));
    }

    @Test
    public void normalize_removesSeparatorsAndUppercasesX() {
        assertEquals(Optional.of("080442957X"), validator.normalize("0-8044-2957-x"));
    }
}
