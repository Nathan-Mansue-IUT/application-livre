package fr.but.bibliotheque.data.remote.dto;

import java.util.Optional;

/** Cover addresses of a Google Books entry. */
public class ImageLinks {

    private String thumbnail;
    private String smallThumbnail;

    /** @return the best available cover address */
    public Optional<String> getBestCover() {
        return Optional.ofNullable(thumbnail == null ? smallThumbnail : thumbnail);
    }
}
