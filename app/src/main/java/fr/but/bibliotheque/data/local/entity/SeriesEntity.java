package fr.but.bibliotheque.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import fr.but.bibliotheque.domain.model.BookType;
import java.time.Instant;

/** Database row of the {@code series} table. */
@Entity(tableName = "series")
public class SeriesEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "title")
    private String title = "";

    @NonNull
    @ColumnInfo(name = "author")
    private String author = "";

    @NonNull
    @ColumnInfo(name = "type")
    private BookType type = BookType.OTHER;

    @Nullable
    @ColumnInfo(name = "total_volumes")
    private Integer totalVolumes;

    @Nullable
    @ColumnInfo(name = "cover_url")
    private String coverUrl;

    @NonNull
    @ColumnInfo(name = "created_at")
    private Instant createdAt = Instant.EPOCH;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    @NonNull
    public String getAuthor() {
        return author;
    }

    public void setAuthor(@NonNull String author) {
        this.author = author;
    }

    @NonNull
    public BookType getType() {
        return type;
    }

    public void setType(@NonNull BookType type) {
        this.type = type;
    }

    @Nullable
    public Integer getTotalVolumes() {
        return totalVolumes;
    }

    public void setTotalVolumes(@Nullable Integer totalVolumes) {
        this.totalVolumes = totalVolumes;
    }

    @Nullable
    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(@Nullable String coverUrl) {
        this.coverUrl = coverUrl;
    }

    @NonNull
    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(@NonNull Instant createdAt) {
        this.createdAt = createdAt;
    }
}
