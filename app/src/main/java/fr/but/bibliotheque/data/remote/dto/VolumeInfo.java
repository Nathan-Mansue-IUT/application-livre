package fr.but.bibliotheque.data.remote.dto;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Descriptive part of a Google Books entry. */
public class VolumeInfo {

    private String title;
    private String subtitle;
    private List<String> authors;
    private ImageLinks imageLinks;
    private SeriesInfo seriesInfo;

    public Optional<String> getTitle() {
        return Optional.ofNullable(title);
    }

    public Optional<String> getSubtitle() {
        return Optional.ofNullable(subtitle);
    }

    public List<String> getAuthors() {
        return authors == null ? Collections.emptyList() : authors;
    }

    public Optional<ImageLinks> getImageLinks() {
        return Optional.ofNullable(imageLinks);
    }

    public Optional<SeriesInfo> getSeriesInfo() {
        return Optional.ofNullable(seriesInfo);
    }
}
