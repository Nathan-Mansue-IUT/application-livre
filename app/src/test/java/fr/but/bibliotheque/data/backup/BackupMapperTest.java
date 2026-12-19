package fr.but.bibliotheque.data.backup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import fr.but.bibliotheque.data.backup.dto.BackupSeries;
import fr.but.bibliotheque.data.backup.dto.BackupVolume;
import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.model.Volume;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;
import org.junit.Test;

public class BackupMapperTest {

    private static final Instant DATE = Instant.parse("2025-03-01T12:00:00Z");

    private final BackupMapper mapper = new BackupMapper();

    @Test
    public void exportThenImport_keepsEveryValue() throws InvalidBackupException {
        // Given
        Series series = Series.builder("Naruto").id(4L).author("Masashi Kishimoto")
                .type(BookType.MANGA).totalVolumes(OptionalInt.of(72)).createdAt(DATE).build();
        Volume first = Volume.builder(1).id(10L).seriesId(4L).isbn("9782871294146")
                .title("Naruto Uzumaki").owned(true).read(true).addedAt(DATE).build();
        Volume second = Volume.builder(2).id(11L).seriesId(4L).owned(false).addedAt(DATE)
                .build();

        // When
        BackupSeries backup = mapper.toBackup(new SeriesWithVolumes(series,
                Arrays.asList(first, second)));
        Series imported = mapper.toSeries(backup);
        List<Volume> volumes = mapper.toVolumes(backup, 99L);

        // Then: identifiers are new, every other value is kept
        assertEquals(series.toBuilder().id(Series.NO_ID).build(), imported);
        assertEquals(first.toBuilder().id(Volume.NO_ID).seriesId(99L).build(), volumes.get(0));
        assertEquals(second.toBuilder().id(Volume.NO_ID).seriesId(99L).build(), volumes.get(1));
    }

    @Test
    public void toSeries_withUnknownType_usesOther() throws InvalidBackupException {
        BackupSeries backup = new BackupSeries();
        backup.setTitle("Dune");
        backup.setType("POETRY");

        Series series = mapper.toSeries(backup);

        assertEquals(BookType.OTHER, series.getType());
        assertFalse(series.getTotalVolumes().isPresent());
    }

    @Test(expected = InvalidBackupException.class)
    public void toSeries_withoutTitle_throws() throws InvalidBackupException {
        mapper.toSeries(new BackupSeries());
    }

    @Test(expected = InvalidBackupException.class)
    public void toVolumes_withInvalidNumber_throws() throws InvalidBackupException {
        BackupSeries backup = new BackupSeries();
        backup.setTitle("Dune");
        backup.setVolumes(Collections.singletonList(new BackupVolume()));

        mapper.toVolumes(backup, 1L);
    }

    @Test
    public void toVolumes_withReadButNotOwnedVolume_dropsReadFlag()
            throws InvalidBackupException {
        BackupVolume volume = new BackupVolume();
        volume.setNumber(1);
        volume.setRead(true);
        BackupSeries backup = new BackupSeries();
        backup.setTitle("Dune");
        backup.setVolumes(Collections.singletonList(volume));

        Volume imported = mapper.toVolumes(backup, 1L).get(0);

        assertFalse(imported.isRead());
        assertFalse(imported.getTitle().isPresent());
    }
}
