package fr.but.bibliotheque.domain.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import fr.but.bibliotheque.domain.TestData;
import java.util.Arrays;
import java.util.Collections;
import java.util.OptionalInt;
import org.junit.Test;

public class SeriesTest {

    @Test(expected = IllegalArgumentException.class)
    public void build_withBlankTitle_throws() {
        Series.builder(" ").build();
    }

    @Test(expected = IllegalArgumentException.class)
    public void build_withZeroTotal_throws() {
        Series.builder("Naruto").totalVolumes(OptionalInt.of(0)).build();
    }

    @Test
    public void build_trimsTitle() {
        assertEquals("Naruto", Series.builder("  Naruto ").build().getTitle());
    }

    @Test
    public void toBuilder_copiesEveryValue() {
        Series series = TestData.series("Naruto", 72).toBuilder().coverUrl("http://c").build();

        assertEquals(series, series.toBuilder().build());
    }

    @Test
    public void findDisplayCover_withoutSeriesCover_usesFirstVolumeCover() {
        Volume first = Volume.builder(1).build();
        Volume second = Volume.builder(2).coverUrl("http://cover2").build();

        SeriesWithVolumes content = new SeriesWithVolumes(TestData.series("Naruto"),
                Arrays.asList(second, first));

        assertEquals("http://cover2", content.findDisplayCover().get());
        assertEquals(1, content.getVolumes().get(0).getNumber());
    }

    @Test
    public void findDisplayCover_withoutAnyCover_returnsEmpty() {
        SeriesWithVolumes content = new SeriesWithVolumes(TestData.series("Naruto"),
                Collections.emptyList());

        assertFalse(content.findDisplayCover().isPresent());
    }
}
