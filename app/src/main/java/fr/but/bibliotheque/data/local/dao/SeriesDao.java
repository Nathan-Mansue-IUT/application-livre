package fr.but.bibliotheque.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import fr.but.bibliotheque.data.local.entity.SeriesEntity;
import fr.but.bibliotheque.data.local.entity.SeriesWithVolumesEntity;
import java.util.List;

/** Access to the {@code series} table. */
@Dao
public interface SeriesDao {

    @Transaction
    @Query("SELECT * FROM series ORDER BY title COLLATE NOCASE")
    LiveData<List<SeriesWithVolumesEntity>> observeAllWithVolumes();

    @Transaction
    @Query("SELECT * FROM series WHERE id = :seriesId")
    LiveData<SeriesWithVolumesEntity> observeWithVolumes(long seriesId);

    @Transaction
    @Query("SELECT * FROM series ORDER BY title COLLATE NOCASE")
    List<SeriesWithVolumesEntity> findAllWithVolumes();

    @Transaction
    @Query("SELECT * FROM series WHERE id = :seriesId")
    SeriesWithVolumesEntity findWithVolumes(long seriesId);

    @Insert
    long insert(SeriesEntity series);

    @Update
    int update(SeriesEntity series);

    @Query("DELETE FROM series WHERE id = :seriesId")
    int deleteById(long seriesId);

    @Query("DELETE FROM series")
    int deleteAll();
}
