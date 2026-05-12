package com.unimib.zerogradi.ui.notifications;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

// Template fragment - sostituito da com.unimib.zerogradi.fragments.ImpostazioniFragment
public class NotificationsFragment extends Fragment {
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return new View(requireContext());
    }
}
