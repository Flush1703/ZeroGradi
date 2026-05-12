package com.unimib.zerogradi.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.unimib.zerogradi.database.entities.LocaleEntity;
import java.util.List;

@Dao
public interface LocaleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(LocaleEntity locale);

    @Update
    void update(LocaleEntity locale);

    @Query("DELETE FROM locali WHERE id = :id")
    void deleteById(long id);

    @Query("SELECT * FROM locali ORDER BY nome ASC")
    LiveData<List<LocaleEntity>> getAllLocali();

    @Query("SELECT * FROM locali ORDER BY nome ASC")
    List<LocaleEntity> getAllLocaliSync();

    @Query("SELECT * FROM locali WHERE id = :id")
    LiveData<LocaleEntity> getLocaleById(long id);

    @Query("SELECT * FROM locali WHERE id = :id")
    LocaleEntity getLocaleByIdSync(long id);
}
