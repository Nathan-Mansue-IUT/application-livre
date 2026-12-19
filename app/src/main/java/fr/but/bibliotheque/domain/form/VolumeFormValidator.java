package fr.but.bibliotheque.domain.form;

import fr.but.bibliotheque.domain.isbn.IsbnValidator;
import fr.but.bibliotheque.domain.model.Volume;
import fr.but.bibliotheque.domain.util.Texts;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

/** Checks the volume form and converts its texts into typed values. */
public class VolumeFormValidator {

    private final IsbnValidator isbnValidator;

    /** @param isbnValidator the validator used for the ISBN field */
    public VolumeFormValidator(IsbnValidator isbnValidator) {
        this.isbnValidator = isbnValidator;
    }

    /**
     * Validates every field.
     *
     * @param form the typed values
     * @return the errors found, empty if the form is valid
     */
    public Set<VolumeFormError> validate(VolumeForm form) {
        Set<VolumeFormError> errors = EnumSet.noneOf(VolumeFormError.class);
        if (Texts.isBlank(form.getSeriesTitle()) && Texts.isBlank(form.getVolumeTitle())) {
            errors.add(VolumeFormError.MISSING_TITLE);
        }
        if (!parseNumber(form).isPresent()) {
            errors.add(VolumeFormError.INVALID_NUMBER);
        }
        if (!form.getIsbnText().isEmpty() && !isbnValidator.isValid(form.getIsbnText())) {
            errors.add(VolumeFormError.INVALID_ISBN);
        }
        if (form.isRead() && !form.isOwned()) {
            errors.add(VolumeFormError.READ_WITHOUT_OWNED);
        }
        return Collections.unmodifiableSet(errors);
    }

    /**
     * Reads the volume number. An empty field means volume {@value Volume#FIRST_NUMBER}.
     *
     * @param form the typed values
     * @return the number, empty if the text is not a positive integer
     */
    public OptionalInt parseNumber(VolumeForm form) {
        String text = form.getNumberText();
        if (text.isEmpty()) {
            return OptionalInt.of(Volume.FIRST_NUMBER);
        }
        try {
            int number = Integer.parseInt(text);
            return number >= Volume.FIRST_NUMBER ? OptionalInt.of(number) : OptionalInt.empty();
        } catch (NumberFormatException notANumber) {
            return OptionalInt.empty();
        }
    }

    /**
     * Reads the ISBN.
     *
     * @param form the typed values
     * @return the normalized ISBN, empty if the field is empty or invalid
     */
    public Optional<String> parseIsbn(VolumeForm form) {
        return isbnValidator.normalize(form.getIsbnText());
    }
}
