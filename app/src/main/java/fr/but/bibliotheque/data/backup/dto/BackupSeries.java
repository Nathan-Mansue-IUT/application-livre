package fr.but.bibliotheque.data.backup.dto;

import java.util.ArrayList;
import java.util.List;

/** A series as written in the JSON export file. */
public class BackupSeries {

    private String title;
    private String author;
    private String type;
    private Integer totalVolumes;
    private String coverUrl;
    private long createdAt;
    private List<BackupVolume> volumes = new ArrayList<>();

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getTotalVolumes() {
        return totalVolumes;
    }

    public void setTotalVolumes(Integer totalVolumes) {
        this.totalVolumes = totalVolumes;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public List<BackupVolume> getVolumes() {
        return volumes == null ? new ArrayList<>() : volumes;
    }

    public void setVolumes(List<BackupVolume> volumes) {
        this.volumes = volumes;
    }
}
