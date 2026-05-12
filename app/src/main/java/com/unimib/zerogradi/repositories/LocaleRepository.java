package com.unimib.zerogradi.repositories;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.unimib.zerogradi.database.AppDatabase;
import com.unimib.zerogradi.database.dao.LocaleDao;
import com.unimib.zerogradi.database.entities.LocaleEntity;
import java.util.List;

public class LocaleRepository {

    private final LocaleDao localeDao;

    public LocaleRepository(Application application) {
        localeDao = AppDatabase.getDatabase(application).localeDao();
    }

    public LiveData<List<LocaleEntity>> getAllLocali() {
        return localeDao.getAllLocali();
    }

    public List<LocaleEntity> getAllLocaliSync() {
        return localeDao.getAllLocaliSync();
    }

    public LiveData<LocaleEntity> getLocaleById(long id) {
        return localeDao.getLocaleById(id);
    }

    public void insert(LocaleEntity locale, InsertCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = localeDao.insert(locale);
            if (callback != null) callback.onInserted(id);
        });
    }

    public void update(LocaleEntity locale) {
        AppDatabase.databaseWriteExecutor.execute(() -> localeDao.update(locale));
    }

    public void deleteById(long id) {
        AppDatabase.databaseWriteExecutor.execute(() -> localeDao.deleteById(id));
    }

    public interface InsertCallback {
        void onInserted(long id);
    }
}
