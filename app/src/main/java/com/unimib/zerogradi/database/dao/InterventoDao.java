package com.unimib.zerogradi.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.unimib.zerogradi.database.entities.InterventoConDettagli;
import com.unimib.zerogradi.database.entities.InterventoEntity;
import java.util.List;

@Dao
public interface InterventoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(InterventoEntity intervento);

    @Update
    void update(InterventoEntity intervento);

    @Delete
    void delete(InterventoEntity intervento);

    @Query("DELETE FROM interventi WHERE id = :id")
    void deleteById(long id);

    // Intervento per ID
    @Query("SELECT * FROM interventi WHERE id = :id")
    LiveData<InterventoEntity> getInterventoById(long id);

    @Query("SELECT * FROM interventi WHERE id = :id")
    InterventoEntity getInterventoByIdSync(long id);

    // Ultimi 10 per dashboard (con grossista + locale)
    @Query("SELECT i.*, g.nome_attivita AS grossista_nome, l.nome AS locale_nome " +
            "FROM interventi i " +
            "LEFT JOIN grossisti g ON i.grossista_id = g.id " +
            "LEFT JOIN locali l ON i.locale_id = l.id " +
            "ORDER BY i.data_intervento DESC LIMIT 10")
    LiveData<List<InterventoConDettagli>> getUltimiInterventi();

    // Conteggi
    @Query("SELECT COUNT(*) FROM interventi")
    LiveData<Integer> countInterventi();

    @Query("SELECT COUNT(*) FROM interventi WHERE stato = 'da_completare'")
    LiveData<Integer> countInterventiDaCompletare();

    // Sincroni per backup / PDF
    @Query("SELECT * FROM interventi ORDER BY data_intervento DESC")
    List<InterventoEntity> getAllInterventiSync();

    @Query("SELECT * FROM interventi WHERE grossista_id = :grossistaId " +
            "AND data_intervento BETWEEN :dataInizio AND :dataFine " +
            "ORDER BY data_intervento ASC")
    List<InterventoEntity> getInterventiMensiliSync(long grossistaId, long dataInizio, long dataFine);

    // Aggiornamenti puntuali
    @Query("UPDATE interventi SET pdf_path = :pdfPath WHERE id = :id")
    void updatePdfPath(long id, String pdfPath);

    @Query("UPDATE interventi SET firma_path = :firmaPath WHERE id = :id")
    void updateFirmaPath(long id, String firmaPath);

    @Query("UPDATE interventi SET stato = :stato WHERE id = :id")
    void updateStato(long id, String stato);

    // ---- Query con JOIN (grossista + locale) ----

    @Query("SELECT i.*, g.nome_attivita AS grossista_nome, l.nome AS locale_nome " +
            "FROM interventi i " +
            "LEFT JOIN grossisti g ON i.grossista_id = g.id " +
            "LEFT JOIN locali l ON i.locale_id = l.id " +
            "WHERE i.grossista_id = :grossistaId " +
            "ORDER BY i.data_intervento DESC")
    LiveData<List<InterventoConDettagli>> getInterventiByGrossistaConDettagli(long grossistaId);

    @Query("SELECT i.*, g.nome_attivita AS grossista_nome, l.nome AS locale_nome " +
            "FROM interventi i " +
            "LEFT JOIN grossisti g ON i.grossista_id = g.id " +
            "LEFT JOIN locali l ON i.locale_id = l.id " +
            "ORDER BY i.data_intervento DESC")
    LiveData<List<InterventoConDettagli>> getAllPerData();

    @Query("SELECT i.*, g.nome_attivita AS grossista_nome, l.nome AS locale_nome " +
            "FROM interventi i " +
            "LEFT JOIN grossisti g ON i.grossista_id = g.id " +
            "LEFT JOIN locali l ON i.locale_id = l.id " +
            "ORDER BY LOWER(g.nome_attivita) ASC, i.data_intervento DESC")
    LiveData<List<InterventoConDettagli>> getAllPerGrossista();

    @Query("SELECT i.*, g.nome_attivita AS grossista_nome, l.nome AS locale_nome " +
            "FROM interventi i " +
            "LEFT JOIN grossisti g ON i.grossista_id = g.id " +
            "LEFT JOIN locali l ON i.locale_id = l.id " +
            "ORDER BY LOWER(COALESCE(l.nome,'zzz')) ASC, i.data_intervento DESC")
    LiveData<List<InterventoConDettagli>> getAllPerLocale();

    @Query("SELECT i.*, g.nome_attivita AS grossista_nome, l.nome AS locale_nome " +
            "FROM interventi i " +
            "LEFT JOIN grossisti g ON i.grossista_id = g.id " +
            "LEFT JOIN locali l ON i.locale_id = l.id " +
            "WHERE i.tecnico LIKE '%'||:q||'%' OR i.descrizione LIKE '%'||:q||'%' " +
            "OR i.problema_riscontrato LIKE '%'||:q||'%' " +
            "OR g.nome_attivita LIKE '%'||:q||'%' OR l.nome LIKE '%'||:q||'%' " +
            "ORDER BY i.data_intervento DESC")
    LiveData<List<InterventoConDettagli>> searchPerData(String q);

    @Query("SELECT i.*, g.nome_attivita AS grossista_nome, l.nome AS locale_nome " +
            "FROM interventi i " +
            "LEFT JOIN grossisti g ON i.grossista_id = g.id " +
            "LEFT JOIN locali l ON i.locale_id = l.id " +
            "WHERE i.tecnico LIKE '%'||:q||'%' OR i.descrizione LIKE '%'||:q||'%' " +
            "OR i.problema_riscontrato LIKE '%'||:q||'%' " +
            "OR g.nome_attivita LIKE '%'||:q||'%' OR l.nome LIKE '%'||:q||'%' " +
            "ORDER BY LOWER(g.nome_attivita) ASC, i.data_intervento DESC")
    LiveData<List<InterventoConDettagli>> searchPerGrossista(String q);

    @Query("SELECT i.*, g.nome_attivita AS grossista_nome, l.nome AS locale_nome " +
            "FROM interventi i " +
            "LEFT JOIN grossisti g ON i.grossista_id = g.id " +
            "LEFT JOIN locali l ON i.locale_id = l.id " +
            "WHERE i.tecnico LIKE '%'||:q||'%' OR i.descrizione LIKE '%'||:q||'%' " +
            "OR i.problema_riscontrato LIKE '%'||:q||'%' " +
            "OR g.nome_attivita LIKE '%'||:q||'%' OR l.nome LIKE '%'||:q||'%' " +
            "ORDER BY LOWER(COALESCE(l.nome,'zzz')) ASC, i.data_intervento DESC")
    LiveData<List<InterventoConDettagli>> searchPerLocale(String q);

    // Filter by grossista + search
    @Query("SELECT i.*, g.nome_attivita AS grossista_nome, l.nome AS locale_nome " +
            "FROM interventi i " +
            "LEFT JOIN grossisti g ON i.grossista_id = g.id " +
            "LEFT JOIN locali l ON i.locale_id = l.id " +
            "WHERE i.grossista_id = :grossistaId " +
            "AND (i.tecnico LIKE '%'||:q||'%' OR i.descrizione LIKE '%'||:q||'%' " +
            "OR i.problema_riscontrato LIKE '%'||:q||'%' OR l.nome LIKE '%'||:q||'%') " +
            "ORDER BY i.data_intervento DESC")
    LiveData<List<InterventoConDettagli>> searchByGrossistaFiltered(long grossistaId, String q);

    // Filter by locale
    @Query("SELECT i.*, g.nome_attivita AS grossista_nome, l.nome AS locale_nome " +
            "FROM interventi i " +
            "LEFT JOIN grossisti g ON i.grossista_id = g.id " +
            "LEFT JOIN locali l ON i.locale_id = l.id " +
            "WHERE i.locale_id = :localeId " +
            "ORDER BY i.data_intervento DESC")
    LiveData<List<InterventoConDettagli>> getByLocaleFiltered(long localeId);

    // Filter by locale + search
    @Query("SELECT i.*, g.nome_attivita AS grossista_nome, l.nome AS locale_nome " +
            "FROM interventi i " +
            "LEFT JOIN grossisti g ON i.grossista_id = g.id " +
            "LEFT JOIN locali l ON i.locale_id = l.id " +
            "WHERE i.locale_id = :localeId " +
            "AND (i.tecnico LIKE '%'||:q||'%' OR i.descrizione LIKE '%'||:q||'%' " +
            "OR i.problema_riscontrato LIKE '%'||:q||'%' OR g.nome_attivita LIKE '%'||:q||'%') " +
            "ORDER BY i.data_intervento DESC")
    LiveData<List<InterventoConDettagli>> searchByLocaleFiltered(long localeId, String q);

    // Data range (per dashboard/statistiche)
    @Query("SELECT * FROM interventi WHERE data_intervento BETWEEN :dataInizio AND :dataFine " +
            "ORDER BY data_intervento DESC")
    LiveData<List<InterventoEntity>> getInterventiByDateRange(long dataInizio, long dataFine);
}
