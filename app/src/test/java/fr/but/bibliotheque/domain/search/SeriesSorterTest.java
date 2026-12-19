package fr.but.bibliotheque.domain.search;

import static fr.but.bibliotheque.domain.TestData.content;
import static fr.but.bibliotheque.domain.TestData.ownedVolumes;
import static fr.but.bibliotheque.domain.TestData.series;
import static org.junit.Assert.assertEquals;

import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.service.SeriesProgressCalculator;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.Test;

public class SeriesSorterTest {

    private final SeriesProgressCalculator calculator = new SeriesProgressCalculator();
    private final SeriesSorter sorter = new SeriesSorter();

    private SeriesSummary summary(Series series, int... owned) {
        return calculator.summarize(content(series, ownedVolumes(owned)));
    }

    private static List<String> titles(List<SeriesSummary> summaries) {
        return summaries.stream().map(s -> s.getSeries().getTitle()).collect(Collectors.toList());
    }

    @Test
    public void sort_byName_isAlphabeticalIgnoringCaseAndAccents() {
        List<SeriesSummary> sorted = sorter.sort(Arrays.asList(
                summary(series("naruto"), 1), summary(series("Éclat"), 1),
                summary(series("Akira"), 1)), SeriesSortOrder.NAME);

        assertEquals(Arrays.asList("Akira", "Éclat", "naruto"), titles(sorted));
    }

    @Test
    public void sort_byCreatedAt_putsNewestFirst() {
        Series old = series("Old").toBuilder().createdAt(Instant.parse("2020-01-01T00:00:00Z"))
                .build();
        Series recent = series("Recent").toBuilder()
                .createdAt(Instant.parse("2024-01-01T00:00:00Z")).build();

        List<SeriesSummary> sorted = sorter.sort(Arrays.asList(summary(old, 1),
                summary(recent, 1)), SeriesSortOrder.CREATED_AT);

        assertEquals(Arrays.asList("Recent", "Old"), titles(sorted));
    }

    @Test
    public void sort_byProgress_putsHighestFirstAndUnknownLast() {
        List<SeriesSummary> sorted = sorter.sort(Arrays.asList(
                summary(series("Unknown"), 1),
                summary(series("Half", 4), 1, 2),
                summary(series("Full", 2), 1, 2)), SeriesSortOrder.PROGRESS);

        assertEquals(Arrays.asList("Full", "Half", "Unknown"), titles(sorted));
    }
}
