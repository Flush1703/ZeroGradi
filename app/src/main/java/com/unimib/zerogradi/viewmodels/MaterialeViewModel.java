package com.unimib.zerogradi.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.unimib.zerogradi.database.entities.MaterialeEntity;
import com.unimib.zerogradi.repositories.MaterialeRepository;
import java.util.List;

/**
 * ViewModel per il catalogo Materiali
 */
public class MaterialeViewModel extends AndroidViewModel {

    private final MaterialeRepository repository;
    public final LiveData<List<MaterialeEntity>> materialiList;

    public MaterialeViewModel(Application application) {
        super(application);
        repository = new MaterialeRepository(application);
        materialiList = repository.getAllMateriali();
    }

    public void insert(MaterialeEntity materiale) {
        repository.insert(materiale, null);
    }

    public void update(MaterialeEntity materiale) {
        repository.update(materiale);
    }

    public void deleteCustom(long id) {
        repository.deleteCustom(id);
    }
}