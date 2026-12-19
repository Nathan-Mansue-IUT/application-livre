package fr.but.bibliotheque.data.local;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import fr.but.bibliotheque.data.local.entity.SeriesEntity;
import fr.but.bibliotheque.data.local.entity.SeriesWithVolumesEntity;
import fr.but.bibliotheque.data.local.entity.VolumeEntity;
import java.time.Instant;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Checks the integrity rules of the database on an in-memory instance. */
@RunWith(AndroidJUnit4.class)
public class LibraryDaoTest {

    private AppDatabase database;

    @Before
    public void createDatabase() {
        Context context = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase.class).build();
    }

    @After
    public void closeDatabase() {
        database.close();
    }

    private long insertSeries(String title) {
        SeriesEntity series = new SeriesEntity();
        series.setTitle(title);
        series.setCreatedAt(Instant.now());
        return database.seriesDao().insert(series);
    }

    private VolumeEntity volume(long seriesId, int number) {
        VolumeEntity volume = new VolumeEntity();
        volume.setSeriesId(seriesId);
        volume.setNumber(number);
        volume.setOwned(true);
        volume.setAddedAt(Instant.now());
        return volume;
    }

    @Test
    public void findWithVolumes_returnsSeriesAndItsVolumes() {
        long seriesId = insertSeries("Naruto");
        database.volumeDao().insert(volume(seriesId, 1));
        database.volumeDao().insert(volume(seriesId, 2));

        SeriesWithVolumesEntity loaded = database.seriesDao().findWithVolumes(seriesId);

        assertEquals("Naruto", loaded.getSeries().getTitle());
        assertEquals(2, loaded.getVolumes().size());
    }

    @Test(expected = SQLiteConstraintException.class)
    public void insert_sameNumberTwiceInSeries_isRefused() {
        long seriesId = insertSeries("Naruto");
        database.volumeDao().insert(volume(seriesId, 1));

        database.volumeDao().insert(volume(seriesId, 1));
    }

    @Test
    public void insert_sameNumberInTwoSeries_isAccepted() {
        database.volumeDao().insert(volume(insertSeries("Naruto"), 1));
        long otherSeries = insertSeries("Bleach");

        database.volumeDao().insert(volume(otherSeries, 1));

        assertEquals(1, database.seriesDao().findWithVolumes(otherSeries).getVolumes().size());
    }

    @Test
    public void deleteSeries_deletesItsVolumes() {
        long seriesId = insertSeries("Naruto");
        long volumeId = database.volumeDao().insert(volume(seriesId, 1));

        database.seriesDao().deleteById(seriesId);

        assertNull(database.volumeDao().findById(volumeId));
        assertNull(database.seriesDao().findWithVolumes(seriesId));
    }
}
