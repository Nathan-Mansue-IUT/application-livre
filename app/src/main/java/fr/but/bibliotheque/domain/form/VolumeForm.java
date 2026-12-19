package fr.but.bibliotheque.domain.form;

import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.util.Texts;
import java.util.Objects;

/** Raw values typed in the volume form, before validation. */
public final class VolumeForm {

    private final String seriesTitle;
    private final String volumeTitle;
    private final String numberText;
    private final String isbnText;
    private final String author;
    private final BookType type;
    private final boolean owned;
    private final boolean read;

    private VolumeForm(Builder builder) {
        this.seriesTitle = builder.seriesTitle;
        this.volumeTitle = builder.volumeTitle;
        this.numberText = builder.numberText;
        this.isbnText = builder.isbnText;
        this.author = builder.author;
        this.type = builder.type;
        this.owned = builder.owned;
        this.read = builder.read;
    }

    /** @return a builder with empty fields */
    public static Builder builder() {
        return new Builder();
    }

    public String getSeriesTitle() {
        return seriesTitle;
    }

    public String getVolumeTitle() {
        return volumeTitle;
    }

    public String getNumberText() {
        return numberText;
    }

    public String getIsbnText() {
        return isbnText;
    }

    public String getAuthor() {
        return author;
    }

    public BookType getType() {
        return type;
    }

    public boolean isOwned() {
        return owned;
    }

    public boolean isRead() {
        return read;
    }

    /**
     * Gives the title of the series to attach the volume to. A volume without series becomes a
     * single-volume series named after the volume (requirement F10).
     *
     * @return the series title, or the volume title when no series was given
     */
    public String resolveSeriesTitle() {
        return Texts.isBlank(seriesTitle) ? volumeTitle : seriesTitle;
    }

    /** @return {@code true} if the user left the series field empty */
    public boolean isStandalone() {
        return Texts.isBlank(seriesTitle);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof VolumeForm)) {
            return false;
        }
        VolumeForm that = (VolumeForm) other;
        return owned == that.owned
                && read == that.read
                && seriesTitle.equals(that.seriesTitle)
                && volumeTitle.equals(that.volumeTitle)
                && numberText.equals(that.numberText)
                && isbnText.equals(that.isbnText)
                && author.equals(that.author)
                && type == that.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(seriesTitle, volumeTitle, numberText, isbnText, author, type, owned,
                read);
    }

    /** Builder of {@link VolumeForm}; {@code null} texts are stored as empty strings. */
    public static final class Builder {

        private String seriesTitle = "";
        private String volumeTitle = "";
        private String numberText = "";
        private String isbnText = "";
        private String author = "";
        private BookType type = BookType.OTHER;
        private boolean owned = true;
        private boolean read;

        private Builder() {
        }

        public Builder seriesTitle(String seriesTitle) {
            this.seriesTitle = Texts.trimToEmpty(seriesTitle);
            return this;
        }

        public Builder volumeTitle(String volumeTitle) {
            this.volumeTitle = Texts.trimToEmpty(volumeTitle);
            return this;
        }

        public Builder numberText(String numberText) {
            this.numberText = Texts.trimToEmpty(numberText);
            return this;
        }

        public Builder isbnText(String isbnText) {
            this.isbnText = Texts.trimToEmpty(isbnText);
            return this;
        }

        public Builder author(String author) {
            this.author = Texts.trimToEmpty(author);
            return this;
        }

        public Builder type(BookType type) {
            this.type = Objects.requireNonNull(type, "type");
            return this;
        }

        public Builder owned(boolean owned) {
            this.owned = owned;
            return this;
        }

        public Builder read(boolean read) {
            this.read = read;
            return this;
        }

        public VolumeForm build() {
            return new VolumeForm(this);
        }
    }
}
