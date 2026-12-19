package fr.but.bibliotheque.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import java.time.Instant;

/**
 * Database row of the {@code volumes} table. The pair (series_id, number) is unique and deleting
 * a series deletes its volumes.
 */
@Entity(
        tableName = "volumes",
        foreignKeys = @ForeignKey(
                entity = SeriesEntity.class,
                parentColumns = "id",
                childColumns = "series_id",
                onDelete = ForeignKey.CASCADE),
        indices = {
            @Index(value = {"series_id", "number"}, unique = true),
            @Index(value = "isbn")
        })
public class VolumeEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "series_id")
    private long seriesId;

    @ColumnInfo(name = "number")
    private int number;

    @Nullable
    @ColumnInfo(name = "title")
    private String title;

    @Nullable
    @ColumnInfo(name = "isbn")
    private String isbn;

    @Nullable
    @ColumnInfo(name = "cover_url")
    private String coverUrl;

    @ColumnInfo(name = "owned")
    private boolean owned;

    @ColumnInfo(name = "read")
    private boolean read;

    @NonNull
    @ColumnInfo(name = "added_at")
    private Instant addedAt = Instant.EPOCH;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getSeriesId() {
        return seriesId;
    }

    public void setSeriesId(long seriesId) {
        this.seriesId = seriesId;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    @Nullable
    public String getTitle() {
        return title;
    }

    public void setTitle(@Nullable String title) {
        this.title = title;
    }

    @Nullable
    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(@Nullable String isbn) {
        this.isbn = isbn;
    }

    @Nullable
    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(@Nullable String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public boolean isOwned() {
        return owned;
    }

    public void setOwned(boolean owned) {
        this.owned = owned;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    @NonNull
    public Instant getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(@NonNull Instant addedAt) {
        this.addedAt = addedAt;
    }
}
