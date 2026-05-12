package com.unimib.zerogradi.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.unimib.zerogradi.activities.GrossistaDetailActivity;
import com.unimib.zerogradi.activities.GrossistaInterventoActivity;
import com.unimib.zerogradi.adapters.GrossistaAdapter;
import com.unimib.zerogradi.databinding.FragmentGrossistaListBinding;
import com.unimib.zerogradi.viewmodels.GrossistaViewModel;

/**
 * Fragment lista Grossisti con ricerca
 */
public class GrossistaListFragment extends Fragment {

    private FragmentGrossistaListBinding binding;
    private GrossistaViewModel viewModel;
    private GrossistaAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentGrossistaListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(GrossistaViewModel.class);

        setupRecyclerView();
        setupSearch();
        observeData();

        binding.fabNuovoGrossista.setOnClickListener(v ->
                startActivity(GrossistaDetailActivity.newIntent(requireContext()))
        );
    }

    private void setupRecyclerView() {
        adapter = new GrossistaAdapter(
                grossista -> {
                    // Click → apri dettaglio grossista + interventi
                    Intent intent = GrossistaInterventoActivity.newIntent(
                            requireContext(), grossista.getId());
                    startActivity(intent);
                },
                grossista -> {
                    // Long click → modifica grossista
                    startActivity(GrossistaDetailActivity.editIntent(
                            requireContext(), grossista.getId()));
                }
        );
        binding.rvGrossisti.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvGrossisti.setAdapter(adapter);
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

    private void observeData() {
        viewModel.grossistiList.observe(getViewLifecycleOwner(), grossisti -> {
            adapter.submitList(grossisti);
            boolean isEmpty = (grossisti == null || grossisti.isEmpty());
            binding.rvGrossisti.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            binding.layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
