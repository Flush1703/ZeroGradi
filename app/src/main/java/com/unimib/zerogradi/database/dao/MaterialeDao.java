package com.unimib.zerogradi.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.unimib.zerogradi.database.entities.MaterialeEntity;
import com.unimib.zerogradi.database.entities.MaterialeUtilizzatoEntity;
import java.util.List;

/**
 * DAO per Materiali e MaterialiUtilizzati
 */
@Dao
public interface MaterialeDao {

    // ---- CATALOGO MATERIALI ----

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertMateriale(MaterialeEntity materiale);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAllMateriali(List<MaterialeEntity> materiali);

    @Update
    void updateMateriale(MaterialeEntity materiale);

    @Delete
    void deleteMateriale(MaterialeEntity materiale);

    @Query("DELETE FROM materiali WHERE id = :id AND is_default = 0")
    void deleteCustomMateriale(long id);

    @Query("SELECT * FROM materiali ORDER BY ordine ASC, nome ASC")
    LiveData<List<MaterialeEntity>> getAllMateriali();

    @Query("SELECT * FROM materiali ORDER BY ordine ASC, nome ASC")
    List<MaterialeEntity> getAllmaterialiSync();

    @Query("SELECT * FROM materiali WHERE id = :id")
    MaterialeEntity getMaterialeById(long id);

    @Query("SELECT COUNT(*) FROM materiali")
    int countMateriali();

    // ---- MATERIALI UTILIZZATI IN INTERVENTO ----

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertMaterialeUtilizzato(MaterialeUtilizzatoEntity materialeUtilizzato);

    @Update
    void updateMaterialeUtilizzato(MaterialeUtilizzatoEntity materialeUtilizzato);

    @Delete
    void deleteMaterialeUtilizzato(MaterialeUtilizzatoEntity materialeUtilizzato);

    @Query("DELETE FROM materiali_utilizzati WHERE id = :id")
    void deleteMaterialeUtilizzatoById(long id);

    @Query("DELETE FROM materiali_utilizzati WHERE intervento_id = :interventoId")
    void deleteAllMaterialiByIntervento(long interventoId);

    @Query("SELECT * FROM materiali_utilizzati WHERE intervento_id = :interventoId")
    LiveData<List<MaterialeUtilizzatoEntity>> getMaterialiByIntervento(long interventoId);

    @Query("SELECT * FROM materiali_utilizzati WHERE intervento_id = :interventoId")
    List<MaterialeUtilizzatoEntity> getMaterialiByInterventoSync(long interventoId);
}