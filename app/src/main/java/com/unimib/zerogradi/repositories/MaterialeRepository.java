package com.unimib.zerogradi.repositories;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.unimib.zerogradi.database.AppDatabase;
import com.unimib.zerogradi.database.dao.MaterialeDao;
import com.unimib.zerogradi.database.entities.MaterialeEntity;
import java.util.List;

/**
 * Repository per il catalogo Materiali
 */
public class MaterialeRepository {

    private final MaterialeDao materialeDao;

    public MaterialeRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        materialeDao = db.materialeDao();
    }

    public LiveData<List<MaterialeEntity>> getAllMateriali() {
        return materialeDao.getAllMateriali();
    }

    public List<MaterialeEntity> getAllMaterialiSync() {
        return materialeDao.getAllmaterialiSync();
    }

    public void insert(MaterialeEntity materiale, InsertCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = materialeDao.insertMateriale(materiale);
            if (callback != null) callback.onInserted(id);
        });
    }

    public void update(MaterialeEntity materiale) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                materialeDao.updateMateriale(materiale)
        );
    }

    public void deleteCustom(long id) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                materialeDao.deleteCustomMateriale(id)
        );
    }

    public interface InsertCallback {
        void onInserted(long id);
    }
}