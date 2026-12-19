package fr.but.bibliotheque.data.local;

import fr.but.bibliotheque.data.local.entity.SeriesEntity;
import fr.but.bibliotheque.data.local.entity.SeriesWithVolumesEntity;
import fr.but.bibliotheque.data.local.entity.VolumeEntity;
import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.model.SeriesWithVolumes;
import fr.but.bibliotheque.domain.model.Volume;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.Collectors;

/** Converts database rows into domain objects and back. */
public final class EntityMapper {

    private EntityMapper() {
    }

    public static Series toDomain(SeriesEntity entity) {
        Integer total = entity.getTotalVolumes();
        return Series.builder(entity.getTitle())
                .id(entity.getId())
                .author(entity.getAuthor())
                .type(entity.getType())
                .totalVolumes(total == null ? OptionalInt.empty() : OptionalInt.of(total))
                .coverUrl(entity.getCoverUrl())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public static SeriesEntity toEntity(Series series) {
        SeriesEntity entity = new SeriesEntity();
        entity.setId(series.getId());
        entity.setTitle(series.getTitle());
        entity.setAuthor(series.getAuthor());
        entity.setType(series.getType());
        OptionalInt total = series.getTotalVolumes();
        entity.setTotalVolumes(total.isPresent() ? total.getAsInt() : null);
        entity.setCoverUrl(series.getCoverUrl().orElse(null));
        entity.setCreatedAt(series.getCreatedAt());
        return entity;
    }

    public static Volume toDomain(VolumeEntity entity) {
        return Volume.builder(entity.getNumber())
                .id(entity.getId())
                .seriesId(entity.getSeriesId())
                .title(entity.getTitle())
                .isbn(entity.getIsbn())
                .coverUrl(entity.getCoverUrl())
                .owned(entity.isOwned())
                .read(entity.isOwned() && entity.isRead())
                .addedAt(entity.getAddedAt())
                .build();
    }

    public static VolumeEntity toEntity(Volume volume) {
        VolumeEntity entity = new VolumeEntity();
        entity.setId(volume.getId());
        entity.setSeriesId(volume.getSeriesId());
        entity.setNumber(volume.getNumber());
        entity.setTitle(volume.getTitle().orElse(null));
        entity.setIsbn(volume.getIsbn().orElse(null));
        entity.setCoverUrl(volume.getCoverUrl().orElse(null));
        entity.setOwned(volume.isOwned());
        entity.setRead(volume.isRead());
        entity.setAddedAt(volume.getAddedAt());
        return entity;
    }

    public static SeriesWithVolumes toDomain(SeriesWithVolumesEntity entity) {
        List<Volume> volumes = entity.getVolumes().stream()
                .map(EntityMapper::toDomain)
                .collect(Collectors.toList());
        return new SeriesWithVolumes(toDomain(entity.getSeries()), volumes);
    }

    public static List<SeriesWithVolumes> toDomainList(List<SeriesWithVolumesEntity> entities) {
        return entities.stream().map(EntityMapper::toDomain).collect(Collectors.toList());
    }
}
