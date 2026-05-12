package com.unimib.zerogradi.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.unimib.zerogradi.database.entities.LocaleEntity;
import com.unimib.zerogradi.repositories.LocaleRepository;
import java.util.List;

public class LocaleViewModel extends AndroidViewModel {

    private final LocaleRepository repository;

    public final LiveData<List<LocaleEntity>> localiList;

    public LocaleViewModel(Application application) {
        super(application);
        repository = new LocaleRepository(application);
        localiList = repository.getAllLocali();
    }

    public LiveData<LocaleEntity> getLocaleById(long id) {
        return repository.getLocaleById(id);
    }

    public void insert(LocaleEntity locale, LocaleRepository.InsertCallback callback) {
        repository.insert(locale, callback);
    }

    public void update(LocaleEntity locale) { repository.update(locale); }

    public void deleteById(long id) { repository.deleteById(id); }
}
