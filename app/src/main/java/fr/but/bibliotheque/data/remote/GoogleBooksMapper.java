package fr.but.bibliotheque.data.remote;

import fr.but.bibliotheque.data.remote.dto.GoogleBookItem;
import fr.but.bibliotheque.data.remote.dto.ImageLinks;
import fr.but.bibliotheque.data.remote.dto.SeriesInfo;
import fr.but.bibliotheque.data.remote.dto.VolumeInfo;
import fr.but.bibliotheque.domain.isbn.ParsedTitle;
import fr.but.bibliotheque.domain.isbn.VolumeTitleParser;
import fr.but.bibliotheque.domain.model.BookMetadata;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/** Converts a Google Books answer into {@link BookMetadata}. */
public class GoogleBooksMapper {

    private static final String AUTHOR_SEPARATOR = ", ";
    private static final String INSECURE_SCHEME = "http://";
    private static final String SECURE_SCHEME = "https://";

    private final VolumeTitleParser titleParser;

    /** @param titleParser splits catalogue titles into series and volume number */
    public GoogleBooksMapper(VolumeTitleParser titleParser) {
        this.titleParser = titleParser;
    }

    /**
     * Converts the first usable book of an answer.
     *
     * @param isbn the ISBN that was looked up
     * @param items the books returned by Google Books
     * @return the metadata, empty if no book has a title
     */
    public Optional<BookMetadata> toMetadata(String isbn, List<GoogleBookItem> items) {
        for (GoogleBookItem item : items) {
            Optional<VolumeInfo> info = item.getVolumeInfo();
            if (info.isPresent() && info.get().getTitle().isPresent()) {
                return Optional.of(toMetadata(isbn, info.get()));
            }
        }
        return Optional.empty();
    }

    private BookMetadata toMetadata(String isbn, VolumeInfo info) {
        String title = fullTitle(info);
        ParsedTitle parsed = titleParser.parse(title);
        return BookMetadata.builder(isbn, title)
                .author(String.join(AUTHOR_SEPARATOR, info.getAuthors()))
                .coverUrl(info.getImageLinks().flatMap(ImageLinks::getBestCover)
                        .map(GoogleBooksMapper::secure).orElse(null))
                .seriesTitle(parsed.getSeriesTitle())
                .volumeNumber(findVolumeNumber(info, parsed))
                .build();
    }

    /** Mangas often carry the volume number in the subtitle ("One Piece", "Tome 12"). */
    private String fullTitle(VolumeInfo info) {
        String title = info.getTitle().orElse("");
        return info.getSubtitle().map(subtitle -> title + " - " + subtitle).orElse(title);
    }

    private OptionalInt findVolumeNumber(VolumeInfo info, ParsedTitle parsed) {
        if (parsed.getVolumeNumber().isPresent()) {
            return parsed.getVolumeNumber();
        }
        return info.getSeriesInfo()
                .flatMap(SeriesInfo::getBookDisplayNumber)
                .map(GoogleBooksMapper::parsePositiveInt)
                .orElse(OptionalInt.empty());
    }

    private static OptionalInt parsePositiveInt(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            return value > 0 ? OptionalInt.of(value) : OptionalInt.empty();
        } catch (NumberFormatException notANumber) {
            return OptionalInt.empty();
        }
    }

    /** Android blocks clear-text traffic: Google Books still returns http:// cover links. */
    private static String secure(String url) {
        return url.startsWith(INSECURE_SCHEME)
                ? SECURE_SCHEME + url.substring(INSECURE_SCHEME.length())
                : url;
    }
}
