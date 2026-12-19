package fr.but.bibliotheque.domain.service;

import fr.but.bibliotheque.domain.model.Series;
import fr.but.bibliotheque.domain.util.Texts;
import java.util.Collection;
import java.util.Optional;

/** Finds an existing series with the same title, ignoring case (requirement F13). */
public class SeriesMatcher {

    /**
     * Looks for a series by title.
     *
     * @param candidates the existing series
     * @param title the title typed by the user
     * @return the first series with the same title ignoring case and surrounding spaces
     */
    public Optional<Series> findByTitle(Collection<Series> candidates, String title) {
        if (Texts.isBlank(title)) {
            return Optional.empty();
        }
        String key = Texts.caseInsensitiveKey(title);
        return candidates.stream()
                .filter(series -> Texts.caseInsensitiveKey(series.getTitle()).equals(key))
                .findFirst();
    }
}
