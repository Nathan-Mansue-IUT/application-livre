package fr.but.bibliotheque.data.backup;

import fr.but.bibliotheque.data.backup.dto.BackupSeries;
import fr.but.bibliotheque.data.backup.dto.BackupVolume;
import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.model.Volume;
import java.time.Instant;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.Collectors;

/** Converts the library to and from the JSON export format. */
public class BackupMapper {

    /**
     * Converts a series for export.
     *
     * @param content the series and its volumes
     * @return the exported series
     */
    public BackupSeries toBackup(SeriesWithVolumes content) {
        Series series = content.getSeries();
        BackupSeries backup = new BackupSeries();
        backup.setTitle(series.getTitle());
        backup.setAuthor(series.getAuthor());
        backup.setType(series.getType().name());
        OptionalInt total = series.getTotalVolumes();
        backup.setTotalVolumes(total.isPresent() ? total.getAsInt() : null);
        backup.setCoverUrl(series.getCoverUrl().orElse(null));
        backup.setCreatedAt(series.getCreatedAt().toEpochMilli());
        backup.setVolumes(content.getVolumes().stream().map(this::toBackup)
                .collect(Collectors.toList()));
        return backup;
    }

    private BackupVolume toBackup(Volume volume) {
        BackupVolume backup = new BackupVolume();
        backup.setNumber(volume.getNumber());
        backup.setTitle(volume.getTitle().orElse(null));
        backup.setIsbn(volume.getIsbn().orElse(null));
        backup.setCoverUrl(volume.getCoverUrl().orElse(null));
        backup.setOwned(volume.isOwned());
        backup.setRead(volume.isRead());
        backup.setAddedAt(volume.getAddedAt().toEpochMilli());
        return backup;
    }

    /**
     * Reads an exported series.
     *
     * @param backup the exported series
     * @return the series, without identifier
     * @throws InvalidBackupException if a mandatory value is missing or wrong
     */
    public Series toSeries(BackupSeries backup) throws InvalidBackupException {
        try {
            Integer total = backup.getTotalVolumes();
            return Series.builder(backup.getTitle())
                    .author(backup.getAuthor())
                    .type(parseType(backup.getType()))
                    .totalVolumes(total == null ? OptionalInt.empty() : OptionalInt.of(total))
                    .coverUrl(backup.getCoverUrl())
                    .createdAt(Instant.ofEpochMilli(backup.getCreatedAt()))
                    .build();
        } catch (IllegalArgumentException invalidValue) {
            throw new InvalidBackupException("Invalid series " + backup.getTitle(), invalidValue);
        }
    }

    /**
     * Reads the volumes of an exported series.
     *
     * @param backup the exported series
     * @param seriesId the identifier of the series once imported
     * @return the volumes, without identifier
     * @throws InvalidBackupException if a volume has a wrong number
     */
    public List<Volume> toVolumes(BackupSeries backup, long seriesId)
            throws InvalidBackupException {
        try {
            return backup.getVolumes().stream()
                    .map(volume -> toVolume(volume, seriesId))
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException | IllegalStateException invalidValue) {
            throw new InvalidBackupException("Invalid volume in " + backup.getTitle(),
                    invalidValue);
        }
    }

    private Volume toVolume(BackupVolume backup, long seriesId) {
        return Volume.builder(backup.getNumber())
                .seriesId(seriesId)
                .title(backup.getTitle())
                .isbn(backup.getIsbn())
                .coverUrl(backup.getCoverUrl())
                .owned(backup.isOwned())
                .read(backup.isOwned() && backup.isRead())
                .addedAt(Instant.ofEpochMilli(backup.getAddedAt()))
                .build();
    }

    private BookType parseType(String type) {
        if (type == null) {
            return BookType.OTHER;
        }
        try {
            return BookType.valueOf(type);
        } catch (IllegalArgumentException unknownType) {
            return BookType.OTHER;
        }
    }
}
