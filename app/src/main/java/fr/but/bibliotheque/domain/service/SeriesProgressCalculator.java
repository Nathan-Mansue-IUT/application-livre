package fr.but.bibliotheque.domain.service;

import fr.but.bibliotheque.domain.model.ReadingState;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesStatus;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.model.Volume;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Computes the progress of a series: owned, read and missing volumes.
 *
 * <p>This class is stateless and independent from Android so that it can be unit tested.
 */
public class SeriesProgressCalculator {

    private static final double FULL_PROGRESS = 1.0;

    /**
     * Finds the gaps of a collection: the numbers between 1 and the last owned volume that are
     * not owned (volumes 1, 2 and 4 owned: volume 3 is missing).
     *
     * @param volumes the volumes of one series
     * @return the missing numbers in ascending order, empty if nothing is owned
     */
    public List<Integer> findMissingVolumes(List<Volume> volumes) {
        OptionalInt lastOwned = findLastOwnedNumber(volumes);
        if (!lastOwned.isPresent()) {
            return Collections.emptyList();
        }
        Set<Integer> ownedNumbers = collectOwnedNumbers(volumes);
        List<Integer> missing = new ArrayList<>();
        for (int number = Volume.FIRST_NUMBER; number <= lastOwned.getAsInt(); number++) {
            if (!ownedNumbers.contains(number)) {
                missing.add(number);
            }
        }
        return Collections.unmodifiableList(missing);
    }

    /**
     * Finds the highest owned volume number.
     *
     * @param volumes the volumes of one series
     * @return the highest owned number, empty if nothing is owned
     */
    public OptionalInt findLastOwnedNumber(List<Volume> volumes) {
        return volumes.stream().filter(Volume::isOwned).mapToInt(Volume::getNumber).max();
    }

    /**
     * Finds the next volume to read: the lowest owned volume that has not been read.
     *
     * @param volumes the volumes of one series
     * @return the number to read next, empty if every owned volume has been read
     */
    public OptionalInt findNextToRead(List<Volume> volumes) {
        return volumes.stream()
                .filter(volume -> volume.isOwned() && !volume.isRead())
                .mapToInt(Volume::getNumber)
                .min();
    }

    /**
     * Proposes a number for a new volume: the one following the highest recorded volume.
     *
     * @param volumes the volumes of one series
     * @return the number to suggest, {@value Volume#FIRST_NUMBER} for an empty series
     */
    public int findNextNumberToAdd(List<Volume> volumes) {
        return volumes.stream()
                .mapToInt(Volume::getNumber)
                .max()
                .orElse(Volume.FIRST_NUMBER - 1) + 1;
    }

    /**
     * Computes the share of owned volumes.
     *
     * @param series the series, giving the total number of volumes
     * @param volumes its volumes
     * @return a value between 0 and 1, empty if the total is unknown
     */
    public OptionalDouble computeProgress(Series series, List<Volume> volumes) {
        OptionalInt total = series.getTotalVolumes();
        if (!total.isPresent()) {
            return OptionalDouble.empty();
        }
        double ratio = (double) countOwned(volumes) / total.getAsInt();
        return OptionalDouble.of(Math.min(ratio, FULL_PROGRESS));
    }

    /**
     * Determines whether the series is ongoing, finished or complete.
     *
     * @param series the series, giving the total number of volumes
     * @param volumes its volumes
     * @return the collection status
     */
    public SeriesStatus computeStatus(Series series, List<Volume> volumes) {
        OptionalInt total = series.getTotalVolumes();
        if (!total.isPresent()) {
            return SeriesStatus.ONGOING;
        }
        Set<Integer> ownedNumbers = collectOwnedNumbers(volumes);
        for (int number = Volume.FIRST_NUMBER; number <= total.getAsInt(); number++) {
            if (!ownedNumbers.contains(number)) {
                return SeriesStatus.FINISHED;
            }
        }
        return SeriesStatus.COMPLETE;
    }

    /**
     * Determines how far the reader is in the owned volumes.
     *
     * @param volumes the volumes of one series
     * @return the reading state
     */
    public ReadingState computeReadingState(List<Volume> volumes) {
        long readCount = countRead(volumes);
        if (readCount == 0) {
            return ReadingState.NOT_STARTED;
        }
        return readCount == countOwned(volumes) ? ReadingState.READ : ReadingState.IN_PROGRESS;
    }

    /**
     * Computes every progress figure of a series.
     *
     * @param content the series and its volumes
     * @return the summary
     */
    public SeriesSummary summarize(SeriesWithVolumes content) {
        Series series = content.getSeries();
        List<Volume> volumes = content.getVolumes();
        return SeriesSummary.builder(content)
                .ownedCount(countOwned(volumes))
                .readCount(countRead(volumes))
                .lastOwnedNumber(findLastOwnedNumber(volumes))
                .nextToRead(findNextToRead(volumes))
                .missingNumbers(findMissingVolumes(volumes))
                .progress(computeProgress(series, volumes))
                .status(computeStatus(series, volumes))
                .readingState(computeReadingState(volumes))
                .build();
    }

    /**
     * Summarizes several series at once.
     *
     * @param library the series and their volumes
     * @return one summary per series, in the same order
     */
    public List<SeriesSummary> summarizeAll(List<SeriesWithVolumes> library) {
        return library.stream().map(this::summarize).collect(Collectors.toList());
    }

    private int countOwned(List<Volume> volumes) {
        return (int) volumes.stream().filter(Volume::isOwned).count();
    }

    private int countRead(List<Volume> volumes) {
        return (int) volumes.stream().filter(Volume::isRead).count();
    }

    private Set<Integer> collectOwnedNumbers(List<Volume> volumes) {
        Set<Integer> numbers = new HashSet<>();
        for (Volume volume : volumes) {
            if (volume.isOwned()) {
                numbers.add(volume.getNumber());
            }
        }
        return numbers;
    }
}
