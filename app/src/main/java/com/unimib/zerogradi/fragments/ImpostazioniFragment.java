package com.unimib.zerogradi.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.unimib.zerogradi.ZeroGradiApp;
import com.unimib.zerogradi.activities.LocaleDetailActivity;
import com.unimib.zerogradi.adapters.LocaleAdapter;
import com.unimib.zerogradi.adapters.MaterialeCatalogoAdapter;
import com.unimib.zerogradi.database.AppDatabase;
import com.unimib.zerogradi.database.entities.LocaleEntity;
import com.unimib.zerogradi.database.entities.MaterialeEntity;
import com.unimib.zerogradi.databinding.DialogCatalogoMaterialeBinding;
import com.unimib.zerogradi.databinding.FragmentImpostazioniBinding;
import com.unimib.zerogradi.utils.BackupWorker;
import com.unimib.zerogradi.utils.StoragePermissionHelper;
import com.unimib.zerogradi.viewmodels.LocaleViewModel;
import com.unimib.zerogradi.viewmodels.MaterialeViewModel;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Fragment Impostazioni: catalogo materiali, backup, ripristino, info app
 */
public class ImpostazioniFragment extends Fragment {

    private static final String TAG = "ImpostazioniFragment";

    private FragmentImpostazioniBinding binding;
    private MaterialeViewModel materialeViewModel;
    private LocaleViewModel localeViewModel;
    private MaterialeCatalogoAdapter catalogoAdapter;
    private LocaleAdapter localeAdapter;

