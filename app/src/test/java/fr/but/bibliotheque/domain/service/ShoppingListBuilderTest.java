package fr.but.bibliotheque.domain.service;

import static fr.but.bibliotheque.domain.TestData.content;
import static fr.but.bibliotheque.domain.TestData.notOwned;
import static fr.but.bibliotheque.domain.TestData.ownedVolumes;
import static fr.but.bibliotheque.domain.TestData.series;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.model.ShoppingItem;
import fr.but.bibliotheque.domain.model.ShoppingReason;
import fr.but.bibliotheque.domain.model.Volume;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class ShoppingListBuilderTest {

    private final SeriesProgressCalculator calculator = new SeriesProgressCalculator();
    private final ShoppingListBuilder builder = new ShoppingListBuilder();

    private SeriesSummary summary(Series series, List<Volume> volumes) {
        return calculator.summarize(content(series, volumes));
    }

    @Test
    public void build_withGapInOngoingSeries_listsMissingThenNextVolume() {
        Series onePiece = series("One Piece");

        List<ShoppingItem> items = builder.build(
                Collections.singletonList(summary(onePiece, ownedVolumes(1, 3))));

        assertEquals(Arrays.asList(
                new ShoppingItem(onePiece, 2, ShoppingReason.MISSING),
                new ShoppingItem(onePiece, 4, ShoppingReason.NEXT)), items);
    }

    @Test
    public void build_withCompleteSeries_listsNothing() {
        List<ShoppingItem> items = builder.build(
                Collections.singletonList(summary(series("Naruto", 2), ownedVolumes(1, 2))));

        assertTrue(items.isEmpty());
    }

    @Test
    public void build_withSeriesNotStarted_listsNothing() {
        List<ShoppingItem> items = builder.build(Collections.singletonList(
                summary(series("Bleach"), Collections.singletonList(notOwned(1)))));

        assertTrue(items.isEmpty());
    }

    @Test
    public void build_sortsSeriesByTitleIgnoringCase() {
        Series zelda = series("zelda");
        Series akira = series("Akira");

        List<ShoppingItem> items = builder.build(Arrays.asList(
                summary(zelda, ownedVolumes(1)), summary(akira, ownedVolumes(1))));

        assertEquals("Akira", items.get(0).getSeries().getTitle());
        assertEquals("zelda", items.get(1).getSeries().getTitle());
    }
}
