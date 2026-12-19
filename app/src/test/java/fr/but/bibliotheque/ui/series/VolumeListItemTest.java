package fr.but.bibliotheque.ui.series;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import fr.but.bibliotheque.domain.TestData;
import fr.but.bibliotheque.domain.model.SeriesSummary;
import fr.but.bibliotheque.domain.service.SeriesProgressCalculator;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class VolumeListItemTest {

    @Test
    public void fromSummary_insertsPlaceholdersForMissingNumbers() {
        // Given volumes 1 and 4 owned, volume 3 recorded but not owned
        SeriesSummary summary = new SeriesProgressCalculator().summarize(TestData.content(
                TestData.series("Naruto"),
                Arrays.asList(TestData.owned(4), TestData.notOwned(3), TestData.owned(1))));

        // When
        List<VolumeListItem> items = VolumeListItem.fromSummary(summary);

        // Then: 1, 2 (placeholder), 3 (recorded, missing), 4
        assertEquals(4, items.size());
        assertFalse(items.get(0).isMissing());
        assertTrue(items.get(1).isMissing());
        assertFalse(items.get(1).getVolume().isPresent());
        assertTrue(items.get(2).isMissing());
        assertTrue(items.get(2).getVolume().isPresent());
        assertEquals(4, items.get(3).getNumber());
        assertFalse(items.get(3).isMissing());
    }
}
