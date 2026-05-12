package com.unimib.zerogradi.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.unimib.zerogradi.R;
import com.unimib.zerogradi.activities.InterventoDetailActivity;
import com.unimib.zerogradi.activities.MainActivity;
import com.unimib.zerogradi.adapters.InterventoAdapter;
import com.unimib.zerogradi.databinding.FragmentDashboardBinding;
import com.unimib.zerogradi.viewmodels.GrossistaViewModel;
import com.unimib.zerogradi.viewmodels.InterventoViewModel;

/**
 * Dashboard principale – riepilogo statistiche e ultimi interventi
 */
public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private GrossistaViewModel grossistaViewModel;
    private InterventoViewModel interventoViewModel;
    private InterventoAdapter ultimiInterventoAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        grossistaViewModel = new ViewModelProvider(requireActivity()).get(GrossistaViewModel.class);
        interventoViewModel = new ViewModelProvider(requireActivity()).get(InterventoViewModel.class);

        setupRecyclerView();
        observeData();

        // FAB nuovo intervento rapido → naviga al tab Grossisti per selezionarne uno
        binding.fabNuovoIntervento.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.navigation_grossisti);
            }
        });
    }

    private void setupRecyclerView() {
        ultimiInterventoAdapter = new InterventoAdapter(intervento -> {
            Intent intent = InterventoDetailActivity.editIntent(
                    requireContext(),
                    intervento.getId(),
                    intervento.getGrossistaId()
            );
            startActivity(intent);
        });
        ultimiInterventoAdapter.setShowGrossistaNome(true);
        binding.rvUltimiInterventi.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvUltimiInterventi.setAdapter(ultimiInterventoAdapter);
        binding.rvUltimiInterventi.setNestedScrollingEnabled(false);
    }

    private void observeData() {
        grossistaViewModel.grossistiCount.observe(getViewLifecycleOwner(), count -> {
            binding.tvGrossistaCount.setText(String.valueOf(count != null ? count : 0));
        });

        interventoViewModel.interventiCount.observe(getViewLifecycleOwner(), count -> {
            binding.tvInterventoCount.setText(String.valueOf(count != null ? count : 0));
        });

        interventoViewModel.interventiDaCompletareCount.observe(getViewLifecycleOwner(), count -> {
            int c = count != null ? count : 0;
            binding.tvDaCompletareCount.setText(String.valueOf(c));
            binding.cardDaCompletare.setVisibility(c > 0 ? View.VISIBLE : View.GONE);
        });

        interventoViewModel.ultimiInterventi.observe(getViewLifecycleOwner(), interventi -> {
            ultimiInterventoAdapter.submitList(interventi);
            binding.tvNoInterventi.setVisibility(
                    (interventi == null || interventi.isEmpty()) ? View.VISIBLE : View.GONE
            );
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
