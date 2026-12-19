package fr.but.bibliotheque.domain.form;

import fr.but.bibliotheque.domain.model.Volume;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

/** Checks the series form and converts its texts into typed values. */
public class SeriesFormValidator {

    /**
     * Validates every field.
     *
     * @param form the typed values
     * @param highestRecordedNumber the highest volume number already in the series, if any
     * @return the errors found, empty if the form is valid
     */
    public Set<SeriesFormError> validate(SeriesForm form, OptionalInt highestRecordedNumber) {
        Set<SeriesFormError> errors = EnumSet.noneOf(SeriesFormError.class);
        if (form.getTitle().isEmpty()) {
            errors.add(SeriesFormError.MISSING_TITLE);
        }
        Optional<OptionalInt> total = parseTotal(form);
        if (!total.isPresent()) {
            errors.add(SeriesFormError.INVALID_TOTAL);
        } else if (isBelow(total.get(), highestRecordedNumber)) {
            errors.add(SeriesFormError.TOTAL_BELOW_RECORDED_VOLUMES);
        }
        return Collections.unmodifiableSet(errors);
    }

    /**
     * Reads the total number of volumes.
     *
     * @param form the typed values
     * @return empty if the text is invalid; otherwise the total, itself empty for an ongoing
     *     series (empty field)
     */
    public Optional<OptionalInt> parseTotal(SeriesForm form) {
        String text = form.getTotalText();
        if (text.isEmpty()) {
            return Optional.of(OptionalInt.empty());
        }
        try {
            int total = Integer.parseInt(text);
            return total >= Volume.FIRST_NUMBER
                    ? Optional.of(OptionalInt.of(total))
                    : Optional.empty();
        } catch (NumberFormatException notANumber) {
            return Optional.empty();
        }
    }

    private boolean isBelow(OptionalInt total, OptionalInt highestRecordedNumber) {
        return total.isPresent()
                && highestRecordedNumber.isPresent()
                && total.getAsInt() < highestRecordedNumber.getAsInt();
    }
}
