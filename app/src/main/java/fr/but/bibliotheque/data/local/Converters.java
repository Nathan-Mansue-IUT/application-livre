package fr.but.bibliotheque.data.local;

import androidx.room.TypeConverter;
import java.time.Instant;

/** Room converters for types SQLite does not store natively. */
public final class Converters {

    private Converters() {
    }

    @TypeConverter
    public static long toEpochMillis(Instant instant) {
        return instant.toEpochMilli();
    }

    @TypeConverter
    public static Instant fromEpochMillis(long epochMillis) {
        return Instant.ofEpochMilli(epochMillis);
    }
}
