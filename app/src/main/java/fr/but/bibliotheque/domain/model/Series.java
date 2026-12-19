package fr.but.bibliotheque.domain.model;

import fr.but.bibliotheque.domain.util.Texts;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * A series groups volumes sharing the same title (a saga, a manga, a comic series...).
 *
 * <p>Instances are immutable: use {@link #toBuilder()} to derive a modified copy.
 */
public final class Series {

    /** Identifier of a series that has not been saved yet. */
    public static final long NO_ID = 0L;

    private final long id;
    private final String title;
    private final String author;
    private final BookType type;
    private final OptionalInt totalVolumes;
    private final String coverUrl;
    private final Instant createdAt;

    private Series(Builder builder) {
        this.id = builder.id;
        this.title = builder.title.trim();
        this.author = builder.author;
        this.type = builder.type;
        this.totalVolumes = builder.totalVolumes;
        this.coverUrl = builder.coverUrl;
        this.createdAt = builder.createdAt;
    }

    /**
     * Starts building a series.
     *
     * @param title the series title, must not be blank
     * @return a new builder
     */
    public static Builder builder(String title) {
        return new Builder(title);
    }

    /** @return a builder initialised with the values of this series */
    public Builder toBuilder() {
        return new Builder(title)
                .id(id)
                .author(author)
                .type(type)
                .totalVolumes(totalVolumes)
                .coverUrl(coverUrl)
                .createdAt(createdAt);
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public BookType getType() {
        return type;
    }

    /** @return the total number of volumes, empty while the series is still running or unknown */
    public OptionalInt getTotalVolumes() {
        return totalVolumes;
    }

    public Optional<String> getCoverUrl() {
        return Optional.ofNullable(coverUrl);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Series)) {
            return false;
        }
        Series series = (Series) other;
        return id == series.id
                && title.equals(series.title)
                && author.equals(series.author)
                && type == series.type
                && totalVolumes.equals(series.totalVolumes)
                && Objects.equals(coverUrl, series.coverUrl)
                && createdAt.equals(series.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, author, type, totalVolumes, coverUrl, createdAt);
    }

    @Override
    public String toString() {
        return "Series{id=" + id + ", title='" + title + "', totalVolumes=" + totalVolumes + '}';
    }

    /** Builder of {@link Series}, validating the invariants in {@link #build()}. */
    public static final class Builder {

        private long id = NO_ID;
        private String title;
        private String author = "";
        private BookType type = BookType.OTHER;
        private OptionalInt totalVolumes = OptionalInt.empty();
        private String coverUrl;
        private Instant createdAt = Instant.now();

        private Builder(String title) {
            this.title = title;
        }

        public Builder id(long id) {
            this.id = id;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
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

        /**
         * Sets the total number of volumes.
         *
         * @param totalVolumes the total, or empty when the series is still running
         * @return this builder
         */
        public Builder totalVolumes(OptionalInt totalVolumes) {
            this.totalVolumes = Objects.requireNonNull(totalVolumes, "totalVolumes");
            return this;
        }

        /**
         * Sets the cover image.
         *
         * @param coverUrl the cover address; {@code null} or blank means "no cover"
         * @return this builder
         */
        public Builder coverUrl(String coverUrl) {
            this.coverUrl = Texts.isBlank(coverUrl) ? null : coverUrl.trim();
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
            return this;
        }

        /**
         * Creates the series.
         *
         * @return the immutable series
         * @throws IllegalArgumentException if the title is blank or the total is not positive
         */
        public Series build() {
            if (Texts.isBlank(title)) {
                throw new IllegalArgumentException("A series needs a title");
            }
            if (totalVolumes.isPresent() && totalVolumes.getAsInt() < Volume.FIRST_NUMBER) {
                throw new IllegalArgumentException("The total number of volumes must be positive");
            }
            return new Series(this);
        }
    }
}
