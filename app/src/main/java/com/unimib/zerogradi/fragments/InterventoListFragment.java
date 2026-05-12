package com.unimib.zerogradi.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.unimib.zerogradi.R;
import com.unimib.zerogradi.activities.InterventoDetailActivity;
import com.unimib.zerogradi.adapters.InterventoAdapter;
import com.unimib.zerogradi.database.entities.GrossistaEntity;
import com.unimib.zerogradi.database.entities.LocaleEntity;
import com.unimib.zerogradi.databinding.FragmentInterventoListBinding;
import com.unimib.zerogradi.viewmodels.GrossistaViewModel;
import com.unimib.zerogradi.viewmodels.InterventoViewModel;
import com.unimib.zerogradi.viewmodels.LocaleViewModel;
import java.util.ArrayList;
import java.util.List;

public class InterventoListFragment extends Fragment {

    private FragmentInterventoListBinding binding;
    private InterventoViewModel viewModel;
    private GrossistaViewModel grossistaViewModel;
    private LocaleViewModel localeViewModel;
    private InterventoAdapter adapter;

    private List<GrossistaEntity> grossistiItems = new ArrayList<>();
    private List<LocaleEntity> localiItems = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentInterventoListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(InterventoViewModel.class);
        grossistaViewModel = new ViewModelProvider(requireActivity()).get(GrossistaViewModel.class);
        localeViewModel = new ViewModelProvider(requireActivity()).get(LocaleViewModel.class);

        setupRecyclerView();
        setupSearch();
        setupSortChips();
        setupFilterDropdown();
        observeData();
    }

    private void setupRecyclerView() {
        adapter = new InterventoAdapter(intervento ->
                startActivity(InterventoDetailActivity.editIntent(
                        requireContext(), intervento.getId(), intervento.getGrossistaId()))
        );
        adapter.setShowGrossistaNome(true);
        binding.rvInterventi.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvInterventi.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                viewModel.setSearchQuery(query);
                return true;
            }
            @Override
            public boolean onQueryTextChange(String newText) {
                viewModel.setSearchQuery(newText);
                return true;
            }
        });
    }

    private void setupSortChips() {
        binding.chipGroupOrdine.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipOrdineGrossista) {
                viewModel.setSortMode(InterventoViewModel.SortMode.GROSSISTA);
                showFilterRow(InterventoViewModel.SortMode.GROSSISTA);
            } else if (id == R.id.chipOrdineLocale) {
                viewModel.setSortMode(InterventoViewModel.SortMode.LOCALE);
                showFilterRow(InterventoViewModel.SortMode.LOCALE);
            } else {
                viewModel.setSortMode(InterventoViewModel.SortMode.DATA);
                binding.layoutFiltro.setVisibility(View.GONE);
                binding.btnClearFiltro.setVisibility(View.GONE);
            }
        });
    }

    private void showFilterRow(InterventoViewModel.SortMode mode) {
        binding.layoutFiltro.setVisibility(View.VISIBLE);
        binding.actvFiltro.setText("Tutti", false);
        binding.btnClearFiltro.setVisibility(View.GONE);

        if (mode == InterventoViewModel.SortMode.GROSSISTA) {
            binding.tilFiltro.setHint("Filtra per grossista");
            updateGrossistaDropdown();
        } else {
            binding.tilFiltro.setHint("Filtra per locale");
            updateLocaleDropdown();
        }
    }

    private void setupFilterDropdown() {
        grossistaViewModel.allGrossisti.observe(getViewLifecycleOwner(), grossisti -> {
            grossistiItems = grossisti != null ? grossisti : new ArrayList<>();
            InterventoViewModel.FilterState fs = viewModel.currentFilter.getValue();
            if (fs != null && fs.sort == InterventoViewModel.SortMode.GROSSISTA) {
                updateGrossistaDropdown();
            }
        });

        localeViewModel.localiList.observe(getViewLifecycleOwner(), locali -> {
            localiItems = locali != null ? locali : new ArrayList<>();
            InterventoViewModel.FilterState fs = viewModel.currentFilter.getValue();
            if (fs != null && fs.sort == InterventoViewModel.SortMode.LOCALE) {
                updateLocaleDropdown();
            }
        });

        binding.btnClearFiltro.setOnClickListener(v -> {
            binding.actvFiltro.setText("Tutti", false);
            binding.btnClearFiltro.setVisibility(View.GONE);
            InterventoViewModel.FilterState fs = viewModel.currentFilter.getValue();
            if (fs != null && fs.sort == InterventoViewModel.SortMode.GROSSISTA) {
                viewModel.setFilterGrossista(null);
            } else {
                viewModel.setFilterLocale(null);
            }
        });
    }

    private void updateGrossistaDropdown() {
        List<String> nomi = new ArrayList<>();
        nomi.add("Tutti");
        for (GrossistaEntity g : grossistiItems) nomi.add(g.getNomeAttivita());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, nomi);
        binding.actvFiltro.setAdapter(adapter);

        binding.actvFiltro.setOnItemClickListener((parent, v, position, id) -> {
            if (position == 0) {
                viewModel.setFilterGrossista(null);
                binding.btnClearFiltro.setVisibility(View.GONE);
            } else {
                GrossistaEntity selected = grossistiItems.get(position - 1);
                viewModel.setFilterGrossista(selected.getId());
                binding.btnClearFiltro.setVisibility(View.VISIBLE);
            }
        });
    }

    private void updateLocaleDropdown() {
        List<String> nomi = new ArrayList<>();
        nomi.add("Tutti");
        for (LocaleEntity l : localiItems) nomi.add(l.getNome());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, nomi);
        binding.actvFiltro.setAdapter(adapter);

        binding.actvFiltro.setOnItemClickListener((parent, v, position, id) -> {
            if (position == 0) {
                viewModel.setFilterLocale(null);
                binding.btnClearFiltro.setVisibility(View.GONE);
            } else {
                LocaleEntity selected = localiItems.get(position - 1);
                viewModel.setFilterLocale(selected.getId());
                binding.btnClearFiltro.setVisibility(View.VISIBLE);
            }
        });
    }

    private void observeData() {
        viewModel.tuttiGliInterventi.observe(getViewLifecycleOwner(), interventi -> {
            adapter.submitList(interventi);
            int count = interventi != null ? interventi.size() : 0;
            boolean empty = count == 0;

            binding.rvInterventi.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);

            // Conteggio risultati
            if (count > 0) {
                binding.tvConteggio.setText(count + " intervento" + (count == 1 ? "" : "i"));
                binding.tvConteggio.setVisibility(View.VISIBLE);
            } else {
                binding.tvConteggio.setVisibility(View.GONE);
            }

            // Messaggio stato vuoto contestuale
            updateEmptyMessage();
        });
    }

    private void updateEmptyMessage() {
        InterventoViewModel.FilterState fs = viewModel.currentFilter.getValue();
        if (fs == null) return;

        boolean hasQuery = !fs.query.trim().isEmpty();
        boolean hasFilter = fs.filterGrossistaId != null || fs.filterLocaleId != null;

        if (hasQuery || hasFilter) {
            binding.tvEmptyMessage.setText("Nessun intervento trovato\nper i criteri selezionati");
        } else {
            binding.tvEmptyMessage.setText(getString(R.string.intervento_lista_vuota));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
