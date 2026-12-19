package fr.but.bibliotheque.data.remote.dto;

import java.util.Optional;

/** One book of a Google Books answer. */
public class GoogleBookItem {

    private VolumeInfo volumeInfo;

    public Optional<VolumeInfo> getVolumeInfo() {
        return Optional.ofNullable(volumeInfo);
    }
}
