package com.unimib.zerogradi.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.unimib.zerogradi.database.entities.GrossistaEntity;
import java.util.List;

/**
 * DAO per le operazioni CRUD sui Grossisti
 */
@Dao
public interface GrossistaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(GrossistaEntity grossista);

    @Update
    void update(GrossistaEntity grossista);

    @Delete
    void delete(GrossistaEntity grossista);

    @Query("DELETE FROM grossisti WHERE id = :id")
    void deleteById(long id);

    // Tutti i grossisti ordinati per nome
    @Query("SELECT * FROM grossisti ORDER BY nome_attivita ASC")
    LiveData<List<GrossistaEntity>> getAllGrossisti();

    // Grossista per ID
    @Query("SELECT * FROM grossisti WHERE id = :id")
    LiveData<GrossistaEntity> getGrossistaById(long id);

    // Sincrono per operazioni in background
    @Query("SELECT * FROM grossisti WHERE id = :id")
    GrossistaEntity getGrossistaByIdSync(long id);

    // Ricerca per nome, ragione sociale, città, referente
    @Query("SELECT * FROM grossisti WHERE " +
            "nome_attivita LIKE '%' || :query || '%' OR " +
            "ragione_sociale LIKE '%' || :query || '%' OR " +
            "citta LIKE '%' || :query || '%' OR " +
            "referente LIKE '%' || :query || '%' " +
            "ORDER BY nome_attivita ASC")
    LiveData<List<GrossistaEntity>> searchGrossisti(String query);

    // Conteggio totale grossisti
    @Query("SELECT COUNT(*) FROM grossisti")
    LiveData<Integer> countGrossisti();

    // Lista tutti (sincrona, per backup)
    @Query("SELECT * FROM grossisti ORDER BY nome_attivita ASC")
    List<GrossistaEntity> getAllGrossistaSync();
}