package fr.but.bibliotheque.domain;

import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.model.Volume;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

/** Factory methods building test fixtures. */
public final class TestData {

    public static final Instant CREATED_AT = Instant.parse("2025-01-01T10:00:00Z");

    private TestData() {
    }

    public static Series series(String title) {
        return Series.builder(title).id(1L).type(BookType.MANGA).createdAt(CREATED_AT).build();
    }

    public static Series series(String title, int total) {
        return series(title).toBuilder().totalVolumes(OptionalInt.of(total)).build();
    }

    public static Volume owned(int number) {
        return Volume.builder(number).seriesId(1L).owned(true).addedAt(CREATED_AT).build();
    }

    public static Volume read(int number) {
        return owned(number).withRead(true);
    }

    public static Volume notOwned(int number) {
        return Volume.builder(number).seriesId(1L).owned(false).addedAt(CREATED_AT).build();
    }

    public static List<Volume> ownedVolumes(int... numbers) {
        List<Volume> volumes = new ArrayList<>();
        for (int number : numbers) {
            volumes.add(owned(number));
        }
        return volumes;
    }

    public static SeriesWithVolumes content(Series series, List<Volume> volumes) {
        return new SeriesWithVolumes(series, volumes);
    }
}
