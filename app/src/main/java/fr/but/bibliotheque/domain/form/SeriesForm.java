package fr.but.bibliotheque.domain.form;

import fr.but.bibliotheque.domain.model.BookType;
import fr.but.bibliotheque.domain.util.Texts;
import java.util.Objects;

/** Raw values typed in the series form, before validation. */
public final class SeriesForm {

    private final String title;
    private final String author;
    private final BookType type;
    private final String totalText;

    private SeriesForm(Builder builder) {
        this.title = builder.title;
        this.author = builder.author;
        this.type = builder.type;
        this.totalText = builder.totalText;
    }

    /** @return a builder with empty fields */
    public static Builder builder() {
        return new Builder();
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public BookType getType() {
        return type;
    }

    /** @return the total typed by the user; empty means "ongoing series" */
    public String getTotalText() {
        return totalText;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SeriesForm)) {
            return false;
        }
        SeriesForm that = (SeriesForm) other;
        return title.equals(that.title)
                && author.equals(that.author)
                && type == that.type
                && totalText.equals(that.totalText);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, author, type, totalText);
    }

    /** Builder of {@link SeriesForm}; {@code null} texts are stored as empty strings. */
    public static final class Builder {

        private String title = "";
        private String author = "";
        private BookType type = BookType.OTHER;
        private String totalText = "";

        private Builder() {
        }

        public Builder title(String title) {
            this.title = Texts.trimToEmpty(title);
            return this;
        }

        public Builder author(String author) {
            this.author = Texts.trimToEmpty(author);
            return this;
        }

        public Builder type(BookType type) {
            this.type = Objects.requireNonNull(type, "type");
            return this;
        }

        public Builder totalText(String totalText) {
            this.totalText = Texts.trimToEmpty(totalText);
            return this;
        }

        public SeriesForm build() {
            return new SeriesForm(this);
        }
    }
}
