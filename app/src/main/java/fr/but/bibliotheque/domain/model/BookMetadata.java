package fr.but.bibliotheque.domain.model;

import fr.but.bibliotheque.domain.util.Texts;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/** Book information found by ISBN in an external catalogue, used to pre-fill the form. */
public final class BookMetadata {

    private final String isbn;
    private final String title;
    private final String author;
    private final String coverUrl;
    private final String seriesTitle;
    private final OptionalInt volumeNumber;

    private BookMetadata(Builder builder) {
        this.isbn = builder.isbn;
        this.title = builder.title;
        this.author = builder.author;
        this.coverUrl = builder.coverUrl;
        this.seriesTitle = builder.seriesTitle;
        this.volumeNumber = builder.volumeNumber;
    }

    /**
     * Starts building metadata.
     *
     * @param isbn the ISBN that was looked up
     * @param title the book title as returned by the catalogue
     * @return a new builder
     */
    public static Builder builder(String isbn, String title) {
        return new Builder(isbn, title);
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Optional<String> getCoverUrl() {
        return Optional.ofNullable(coverUrl);
    }

    public Optional<String> getSeriesTitle() {
        return Optional.ofNullable(seriesTitle);
    }

    public OptionalInt getVolumeNumber() {
        return volumeNumber;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof BookMetadata)) {
            return false;
        }
        BookMetadata that = (BookMetadata) other;
        return isbn.equals(that.isbn)
                && title.equals(that.title)
                && author.equals(that.author)
                && Objects.equals(coverUrl, that.coverUrl)
                && Objects.equals(seriesTitle, that.seriesTitle)
                && volumeNumber.equals(that.volumeNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn, title, author, coverUrl, seriesTitle, volumeNumber);
    }

    /** Builder of {@link BookMetadata}. */
    public static final class Builder {

        private final String isbn;
        private final String title;
        private String author = "";
        private String coverUrl;
        private String seriesTitle;
        private OptionalInt volumeNumber = OptionalInt.empty();

        private Builder(String isbn, String title) {
            this.isbn = Objects.requireNonNull(isbn, "isbn");
            this.title = Texts.trimToEmpty(title);
        }

        public Builder author(String author) {
            this.author = Texts.trimToEmpty(author);
            return this;
        }

        public Builder coverUrl(String coverUrl) {
            this.coverUrl = Texts.isBlank(coverUrl) ? null : coverUrl.trim();
            return this;
        }

        public Builder seriesTitle(String seriesTitle) {
            this.seriesTitle = Texts.isBlank(seriesTitle) ? null : seriesTitle.trim();
            return this;
        }

        public Builder volumeNumber(OptionalInt volumeNumber) {
            this.volumeNumber = Objects.requireNonNull(volumeNumber, "volumeNumber");
            return this;
        }

        public BookMetadata build() {
            return new BookMetadata(this);
        }
    }
}
