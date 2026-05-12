package com.unimib.zerogradi.repositories;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.unimib.zerogradi.database.AppDatabase;
import com.unimib.zerogradi.database.dao.GrossistaDao;
import com.unimib.zerogradi.database.entities.GrossistaEntity;
import java.util.List;
import java.util.concurrent.Future;

/**
 * Repository per i Grossisti
 * Astrae le sorgenti dati dal ViewModel
 */
public class GrossistaRepository {

    private final GrossistaDao grossistaDao;

    public GrossistaRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        grossistaDao = db.grossistaDao();
    }

    public LiveData<List<GrossistaEntity>> getAllGrossisti() {
        return grossistaDao.getAllGrossisti();
    }

    public LiveData<GrossistaEntity> getGrossistaById(long id) {
        return grossistaDao.getGrossistaById(id);
    }

    public LiveData<List<GrossistaEntity>> searchGrossisti(String query) {
        return grossistaDao.searchGrossisti(query);
    }

    public LiveData<Integer> countGrossisti() {
        return grossistaDao.countGrossisti();
    }

    public void insert(GrossistaEntity grossista, InsertCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = grossistaDao.insert(grossista);
            if (callback != null) callback.onInserted(id);
        });
    }

    public void update(GrossistaEntity grossista) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                grossistaDao.update(grossista)
        );
    }

    public void delete(GrossistaEntity grossista) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                grossistaDao.delete(grossista)
        );
    }

    public void deleteById(long id) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                grossistaDao.deleteById(id)
        );
    }

    public List<GrossistaEntity> getAllSync() {
        return grossistaDao.getAllGrossistaSync();
    }

    public interface InsertCallback {
        void onInserted(long id);
    }
}