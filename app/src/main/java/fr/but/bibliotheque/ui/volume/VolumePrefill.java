package fr.but.bibliotheque.ui.volume;

import fr.but.bibliotheque.domain.model.BookType;
import java.util.Optional;

/**
 * Values to put into the volume form. Only the present values are written, so that a late
 * answer (ISBN lookup) does not erase what the user already typed elsewhere.
 */
public final class VolumePrefill {

    private String seriesTitle;
    private String volumeTitle;
    private Integer number;
    private String isbn;
    private String author;
    private BookType type;
    private Boolean owned;
    private Boolean read;

    public VolumePrefill seriesTitle(String value) {
        this.seriesTitle = value;
        return this;
    }

    public VolumePrefill volumeTitle(String value) {
        this.volumeTitle = value;
        return this;
    }

    public VolumePrefill number(int value) {
        this.number = value;
        return this;
    }

    public VolumePrefill isbn(String value) {
        this.isbn = value;
        return this;
    }

    public VolumePrefill author(String value) {
        this.author = value;
        return this;
    }

    public VolumePrefill type(BookType value) {
        this.type = value;
        return this;
    }

    public VolumePrefill owned(boolean value) {
        this.owned = value;
        return this;
    }

    public VolumePrefill read(boolean value) {
        this.read = value;
        return this;
    }

    public Optional<String> getSeriesTitle() {
        return Optional.ofNullable(seriesTitle);
    }

    public Optional<String> getVolumeTitle() {
        return Optional.ofNullable(volumeTitle);
    }

    public Optional<Integer> getNumber() {
        return Optional.ofNullable(number);
    }

    public Optional<String> getIsbn() {
        return Optional.ofNullable(isbn);
    }

    public Optional<String> getAuthor() {
        return Optional.ofNullable(author);
    }

    public Optional<BookType> getType() {
        return Optional.ofNullable(type);
    }

    public Optional<Boolean> getOwned() {
        return Optional.ofNullable(owned);
    }

    public Optional<Boolean> getRead() {
        return Optional.ofNullable(read);
    }
}
