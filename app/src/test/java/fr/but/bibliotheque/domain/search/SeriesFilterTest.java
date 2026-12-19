package fr.but.bibliotheque.domain.search;

import static fr.but.bibliotheque.domain.TestData.content;
import static fr.but.bibliotheque.domain.TestData.ownedVolumes;
import static fr.but.bibliotheque.domain.TestData.series;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.ReadingState;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesStatus;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.model.Volume;
import fr.but.bibliotheque.domain.service.SeriesProgressCalculator;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Test;

public class SeriesFilterTest {

    private final SeriesProgressCalculator calculator = new SeriesProgressCalculator();

    private SeriesSummary summary(Series series, List<Volume> volumes) {
        return calculator.summarize(content(series, volumes));
    }

    @Test
    public void none_acceptsEverySeries() {
        assertTrue(SeriesFilter.none().matches(summary(series("Naruto"), ownedVolumes(1))));
        assertFalse(SeriesFilter.none().hasActiveFilters());
    }

    @Test
    public void withQuery_matchesTitleIgnoringCaseAndAccents() {
        SeriesFilter filter = SeriesFilter.none().withQuery("ECOLE");

        assertTrue(filter.matches(summary(series("L'École des sorciers"), ownedVolumes(1))));
        assertFalse(filter.matches(summary(series("Naruto"), ownedVolumes(1))));
    }

    @Test
    public void withQuery_matchesAuthor() {
        Series series = series("Dune").toBuilder().author("Frank Herbert").build();

        assertTrue(SeriesFilter.none().withQuery("herbert").matches(summary(series,
                ownedVolumes(1))));
    }

    @Test
    public void withQuery_matchesVolumeTitle() {
        Volume volume = Volume.builder(1).title("À l'école des sorciers").build();

        SeriesSummary harryPotter = summary(series("Harry Potter"),
                Collections.singletonList(volume));

        assertTrue(SeriesFilter.none().withQuery("sorciers").matches(harryPotter));
    }

    @Test
    public void withType_keepsOnlyThatType() {
        Series novel = series("Dune").toBuilder().type(BookType.NOVEL).build();
        SeriesFilter filter = SeriesFilter.none().withType(Optional.of(BookType.MANGA));

        List<SeriesSummary> result = filter.apply(Arrays.asList(
                summary(novel, ownedVolumes(1)), summary(series("Naruto"), ownedVolumes(1))));

        assertEquals(1, result.size());
        assertEquals("Naruto", result.get(0).getSeries().getTitle());
        assertTrue(filter.hasActiveFilters());
    }

    @Test
    public void withStatusAndReadingState_combineCriteria() {
        SeriesFilter filter = SeriesFilter.none()
                .withStatus(Optional.of(SeriesStatus.COMPLETE))
                .withReadingState(Optional.of(ReadingState.NOT_STARTED));

        assertTrue(filter.matches(summary(series("Naruto", 2), ownedVolumes(1, 2))));
        assertFalse(filter.matches(summary(series("Naruto", 3), ownedVolumes(1, 2))));
    }

    @Test
    public void withEmptyCriterion_removesIt() {
        SeriesFilter filter = SeriesFilter.none()
                .withType(Optional.of(BookType.MANGA))
                .withType(Optional.empty());

        assertEquals(SeriesFilter.none(), filter);
    }
}
