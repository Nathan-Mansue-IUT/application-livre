package fr.but.bibliotheque.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import fr.but.bibliotheque.data.local.entity.VolumeEntity;
import java.util.List;

/** Access to the {@code volumes} table. */
@Dao
public interface VolumeDao {

    @Query("SELECT * FROM volumes WHERE id = :volumeId")
    VolumeEntity findById(long volumeId);

    @Insert
    long insert(VolumeEntity volume);

    @Insert
    void insertAll(List<VolumeEntity> volumes);

    @Update
    int update(VolumeEntity volume);

    @Query("DELETE FROM volumes WHERE id = :volumeId")
    int deleteById(long volumeId);
}
