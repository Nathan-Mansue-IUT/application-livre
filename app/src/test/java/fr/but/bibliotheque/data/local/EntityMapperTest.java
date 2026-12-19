package fr.but.bibliotheque.data.local;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import fr.but.bibliotheque.data.local.entity.SeriesEntity;
import fr.but.bibliotheque.data.local.entity.VolumeEntity;
import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.Volume;
import java.time.Instant;
import java.util.OptionalInt;
import org.junit.Test;

public class EntityMapperTest {

    private static final Instant DATE = Instant.parse("2025-03-01T12:00:00Z");

    @Test
    public void series_roundTrip_keepsEveryValue() {
        Series series = Series.builder("Blacksad").id(3L).author("Juan Díaz Canales")
                .type(BookType.COMIC).totalVolumes(OptionalInt.of(7))
                .coverUrl("https://cover").createdAt(DATE).build();

        assertEquals(series, EntityMapper.toDomain(EntityMapper.toEntity(series)));
    }

    @Test
    public void series_withUnknownTotal_storesNull() {
        SeriesEntity entity = EntityMapper.toEntity(Series.builder("One Piece").build());

        assertNull(entity.getTotalVolumes());
        assertNull(entity.getCoverUrl());
    }

    @Test
    public void volume_roundTrip_keepsEveryValue() {
        Volume volume = Volume.builder(5).id(8L).seriesId(3L).title("Âmes perdues")
                .isbn("9782205051230").owned(true).read(true).addedAt(DATE).build();

        assertEquals(volume, EntityMapper.toDomain(EntityMapper.toEntity(volume)));
    }

    @Test
    public void volume_withInconsistentRow_isNotReadWithoutBeingOwned() {
        VolumeEntity entity = new VolumeEntity();
        entity.setNumber(1);
        entity.setOwned(false);
        entity.setRead(true);

        Volume volume = EntityMapper.toDomain(entity);

        assertFalse(volume.isRead());
    }
}
