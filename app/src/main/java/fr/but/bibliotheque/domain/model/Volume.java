package fr.but.bibliotheque.domain.model;

import fr.but.bibliotheque.domain.util.Texts;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * A single book belonging to exactly one {@link Series}.
 *
 * <p>Business rule: a volume can only be marked as read if it is owned. Unmarking a volume as
 * owned therefore also unmarks it as read.
 */
public final class Volume {

    /** Identifier of a volume that has not been saved yet. */
    public static final long NO_ID = 0L;

    /** Number of the first volume of a series. */
    public static final int FIRST_NUMBER = 1;

    private final long id;
    private final long seriesId;
    private final int number;
    private final String title;
    private final String isbn;
    private final String coverUrl;
    private final boolean owned;
    private final boolean read;
    private final Instant addedAt;

    private Volume(Builder builder) {
        this.id = builder.id;
        this.seriesId = builder.seriesId;
        this.number = builder.number;
        this.title = builder.title;
        this.isbn = builder.isbn;
        this.coverUrl = builder.coverUrl;
        this.owned = builder.owned;
        this.read = builder.read;
        this.addedAt = builder.addedAt;
    }

    /**
     * Starts building a volume.
     *
     * @param number the volume number in its series, starting at {@value #FIRST_NUMBER}
     * @return a new builder
     */
    public static Builder builder(int number) {
        return new Builder(number);
    }

    /** @return a builder initialised with the values of this volume */
    public Builder toBuilder() {
        return new Builder(number)
                .id(id)
                .seriesId(seriesId)
                .title(title)
                .isbn(isbn)
                .coverUrl(coverUrl)
                .owned(owned)
                .read(read)
                .addedAt(addedAt);
    }

    /**
     * Returns a copy with a new ownership state; a volume that is no longer owned is no longer
     * read either.
     *
     * @param newOwned the new ownership state
     * @return the updated copy
     */
    public Volume withOwned(boolean newOwned) {
        return toBuilder().owned(newOwned).read(newOwned && read).build();
    }

    /**
     * Returns a copy with a new reading state.
     *
     * @param newRead the new reading state
     * @return the updated copy
     * @throws IllegalStateException if the volume is marked as read without being owned
     */
    public Volume withRead(boolean newRead) {
        return toBuilder().read(newRead).build();
    }

    /**
     * Returns a copy attached to another series (moving a volume).
     *
     * @param newSeriesId the identifier of the target series
     * @return the updated copy
     */
    public Volume withSeriesId(long newSeriesId) {
        return toBuilder().seriesId(newSeriesId).build();
    }

    public long getId() {
        return id;
    }

    public long getSeriesId() {
        return seriesId;
    }

    public int getNumber() {
        return number;
    }

    public Optional<String> getTitle() {
        return Optional.ofNullable(title);
    }

    public Optional<String> getIsbn() {
        return Optional.ofNullable(isbn);
    }

    public Optional<String> getCoverUrl() {
        return Optional.ofNullable(coverUrl);
    }

    public boolean isOwned() {
        return owned;
    }

    public boolean isRead() {
        return read;
    }

    public Instant getAddedAt() {
        return addedAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Volume)) {
            return false;
        }
        Volume volume = (Volume) other;
        return id == volume.id
                && seriesId == volume.seriesId
                && number == volume.number
                && owned == volume.owned
                && read == volume.read
                && Objects.equals(title, volume.title)
                && Objects.equals(isbn, volume.isbn)
                && Objects.equals(coverUrl, volume.coverUrl)
                && addedAt.equals(volume.addedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, seriesId, number, title, isbn, coverUrl, owned, read, addedAt);
    }

    @Override
    public String toString() {
        return "Volume{id=" + id + ", seriesId=" + seriesId + ", number=" + number
                + ", owned=" + owned + ", read=" + read + '}';
    }

    /** Builder of {@link Volume}, validating the invariants in {@link #build()}. */
    public static final class Builder {

        private long id = NO_ID;
        private long seriesId = Series.NO_ID;
        private int number;
        private String title;
        private String isbn;
        private String coverUrl;
        private boolean owned = true;
        private boolean read;
        private Instant addedAt = Instant.now();

        private Builder(int number) {
            this.number = number;
        }

        public Builder id(long id) {
            this.id = id;
            return this;
        }

        public Builder seriesId(long seriesId) {
            this.seriesId = seriesId;
            return this;
        }

        public Builder number(int number) {
            this.number = number;
            return this;
        }

        /** @param title the volume title; {@code null} or blank means "no specific title" */
        public Builder title(String title) {
            this.title = Texts.isBlank(title) ? null : title.trim();
            return this;
        }

        /** @param isbn the ISBN-10 or ISBN-13; {@code null} or blank means "unknown" */
        public Builder isbn(String isbn) {
            this.isbn = Texts.isBlank(isbn) ? null : isbn.trim();
            return this;
        }

        /** @param coverUrl the cover address; {@code null} or blank means "no cover" */
        public Builder coverUrl(String coverUrl) {
            this.coverUrl = Texts.isBlank(coverUrl) ? null : coverUrl.trim();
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

        public Builder addedAt(Instant addedAt) {
            this.addedAt = Objects.requireNonNull(addedAt, "addedAt");
            return this;
        }

        /**
         * Creates the volume.
         *
         * @return the immutable volume
         * @throws IllegalArgumentException if the number is lower than {@value #FIRST_NUMBER}
         * @throws IllegalStateException if the volume is read without being owned
         */
        public Volume build() {
            if (number < FIRST_NUMBER) {
                throw new IllegalArgumentException("A volume number starts at " + FIRST_NUMBER);
            }
            if (read && !owned) {
                throw new IllegalStateException("A volume cannot be read without being owned");
            }
            return new Volume(this);
        }
    }
}
