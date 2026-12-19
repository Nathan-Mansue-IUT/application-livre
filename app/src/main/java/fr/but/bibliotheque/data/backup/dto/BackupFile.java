package fr.but.bibliotheque.data.backup.dto;

import java.util.ArrayList;
import java.util.List;

/** Root of the JSON export file. */
public class BackupFile {

    /** Version of the file format, increased when the format changes. */
    public static final int CURRENT_FORMAT_VERSION = 1;

    private int formatVersion = CURRENT_FORMAT_VERSION;
    private List<BackupSeries> series = new ArrayList<>();

    public int getFormatVersion() {
        return formatVersion;
    }

    public List<BackupSeries> getSeries() {
        return series == null ? new ArrayList<>() : series;
    }

    public void setSeries(List<BackupSeries> series) {
        this.series = series;
    }
}
