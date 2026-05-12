package com.unimib.zerogradi.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.unimib.zerogradi.database.entities.GrossistaEntity;
import com.unimib.zerogradi.repositories.GrossistaRepository;
import java.util.List;

/**
 * ViewModel per la gestione dei Grossisti
 * Sopravvive ai cambi di configurazione (rotazione schermo)
 */
public class GrossistaViewModel extends AndroidViewModel {

    private final GrossistaRepository repository;

    // LiveData per la ricerca
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    // Lista grossisti - reagisce alla query di ricerca
    public final LiveData<List<GrossistaEntity>> grossistiList;

    // Lista completa non filtrata (per dropdown di selezione)
    public final LiveData<List<GrossistaEntity>> allGrossisti;

    // Conteggio
    public final LiveData<Integer> grossistiCount;

    public GrossistaViewModel(Application application) {
        super(application);
        repository = new GrossistaRepository(application);
        grossistiCount = repository.countGrossisti();
        allGrossisti = repository.getAllGrossisti();

        // Quando la query cambia, aggiorna la lista
        grossistiList = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getAllGrossisti();
            } else {
                return repository.searchGrossisti(query.trim());
            }
        });
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<GrossistaEntity> getGrossistaById(long id) {
        return repository.getGrossistaById(id);
    }

    public void insert(GrossistaEntity grossista, GrossistaRepository.InsertCallback callback) {
        repository.insert(grossista, callback);
    }

    public void update(GrossistaEntity grossista) {
        repository.update(grossista);
    }

    public void delete(GrossistaEntity grossista) {
        repository.delete(grossista);
    }

    public void deleteById(long id) {
        repository.deleteById(id);
    }
}