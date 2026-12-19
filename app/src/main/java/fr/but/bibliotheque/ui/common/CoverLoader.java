package fr.but.bibliotheque.ui.common;

import android.widget.ImageView;
import com.bumptech.glide.Glide;
import fr.but.bibliotheque.R;
import java.util.Optional;

/** Displays cover pictures, from the network or from the private storage. */
public final class CoverLoader {

    private CoverLoader() {
    }

    /**
     * Loads a cover, or the placeholder when there is none or when loading fails.
     *
     * @param target the view showing the cover
     * @param coverUrl the cover address
     */
    public static void load(ImageView target, Optional<String> coverUrl) {
        if (!coverUrl.isPresent()) {
            Glide.with(target).clear(target);
            target.setImageResource(R.drawable.ic_book_placeholder);
            return;
        }
        Glide.with(target)
                .load(coverUrl.get())
                .placeholder(R.drawable.ic_book_placeholder)
                .error(R.drawable.ic_book_placeholder)
                .centerCrop()
                .into(target);
    }
}
