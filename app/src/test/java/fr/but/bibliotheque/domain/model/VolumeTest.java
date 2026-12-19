package fr.but.bibliotheque.domain.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import fr.but.bibliotheque.domain.TestData;
import org.junit.Test;

public class VolumeTest {

    @Test(expected = IllegalStateException.class)
    public void withRead_onVolumeNotOwned_throws() {
        TestData.notOwned(1).withRead(true);
    }

    @Test
    public void withOwnedFalse_onReadVolume_alsoUnmarksRead() {
        Volume volume = TestData.read(1).withOwned(false);

        assertFalse(volume.isOwned());
        assertFalse(volume.isRead());
    }

    @Test
    public void withOwnedTrue_keepsReadState() {
        Volume volume = TestData.read(1).withOwned(true);

        assertTrue(volume.isRead());
    }

    @Test(expected = IllegalArgumentException.class)
    public void build_withNumberZero_throws() {
        Volume.builder(0).build();
    }

    @Test
    public void build_withBlankTexts_storesNothing() {
        Volume volume = Volume.builder(1).title("  ").isbn("").coverUrl(null).build();

        assertFalse(volume.getTitle().isPresent());
        assertFalse(volume.getIsbn().isPresent());
        assertFalse(volume.getCoverUrl().isPresent());
    }

    @Test
    public void withSeriesId_movesVolume() {
        assertEquals(42L, TestData.owned(1).withSeriesId(42L).getSeriesId());
    }

    @Test
    public void equals_comparesValues() {
        assertEquals(TestData.owned(3), TestData.owned(3));
        assertEquals(TestData.owned(3).hashCode(), TestData.owned(3).hashCode());
    }
}
