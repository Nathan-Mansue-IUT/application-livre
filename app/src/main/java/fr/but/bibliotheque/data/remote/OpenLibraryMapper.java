package fr.but.bibliotheque.data.remote;

import fr.but.bibliotheque.data.remote.dto.openlibrary.OpenLibraryAuthor;
import fr.but.bibliotheque.data.remote.dto.openlibrary.OpenLibraryBook;
import fr.but.bibliotheque.data.remote.dto.openlibrary.OpenLibraryCover;
import fr.but.bibliotheque.domain.isbn.ParsedTitle;
import fr.but.bibliotheque.domain.isbn.VolumeTitleParser;
import fr.but.bibliotheque.domain.model.BookMetadata;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

/** Converts an Open Library answer into {@link BookMetadata}. */
public class OpenLibraryMapper {

    private static final String AUTHOR_SEPARATOR = ", ";
    private static final String SUBTITLE_SEPARATOR = " - ";

    private final VolumeTitleParser titleParser;

    /** @param titleParser splits catalogue titles into series and volume number */
    public OpenLibraryMapper(VolumeTitleParser titleParser) {
        this.titleParser = titleParser;
    }

    /**
     * Converts the first book of an answer that has a title.
     *
     * @param isbn the ISBN that was looked up
     * @param books the books returned by Open Library
     * @return the metadata, empty if no book has a title
     */
    public Optional<BookMetadata> toMetadata(String isbn, Collection<OpenLibraryBook> books) {
        return books.stream()
                .filter(book -> book.getTitle().isPresent())
                .findFirst()
                .map(book -> toMetadata(isbn, book));
    }

    private BookMetadata toMetadata(String isbn, OpenLibraryBook book) {
        String title = book.getTitle().orElse("");
        String fullTitle = book.getSubtitle()
                .map(subtitle -> title + SUBTITLE_SEPARATOR + subtitle)
                .orElse(title);
        ParsedTitle parsed = titleParser.parse(fullTitle);
        return BookMetadata.builder(isbn, fullTitle)
                .author(book.getAuthors().stream()
                        .map(OpenLibraryAuthor::getName)
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .collect(Collectors.joining(AUTHOR_SEPARATOR)))
                .coverUrl(book.getCover().flatMap(OpenLibraryCover::getBestCover).orElse(null))
                .seriesTitle(parsed.getSeriesTitle())
                .volumeNumber(parsed.getVolumeNumber())
                .build();
    }
}
