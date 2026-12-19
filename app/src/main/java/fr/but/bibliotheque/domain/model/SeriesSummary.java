package fr.but.bibliotheque.domain.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalInt;

/**
 * Progress figures of a series, computed by
 * {@link fr.but.bibliotheque.domain.service.SeriesProgressCalculator}.
 */
public final class SeriesSummary {

    private final SeriesWithVolumes content;
    private final int ownedCount;
    private final int readCount;
    private final OptionalInt lastOwnedNumber;
    private final OptionalInt nextToRead;
    private final List<Integer> missingNumbers;
    private final OptionalDouble progress;
    private final SeriesStatus status;
    private final ReadingState readingState;

    private SeriesSummary(Builder builder) {
        this.content = builder.content;
        this.ownedCount = builder.ownedCount;
        this.readCount = builder.readCount;
        this.lastOwnedNumber = builder.lastOwnedNumber;
        this.nextToRead = builder.nextToRead;
        this.missingNumbers = Collections.unmodifiableList(builder.missingNumbers);
        this.progress = builder.progress;
        this.status = builder.status;
        this.readingState = builder.readingState;
    }

    /**
     * Starts building a summary.
     *
     * @param content the series and its volumes
     * @return a new builder
     */
    public static Builder builder(SeriesWithVolumes content) {
        return new Builder(content);
    }

    public SeriesWithVolumes getContent() {
        return content;
    }

    public Series getSeries() {
        return content.getSeries();
    }

    public List<Volume> getVolumes() {
        return content.getVolumes();
    }

    public int getOwnedCount() {
        return ownedCount;
    }

    public int getReadCount() {
        return readCount;
    }

    /** @return the highest owned volume number ("you are at volume 12") */
    public OptionalInt getLastOwnedNumber() {
        return lastOwnedNumber;
    }

    /** @return the lowest owned volume number not read yet */
    public OptionalInt getNextToRead() {
        return nextToRead;
    }

    /** @return the numbers between 1 and the last owned volume that are not owned */
    public List<Integer> getMissingNumbers() {
        return missingNumbers;
    }

    /** @return owned volumes divided by the total (0 to 1), empty if the total is unknown */
    public OptionalDouble getProgress() {
        return progress;
    }

    public SeriesStatus getStatus() {
        return status;
    }

    public ReadingState getReadingState() {
        return readingState;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SeriesSummary)) {
            return false;
        }
        SeriesSummary that = (SeriesSummary) other;
        return ownedCount == that.ownedCount
                && readCount == that.readCount
                && content.equals(that.content)
                && lastOwnedNumber.equals(that.lastOwnedNumber)
                && nextToRead.equals(that.nextToRead)
                && missingNumbers.equals(that.missingNumbers)
                && progress.equals(that.progress)
                && status == that.status
                && readingState == that.readingState;
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, ownedCount, readCount, lastOwnedNumber, nextToRead,
                missingNumbers, progress, status, readingState);
    }

    /** Builder of {@link SeriesSummary}. */
    public static final class Builder {

        private final SeriesWithVolumes content;
        private int ownedCount;
        private int readCount;
        private OptionalInt lastOwnedNumber = OptionalInt.empty();
        private OptionalInt nextToRead = OptionalInt.empty();
        private List<Integer> missingNumbers = Collections.emptyList();
        private OptionalDouble progress = OptionalDouble.empty();
        private SeriesStatus status = SeriesStatus.ONGOING;
        private ReadingState readingState = ReadingState.NOT_STARTED;

        private Builder(SeriesWithVolumes content) {
            this.content = Objects.requireNonNull(content, "content");
        }

        public Builder ownedCount(int ownedCount) {
            this.ownedCount = ownedCount;
            return this;
        }

        public Builder readCount(int readCount) {
            this.readCount = readCount;
            return this;
        }

        public Builder lastOwnedNumber(OptionalInt lastOwnedNumber) {
            this.lastOwnedNumber = lastOwnedNumber;
            return this;
        }

        public Builder nextToRead(OptionalInt nextToRead) {
            this.nextToRead = nextToRead;
            return this;
        }

        public Builder missingNumbers(List<Integer> missingNumbers) {
            this.missingNumbers = missingNumbers;
            return this;
        }

        public Builder progress(OptionalDouble progress) {
            this.progress = progress;
            return this;
        }

        public Builder status(SeriesStatus status) {
            this.status = status;
            return this;
        }

        public Builder readingState(ReadingState readingState) {
            this.readingState = readingState;
            return this;
        }

        public SeriesSummary build() {
            return new SeriesSummary(this);
        }
    }
}
