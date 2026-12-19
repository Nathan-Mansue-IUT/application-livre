package fr.but.bibliotheque.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import fr.but.bibliotheque.data.local.dao.SeriesDao;
import fr.but.bibliotheque.data.local.dao.VolumeDao;
import fr.but.bibliotheque.data.local.entity.SeriesEntity;
import fr.but.bibliotheque.data.local.entity.VolumeEntity;

/** Local SQLite database of the library, the only place where user data is stored. */
@Database(entities = {SeriesEntity.class, VolumeEntity.class}, version = 1, exportSchema = false)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "bibliotheque.db";

    public abstract SeriesDao seriesDao();

    public abstract VolumeDao volumeDao();

    /**
     * Opens the database stored on the device.
     *
     * @param context any context; the application context is kept
     * @return the database
     */
    public static AppDatabase create(Context context) {
        return Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class,
                DATABASE_NAME).build();
    }
}