    // Launcher per tornare dalle impostazioni di sistema (permesso "Tutti i file")
    private final ActivityResultLauncher<Intent> storageSettingsLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> updateBackupInfo());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentImpostazioniBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        materialeViewModel = new ViewModelProvider(requireActivity()).get(MaterialeViewModel.class);
        localeViewModel = new ViewModelProvider(requireActivity()).get(LocaleViewModel.class);

        setupMaterialiCatalogo();
        setupLocaliCatalogo();
        updateBackupInfo();

        binding.btnAggiungiMateriale.setOnClickListener(v -> showAddMaterialeDialog());
        binding.btnAggiungiLocale.setOnClickListener(v ->
                startActivity(LocaleDetailActivity.newIntent(requireContext())));

        binding.btnAbilitaPermesso.setOnClickListener(v -> openStorageSettings());

        binding.btnBackupManuale.setOnClickListener(v -> {
            if (!StoragePermissionHelper.hasStorageAccess(requireContext())) {
                openStorageSettings();
                return;
            }
            performBackup();
        });
        binding.btnRipristinaBackup.setOnClickListener(v -> {
            if (!StoragePermissionHelper.hasStorageAccess(requireContext())) {
                openStorageSettings();
                return;
            }
            showBackupPicker();
        });

        binding.tvBackupAuto.setText(
                "Il backup automatico viene eseguito ogni 24 ore.\n" +
                        "I file vengono salvati in:\nDownload/GestioneInterventi/backup/\n\n" +
                        "I dati sopravvivono alla disinstallazione dell'app."
        );
    }

    private void setupMaterialiCatalogo() {
        catalogoAdapter = new MaterialeCatalogoAdapter(
                this::showEditMaterialeDialog,
                this::confirmDeleteMateriale
        );
        binding.rvMateriali.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMateriali.setAdapter(catalogoAdapter);
        binding.rvMateriali.setNestedScrollingEnabled(false);

        materialeViewModel.materialiList.observe(getViewLifecycleOwner(), materiali -> {
            catalogoAdapter.submitList(materiali);
            boolean empty = (materiali == null || materiali.isEmpty());
            binding.tvMaterialiEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });
    }

    private void setupLocaliCatalogo() {
        localeAdapter = new LocaleAdapter(new LocaleAdapter.OnLocaleClickListener() {
            @Override
            public void onEdit(LocaleEntity locale) {
                startActivity(LocaleDetailActivity.editIntent(requireContext(), locale.getId()));
            }
            @Override
            public void onDelete(LocaleEntity locale) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Elimina Locale")
                        .setMessage("Eliminare \"" + locale.getNome() + "\"?\n\nGli interventi associati perderanno il locale.")
                        .setPositiveButton("Elimina", (d, w) -> {
                            localeViewModel.deleteById(locale.getId());
                            Snackbar.make(binding.getRoot(), "Locale eliminato", Snackbar.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Annulla", null)
                        .show();
            }
        });
        binding.rvLocali.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvLocali.setAdapter(localeAdapter);
        binding.rvLocali.setNestedScrollingEnabled(false);

        localeViewModel.localiList.observe(getViewLifecycleOwner(), locali -> {
            localeAdapter.submitList(locali);
            boolean empty = (locali == null || locali.isEmpty());
            binding.tvLocaliEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });
    }

    private void showAddMaterialeDialog() {
        DialogCatalogoMaterialeBinding dialogBinding =
                DialogCatalogoMaterialeBinding.inflate(getLayoutInflater());

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Nuovo Materiale")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Aggiungi", (d, w) -> {
                    String nome = dialogBinding.etNome.getText().toString().trim();
                    if (TextUtils.isEmpty(nome)) {
                        Snackbar.make(binding.getRoot(), "Inserire il nome del materiale", Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    MaterialeEntity m = new MaterialeEntity();
                    m.setNome(nome);
                    m.setUnitaMisura(dialogBinding.etUnita.getText().toString().trim());
                    m.setRichiede_misura(dialogBinding.cbRichiede.isChecked());
                    m.setDefault(false);
                    m.setOrdine(999);
                    materialeViewModel.insert(m);
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    private void showEditMaterialeDialog(MaterialeEntity materiale) {
        DialogCatalogoMaterialeBinding dialogBinding =
                DialogCatalogoMaterialeBinding.inflate(getLayoutInflater());

        dialogBinding.etNome.setText(materiale.getNome());
        if (materiale.getUnitaMisura() != null) {
            dialogBinding.etUnita.setText(materiale.getUnitaMisura());
        }
        dialogBinding.cbRichiede.setChecked(materiale.isRichiede_misura());

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Modifica Materiale")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Salva", (d, w) -> {
                    String nome = dialogBinding.etNome.getText().toString().trim();
                    if (TextUtils.isEmpty(nome)) return;
                    materiale.setNome(nome);
                    materiale.setUnitaMisura(dialogBinding.etUnita.getText().toString().trim());
                    materiale.setRichiede_misura(dialogBinding.cbRichiede.isChecked());
                    materialeViewModel.update(materiale);
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    private void confirmDeleteMateriale(MaterialeEntity materiale) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Elimina Materiale")
                .setMessage("Eliminare \"" + materiale.getNome() + "\" dal catalogo?")
                .setPositiveButton("Elimina", (d, w) -> {
                    materialeViewModel.deleteCustom(materiale.getId());
                    Snackbar.make(binding.getRoot(), "Materiale eliminato", Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    private void updateBackupInfo() {
        boolean hasPermission = StoragePermissionHelper.hasStorageAccess(requireContext());
        Log.d(TAG, "updateBackupInfo: hasPermission=" + hasPermission);

        if (!hasPermission) {
            binding.tvUltimoBackup.setText(
                    "⚠ Permesso \"Accesso a tutti i file\" non concesso.\n" +
                    "Il backup non funziona senza questo permesso.");
            binding.btnAbilitaPermesso.setVisibility(View.VISIBLE);
            binding.btnRipristinaBackup.setEnabled(false);
            return;
        }

        binding.btnAbilitaPermesso.setVisibility(View.GONE);

        File[] backups = BackupWorker.getAllBackups(requireContext());
        Log.d(TAG, "updateBackupInfo: " + backups.length + " backup trovati");

        if (backups.length > 0) {
            String lastDate = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    .format(new Date(backups[0].lastModified()));
            long kb = backups[0].length() / 1024;
            binding.tvUltimoBackup.setText(
                    "✓ Ultimo backup: " + lastDate +
                    " (" + kb + " KB)" +
                    "\n" + backups.length + " backup salvati in Download/GestioneInterventi/backup/");
            binding.btnRipristinaBackup.setEnabled(true);
        } else {
            binding.tvUltimoBackup.setText(
                    "Nessun backup disponibile.\n" +
                    "Premi \"Backup Manuale\" per creare il primo.");
            binding.btnRipristinaBackup.setEnabled(false);
        }
    }

    private void openStorageSettings() {
        Intent intent = StoragePermissionHelper.buildManageStorageIntent(requireContext());
        if (intent != null) {
            storageSettingsLauncher.launch(intent);
        } else {
            Toast.makeText(requireContext(),
                    "Vai in Impostazioni → App → ZeroGradi → Permessi → File e contenuti multimediali",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void performBackup() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnBackupManuale.setEnabled(false);

        AppDatabase.databaseWriteExecutor.execute(() -> {
            boolean success = BackupWorker.performBackup(requireContext());
            requireActivity().runOnUiThread(() -> {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnBackupManuale.setEnabled(true);
                if (success) {
                    Snackbar.make(binding.getRoot(),
                            "Backup completato! Salvato in Download/GestioneInterventi/backup/",
                            Snackbar.LENGTH_LONG).show();
                    updateBackupInfo();
                } else {
                    Snackbar.make(binding.getRoot(),
                            "Errore backup. Controlla i permessi.",
                            Snackbar.LENGTH_LONG).show();
                }
            });
        });
    }

    /** Mostra la lista di tutti i backup disponibili per la selezione */
    private void showBackupPicker() {
        File[] backups = BackupWorker.getAllBackups(requireContext());

        if (backups.length == 0) {
            Snackbar.make(binding.getRoot(), "Nessun backup disponibile.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        // Costruisci le label: "dd/MM/yyyy HH:mm  –  X.X MB"
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy  HH:mm", Locale.getDefault());
        String[] labels = new String[backups.length];
        for (int i = 0; i < backups.length; i++) {
            String date = sdf.format(new Date(backups[i].lastModified()));
            long kb = backups[i].length() / 1024;
            String size = kb >= 1024
                    ? String.format(Locale.getDefault(), "%.1f MB", kb / 1024f)
                    : kb + " KB";
            labels[i] = date + "   (" + size + ")"
                    + (i == 0 ? "   ★ più recente" : "");
        }

        final int[] selected = {0};

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Seleziona backup")
                .setSingleChoiceItems(labels, 0, (d, which) -> selected[0] = which)
                .setPositiveButton("Ripristina", (d, w) ->
                        confirmAndRestore(backups[selected[0]], labels[selected[0]]))
                .setNegativeButton("Annulla", null)
                .show();
    }

    /** Chiede conferma prima di sovrascrivere i dati correnti */
    private void confirmAndRestore(File backupFile, String label) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Conferma ripristino")
                .setMessage("Stai per ripristinare:\n\n" + label
                        + "\n\nI dati attuali verranno sostituiti e l'app si riavvierà.\n\nContinuare?")
                .setPositiveButton("Sì, ripristina", (d, w) -> performRestore(backupFile))
                .setNegativeButton("Annulla", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    /**
     * Salva il percorso del backup in SharedPreferences e riavvia il processo.
     * Il ripristino effettivo avviene in ZeroGradiApp.applyPendingRestore(),
     * PRIMA che Room venga inizializzato — così il file .db è libero da copiarsi.
     */
    private void performRestore(File backupFile) {
        SharedPreferences prefs = requireActivity()
                .getSharedPreferences(ZeroGradiApp.PREFS, Context.MODE_PRIVATE);
        // commit() sincrono: garantisce la scrittura su disco prima di killProcess()
        prefs.edit().putString(ZeroGradiApp.KEY_PENDING_RESTORE,
                backupFile.getAbsolutePath()).commit();

        Toast.makeText(requireContext(), "Ripristino in corso. Riavvio…", Toast.LENGTH_SHORT).show();

        Intent restart = requireActivity().getPackageManager()
                .getLaunchIntentForPackage(requireActivity().getPackageName());
        if (restart != null) {
            restart.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            requireActivity().startActivity(restart);
        }
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    @Override
    public void onResume() {
        super.onResume();
        // Ri-controlla permesso e backup ogni volta che la schermata diventa visibile
        if (binding != null) updateBackupInfo();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
