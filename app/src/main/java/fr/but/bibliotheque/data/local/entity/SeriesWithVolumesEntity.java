package fr.but.bibliotheque.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Embedded;
import androidx.room.Relation;
import java.util.ArrayList;
import java.util.List;

/** A series row with its volume rows, loaded by Room in one transaction. */
public class SeriesWithVolumesEntity {

    @NonNull
    @Embedded
    private SeriesEntity series = new SeriesEntity();

    @NonNull
    @Relation(parentColumn = "id", entityColumn = "series_id")
    private List<VolumeEntity> volumes = new ArrayList<>();

    @NonNull
    public SeriesEntity getSeries() {
        return series;
    }

    public void setSeries(@NonNull SeriesEntity series) {
        this.series = series;
    }

    @NonNull
    public List<VolumeEntity> getVolumes() {
        return volumes;
    }

    public void setVolumes(@NonNull List<VolumeEntity> volumes) {
        this.volumes = volumes;
    }
}
