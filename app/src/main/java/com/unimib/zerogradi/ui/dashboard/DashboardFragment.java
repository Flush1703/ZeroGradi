package com.unimib.zerogradi.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

// Template fragment - sostituito da com.unimib.zerogradi.fragments.DashboardFragment
public class DashboardFragment extends Fragment {
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return new View(requireContext());
    }
}
