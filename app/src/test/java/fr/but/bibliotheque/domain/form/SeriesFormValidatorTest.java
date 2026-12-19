package fr.but.bibliotheque.domain.form;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.EnumSet;
import java.util.OptionalInt;
import org.junit.Test;

public class SeriesFormValidatorTest {

    private final SeriesFormValidator validator = new SeriesFormValidator();

    @Test
    public void validate_withEmptyTotal_meansOngoingSeries() {
        SeriesForm form = SeriesForm.builder().title("One Piece").build();

        assertTrue(validator.validate(form, OptionalInt.empty()).isEmpty());
        assertFalse(validator.parseTotal(form).get().isPresent());
    }

    @Test
    public void validate_withMissingTitleAndInvalidTotal_returnsBothErrors() {
        SeriesForm form = SeriesForm.builder().totalText("-2").build();

        assertEquals(EnumSet.of(SeriesFormError.MISSING_TITLE, SeriesFormError.INVALID_TOTAL),
                validator.validate(form, OptionalInt.empty()));
    }

    @Test
    public void validate_withTotalBelowRecordedVolumes_returnsError() {
        SeriesForm form = SeriesForm.builder().title("Naruto").totalText("10").build();

        assertEquals(Collections.singleton(SeriesFormError.TOTAL_BELOW_RECORDED_VOLUMES),
                validator.validate(form, OptionalInt.of(12)));
    }

    @Test
    public void parseTotal_withText_returnsEmpty() {
        SeriesForm form = SeriesForm.builder().title("Naruto").totalText("abc").build();

        assertFalse(validator.parseTotal(form).isPresent());
    }
}
