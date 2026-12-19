package fr.but.bibliotheque.domain.service;

import static fr.but.bibliotheque.domain.TestData.content;
import static fr.but.bibliotheque.domain.TestData.notOwned;
import static fr.but.bibliotheque.domain.TestData.owned;
import static fr.but.bibliotheque.domain.TestData.ownedVolumes;
import static fr.but.bibliotheque.domain.TestData.read;
import static fr.but.bibliotheque.domain.TestData.series;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import fr.but.bibliotheque.domain.model.ReadingState;
import fr.but.bibliotheque.domain.model.SeriesStatus;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.model.Volume;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import org.junit.Test;

public class SeriesProgressCalculatorTest {

    private static final double DELTA = 1e-9;

    private final SeriesProgressCalculator calculator = new SeriesProgressCalculator();

    @Test
    public void findMissingVolumes_withGap_returnsMissingNumber() {
        // Given
        List<Volume> volumes = ownedVolumes(1, 2, 4);
        // When
        List<Integer> missing = calculator.findMissingVolumes(volumes);
        // Then
        assertEquals(Collections.singletonList(3), missing);
    }

    @Test
    public void findMissingVolumes_withSeveralGaps_returnsAllInOrder() {
        List<Volume> volumes = ownedVolumes(7, 2, 5);

        List<Integer> missing = calculator.findMissingVolumes(volumes);

        assertEquals(Arrays.asList(1, 3, 4, 6), missing);
    }

    @Test
    public void findMissingVolumes_withoutGap_returnsEmptyList() {
        List<Integer> missing = calculator.findMissingVolumes(ownedVolumes(1, 2, 3));

        assertTrue(missing.isEmpty());
    }

    @Test
    public void findMissingVolumes_withRecordedButNotOwnedVolume_countsItAsMissing() {
        List<Volume> volumes = Arrays.asList(owned(1), notOwned(2), owned(3));

        assertEquals(Collections.singletonList(2), calculator.findMissingVolumes(volumes));
    }

    @Test
    public void findMissingVolumes_withNothingOwned_returnsEmptyList() {
        List<Volume> volumes = Arrays.asList(notOwned(1), notOwned(2));

        assertTrue(calculator.findMissingVolumes(volumes).isEmpty());
    }

    @Test
    public void findMissingVolumes_withNotOwnedVolumeAfterLastOwned_ignoresIt() {
        List<Volume> volumes = Arrays.asList(owned(1), owned(2), notOwned(3));

        assertTrue(calculator.findMissingVolumes(volumes).isEmpty());
    }

    @Test
    public void findLastOwnedNumber_returnsHighestOwnedNumber() {
        List<Volume> volumes = Arrays.asList(owned(3), owned(12), notOwned(13));

        assertEquals(OptionalInt.of(12), calculator.findLastOwnedNumber(volumes));
    }

    @Test
    public void findLastOwnedNumber_withEmptySeries_returnsEmpty() {
        assertFalse(calculator.findLastOwnedNumber(Collections.emptyList()).isPresent());
    }

    @Test
    public void findNextToRead_returnsLowestOwnedUnreadNumber() {
        List<Volume> volumes = Arrays.asList(read(1), owned(3), owned(2), notOwned(4));

        assertEquals(OptionalInt.of(2), calculator.findNextToRead(volumes));
    }

    @Test
    public void findNextToRead_withEverythingRead_returnsEmpty() {
        List<Volume> volumes = Arrays.asList(read(1), read(2), notOwned(3));

        assertFalse(calculator.findNextToRead(volumes).isPresent());
    }

    @Test
    public void findNextNumberToAdd_followsHighestRecordedVolume() {
        List<Volume> volumes = Arrays.asList(owned(1), notOwned(5));

        assertEquals(6, calculator.findNextNumberToAdd(volumes));
    }

    @Test
    public void findNextNumberToAdd_withEmptySeries_returnsFirstNumber() {
        assertEquals(Volume.FIRST_NUMBER, calculator.findNextNumberToAdd(Collections.emptyList()));
    }

    @Test
    public void computeProgress_withKnownTotal_returnsOwnedRatio() {
        OptionalDouble progress =
                calculator.computeProgress(series("Naruto", 4), ownedVolumes(1, 2));

        assertEquals(0.5, progress.getAsDouble(), DELTA);
    }

    @Test
    public void computeProgress_withUnknownTotal_returnsEmpty() {
        assertFalse(calculator.computeProgress(series("One Piece"), ownedVolumes(1)).isPresent());
    }

    @Test
    public void computeProgress_withMoreOwnedThanTotal_isCappedAtOne() {
        OptionalDouble progress = calculator.computeProgress(series("Naruto", 2),
                ownedVolumes(1, 2, 3));

        assertEquals(1.0, progress.getAsDouble(), DELTA);
    }

    @Test
    public void computeStatus_withUnknownTotal_isOngoing() {
        assertEquals(SeriesStatus.ONGOING,
                calculator.computeStatus(series("One Piece"), ownedVolumes(1, 2)));
    }

    @Test
    public void computeStatus_withMissingVolume_isFinished() {
        assertEquals(SeriesStatus.FINISHED,
                calculator.computeStatus(series("Naruto", 3), ownedVolumes(1, 3)));
    }

    @Test
    public void computeStatus_withEveryVolumeOwned_isComplete() {
        assertEquals(SeriesStatus.COMPLETE,
                calculator.computeStatus(series("Naruto", 3), ownedVolumes(1, 2, 3)));
    }

    @Test
    public void computeReadingState_coversEveryState() {
        assertEquals(ReadingState.NOT_STARTED, calculator.computeReadingState(ownedVolumes(1)));
        assertEquals(ReadingState.IN_PROGRESS,
                calculator.computeReadingState(Arrays.asList(read(1), owned(2))));
        assertEquals(ReadingState.READ,
                calculator.computeReadingState(Arrays.asList(read(1), read(2), notOwned(3))));
    }

    @Test
    public void summarize_computesEveryFigure() {
        // Given volumes 1 (read), 2 and 4 owned out of 5
        List<Volume> volumes = Arrays.asList(read(1), owned(2), owned(4));

        // When
        SeriesSummary summary = calculator.summarize(content(series("Naruto", 5), volumes));

        // Then
        assertEquals(3, summary.getOwnedCount());
        assertEquals(1, summary.getReadCount());
        assertEquals(OptionalInt.of(4), summary.getLastOwnedNumber());
        assertEquals(OptionalInt.of(2), summary.getNextToRead());
        assertEquals(Collections.singletonList(3), summary.getMissingNumbers());
        assertEquals(0.6, summary.getProgress().getAsDouble(), DELTA);
        assertEquals(SeriesStatus.FINISHED, summary.getStatus());
        assertEquals(ReadingState.IN_PROGRESS, summary.getReadingState());
    }

    @Test
    public void summarizeAll_keepsOrder() {
        List<SeriesSummary> summaries = calculator.summarizeAll(Arrays.asList(
                content(series("B"), ownedVolumes(1)), content(series("A"), ownedVolumes(1))));

        assertEquals("B", summaries.get(0).getSeries().getTitle());
        assertEquals("A", summaries.get(1).getSeries().getTitle());
    }
}
