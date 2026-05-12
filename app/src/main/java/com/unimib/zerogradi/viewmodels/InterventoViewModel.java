package com.unimib.zerogradi.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.unimib.zerogradi.database.entities.InterventoConDettagli;
import com.unimib.zerogradi.database.entities.InterventoEntity;
import com.unimib.zerogradi.database.entities.MaterialeUtilizzatoEntity;
import com.unimib.zerogradi.repositories.InterventoRepository;
import java.util.List;

public class InterventoViewModel extends AndroidViewModel {

    public enum SortMode { DATA, GROSSISTA, LOCALE }

    public static class FilterState {
        public final String query;
        public final SortMode sort;
        public final Long filterGrossistaId;
        public final Long filterLocaleId;

        FilterState(String q, SortMode s, Long fG, Long fL) {
            query = q != null ? q : "";
            sort = s != null ? s : SortMode.DATA;
            filterGrossistaId = fG;
            filterLocaleId = fL;
        }
    }

    private final InterventoRepository repository;
    private final MutableLiveData<Long> currentGrossistaId = new MutableLiveData<>();

    private final MutableLiveData<FilterState> filterState =
            new MutableLiveData<>(new FilterState("", SortMode.DATA, null, null));

    public final LiveData<FilterState> currentFilter = filterState;

    // Lista interventi del grossista corrente
    public final LiveData<List<InterventoConDettagli>> interventiDelGrossista;

    // Ultimi interventi per dashboard
    public final LiveData<List<InterventoConDettagli>> ultimiInterventi;

    // Lista globale filtrata + ordinata
    public final LiveData<List<InterventoConDettagli>> tuttiGliInterventi;

    public final LiveData<Integer> interventiCount;
    public final LiveData<Integer> interventiDaCompletareCount;

    public InterventoViewModel(Application application) {
        super(application);
        repository = new InterventoRepository(application);
        ultimiInterventi = repository.getUltimiInterventi();
        interventiCount = repository.countInterventi();
        interventiDaCompletareCount = repository.countInterventiDaCompletare();

        interventiDelGrossista = Transformations.switchMap(currentGrossistaId, id -> {
            if (id == null) return repository.getAllPerData();
            return repository.getInterventiByGrossistaConDettagli(id);
        });

        tuttiGliInterventi = Transformations.switchMap(filterState, f -> {
            boolean hasQ = !f.query.trim().isEmpty();
            String q = f.query.trim();
            switch (f.sort) {
                case GROSSISTA:
                    if (f.filterGrossistaId != null) {
                        return hasQ
                                ? repository.searchByGrossistaFiltered(f.filterGrossistaId, q)
                                : repository.getInterventiByGrossistaConDettagli(f.filterGrossistaId);
                    }
                    return hasQ ? repository.searchPerGrossista(q) : repository.getAllPerGrossista();

                case LOCALE:
                    if (f.filterLocaleId != null) {
                        return hasQ
                                ? repository.searchByLocaleFiltered(f.filterLocaleId, q)
                                : repository.getByLocaleFiltered(f.filterLocaleId);
                    }
                    return hasQ ? repository.searchPerLocale(q) : repository.getAllPerLocale();

                default:
                    return hasQ ? repository.searchPerData(q) : repository.getAllPerData();
            }
        });
    }

    public void setCurrentGrossistaId(long id) { currentGrossistaId.setValue(id); }

    public void setSearchQuery(String query) {
        FilterState f = filterState.getValue();
        filterState.setValue(new FilterState(query, f.sort, f.filterGrossistaId, f.filterLocaleId));
    }

    public void setSortMode(SortMode mode) {
        FilterState f = filterState.getValue();
        // Reset filtri al cambio di modalità
        filterState.setValue(new FilterState(f.query, mode, null, null));
    }

    public void setFilterGrossista(Long grossistaId) {
        FilterState f = filterState.getValue();
        filterState.setValue(new FilterState(f.query, f.sort, grossistaId, null));
    }

    public void setFilterLocale(Long localeId) {
        FilterState f = filterState.getValue();
        filterState.setValue(new FilterState(f.query, f.sort, null, localeId));
    }

    public LiveData<InterventoEntity> getInterventoById(long id) {
        return repository.getInterventoById(id);
    }

    public LiveData<List<MaterialeUtilizzatoEntity>> getMaterialiByIntervento(long id) {
        return repository.getMaterialiByIntervento(id);
    }

    public void insert(InterventoEntity intervento, InterventoRepository.InsertCallback callback) {
        repository.insert(intervento, callback);
    }

    public void update(InterventoEntity intervento) { repository.update(intervento); }

    public void delete(InterventoEntity intervento) { repository.delete(intervento); }

    public void updatePdfPath(long id, String path) { repository.updatePdfPath(id, path); }

    public void updateFirmaPath(long id, String path) { repository.updateFirmaPath(id, path); }

    public void updateStato(long id, String stato) { repository.updateStato(id, stato); }

    public void insertMaterialeUtilizzato(MaterialeUtilizzatoEntity m) {
        repository.insertMaterialeUtilizzato(m, null);
    }

    public void updateMaterialeUtilizzato(MaterialeUtilizzatoEntity m) {
        repository.updateMaterialeUtilizzato(m);
    }

    public void deleteMaterialeUtilizzato(long id) {
        repository.deleteMaterialeUtilizzatoById(id);
    }

    public void deleteAllMaterialiByIntervento(long interventoId) {
        repository.deleteAllMaterialiByIntervento(interventoId);
    }

    public InterventoEntity getInterventoByIdSync(long id) {
        return repository.getInterventoByIdSync(id);
    }

    public List<MaterialeUtilizzatoEntity> getMaterialiByInterventoSync(long interventoId) {
        return repository.getMaterialiByInterventoSync(interventoId);
    }

    public LiveData<List<InterventoEntity>> getInterventiByDateRange(long inizio, long fine) {
        return repository.getInterventiByDateRange(inizio, fine);
    }
}
