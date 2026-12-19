package fr.but.bibliotheque.domain.form;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import fr.but.bibliotheque.domain.isbn.IsbnValidator;
import java.util.EnumSet;
import java.util.OptionalInt;
import org.junit.Test;

public class VolumeFormValidatorTest {

    private final VolumeFormValidator validator = new VolumeFormValidator(new IsbnValidator());

    @Test
    public void validate_withValidForm_returnsNoError() {
        VolumeForm form = VolumeForm.builder().seriesTitle("Naruto").numberText("3")
                .isbnText("9782723488525").build();

        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    public void validate_withInvalidFields_returnsEveryError() {
        VolumeForm form = VolumeForm.builder().numberText("0").isbnText("123")
                .owned(false).read(true).build();

        assertEquals(EnumSet.allOf(VolumeFormError.class), validator.validate(form));
    }

    @Test
    public void validate_withVolumeTitleOnly_isValid() {
        VolumeForm form = VolumeForm.builder().volumeTitle("Dune").build();

        assertTrue(validator.validate(form).isEmpty());
        assertEquals("Dune", form.resolveSeriesTitle());
        assertTrue(form.isStandalone());
    }

    @Test
    public void parseNumber_withEmptyText_returnsFirstVolume() {
        assertEquals(OptionalInt.of(1), validator.parseNumber(VolumeForm.builder().build()));
    }

    @Test
    public void parseNumber_withText_returnsEmpty() {
        VolumeForm form = VolumeForm.builder().numberText("douze").build();

        assertFalse(validator.parseNumber(form).isPresent());
    }

    @Test
    public void parseIsbn_normalizesValue() {
        VolumeForm form = VolumeForm.builder().isbnText("978-2-7234-8852-5").build();

        assertEquals("9782723488525", validator.parseIsbn(form).get());
    }
}
