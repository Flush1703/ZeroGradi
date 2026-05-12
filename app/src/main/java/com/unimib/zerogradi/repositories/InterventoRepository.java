package com.unimib.zerogradi.repositories;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.unimib.zerogradi.database.AppDatabase;
import com.unimib.zerogradi.database.dao.InterventoDao;
import com.unimib.zerogradi.database.dao.MaterialeDao;
import com.unimib.zerogradi.database.entities.InterventoConDettagli;
import com.unimib.zerogradi.database.entities.InterventoEntity;
import com.unimib.zerogradi.database.entities.MaterialeUtilizzatoEntity;
import java.util.List;

public class InterventoRepository {

    private final InterventoDao interventoDao;
    private final MaterialeDao materialeDao;

    public InterventoRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        interventoDao = db.interventoDao();
        materialeDao = db.materialeDao();
    }

    // ---- INTERVENTI CON DETTAGLI (JOIN) ----

    public LiveData<List<InterventoConDettagli>> getInterventiByGrossistaConDettagli(long grossistaId) {
        return interventoDao.getInterventiByGrossistaConDettagli(grossistaId);
    }

    public LiveData<List<InterventoConDettagli>> getAllPerData() {
        return interventoDao.getAllPerData();
    }

    public LiveData<List<InterventoConDettagli>> getAllPerGrossista() {
        return interventoDao.getAllPerGrossista();
    }

    public LiveData<List<InterventoConDettagli>> getAllPerLocale() {
        return interventoDao.getAllPerLocale();
    }

    public LiveData<List<InterventoConDettagli>> searchPerData(String q) {
        return interventoDao.searchPerData(q);
    }

    public LiveData<List<InterventoConDettagli>> searchPerGrossista(String q) {
        return interventoDao.searchPerGrossista(q);
    }

    public LiveData<List<InterventoConDettagli>> searchPerLocale(String q) {
        return interventoDao.searchPerLocale(q);
    }

    public LiveData<List<InterventoConDettagli>> searchByGrossistaFiltered(long grossistaId, String q) {
        return interventoDao.searchByGrossistaFiltered(grossistaId, q);
    }

    public LiveData<List<InterventoConDettagli>> getByLocaleFiltered(long localeId) {
        return interventoDao.getByLocaleFiltered(localeId);
    }

    public LiveData<List<InterventoConDettagli>> searchByLocaleFiltered(long localeId, String q) {
        return interventoDao.searchByLocaleFiltered(localeId, q);
    }

    // ---- INTERVENTO SINGOLO ----

    public LiveData<InterventoEntity> getInterventoById(long id) {
        return interventoDao.getInterventoById(id);
    }

    public LiveData<List<InterventoConDettagli>> getUltimiInterventi() {
        return interventoDao.getUltimiInterventi();
    }

    public LiveData<Integer> countInterventi() {
        return interventoDao.countInterventi();
    }

    public LiveData<Integer> countInterventiDaCompletare() {
        return interventoDao.countInterventiDaCompletare();
    }

    public LiveData<List<InterventoEntity>> getInterventiByDateRange(long dataInizio, long dataFine) {
        return interventoDao.getInterventiByDateRange(dataInizio, dataFine);
    }

    public void insert(InterventoEntity intervento, InsertCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = interventoDao.insert(intervento);
            if (callback != null) callback.onInserted(id);
        });
    }

    public void update(InterventoEntity intervento) {
        AppDatabase.databaseWriteExecutor.execute(() -> interventoDao.update(intervento));
    }

    public void delete(InterventoEntity intervento) {
        AppDatabase.databaseWriteExecutor.execute(() -> interventoDao.delete(intervento));
    }

    public void updatePdfPath(long id, String pdfPath) {
        AppDatabase.databaseWriteExecutor.execute(() -> interventoDao.updatePdfPath(id, pdfPath));
    }

    public void updateFirmaPath(long id, String firmaPath) {
        AppDatabase.databaseWriteExecutor.execute(() -> interventoDao.updateFirmaPath(id, firmaPath));
    }

    public void updateStato(long id, String stato) {
        AppDatabase.databaseWriteExecutor.execute(() -> interventoDao.updateStato(id, stato));
    }

    // ---- MATERIALI UTILIZZATI ----

    public LiveData<List<MaterialeUtilizzatoEntity>> getMaterialiByIntervento(long interventoId) {
        return materialeDao.getMaterialiByIntervento(interventoId);
    }

    public void insertMaterialeUtilizzato(MaterialeUtilizzatoEntity m, InsertCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = materialeDao.insertMaterialeUtilizzato(m);
            if (callback != null) callback.onInserted(id);
        });
    }

    public void updateMaterialeUtilizzato(MaterialeUtilizzatoEntity m) {
        AppDatabase.databaseWriteExecutor.execute(() -> materialeDao.updateMaterialeUtilizzato(m));
    }

    public void deleteMaterialeUtilizzatoById(long id) {
        AppDatabase.databaseWriteExecutor.execute(() -> materialeDao.deleteMaterialeUtilizzatoById(id));
    }

    public void deleteAllMaterialiByIntervento(long interventoId) {
        AppDatabase.databaseWriteExecutor.execute(() -> materialeDao.deleteAllMaterialiByIntervento(interventoId));
    }

    public List<MaterialeUtilizzatoEntity> getMaterialiByInterventoSync(long interventoId) {
        return materialeDao.getMaterialiByInterventoSync(interventoId);
    }

    public InterventoEntity getInterventoByIdSync(long id) {
        return interventoDao.getInterventoByIdSync(id);
    }

    public interface InsertCallback {
        void onInserted(long id);
    }
}
