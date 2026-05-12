package com.unimib.zerogradi.activities;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.unimib.zerogradi.R;
import com.unimib.zerogradi.ZeroGradiApp;
import com.unimib.zerogradi.databinding.ActivityMainBinding;
import com.unimib.zerogradi.utils.BackupWorker;
import com.unimib.zerogradi.utils.StoragePermissionHelper;
import java.io.File;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;

    // Launcher per apertura schermata "Tutti i file" (Android 11+)
    private final ActivityResultLauncher<Intent> storageSettingsLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> checkForBackupRestore());

    // Launcher per richiesta WRITE_EXTERNAL_STORAGE (Android ≤10)
    private final ActivityResultLauncher<String> requestStorageLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    granted -> checkForBackupRestore());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        navController = navHostFragment.getNavController();

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.navigation_dashboard,
                R.id.navigation_grossisti,
                R.id.navigation_interventi,
                R.id.navigation_impostazioni
        ).build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

        // Mostra risultato ripristino (se appena eseguito)
        showRestoreResultIfPending();

        // Richiedi storage e poi controlla backup
        checkStorageAndBackup();
    }

    /** Mostra il risultato del ripristino appena eseguito (se presente). */
    private void showRestoreResultIfPending() {
        SharedPreferences prefs = getSharedPreferences(ZeroGradiApp.PREFS, MODE_PRIVATE);
        int count = prefs.getInt(ZeroGradiApp.KEY_RESTORE_COUNT, Integer.MIN_VALUE);
        if (count == Integer.MIN_VALUE) return;
        prefs.edit().remove(ZeroGradiApp.KEY_RESTORE_COUNT).apply();

        String msg;
        if (count > 0) {
            msg = "Ripristino completato: " + count + " grossist" + (count == 1 ? "a" : "i") + " caricati";
        } else if (count == 0) {
            msg = "Ripristino completato (nessun dato nel backup)";
        } else {
            msg = "Errore durante il ripristino — controlla i permessi";
        }
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    /**
     * Chiede il permesso storage se mancante, poi controlla se esiste un backup da ripristinare.
     */
    private void checkStorageAndBackup() {
        if (StoragePermissionHelper.hasStorageAccess(this)) {
            checkForBackupRestore();
            return;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Permesso necessario")
                .setMessage("ZeroGradi salva i backup nella cartella Download così sopravvivono alla disinstallazione.\n\nAbilita \"Accesso a tutti i file\" nelle impostazioni per attivare il backup automatico.")
                .setPositiveButton("Apri impostazioni", (d, w) -> openStorageSettings())
                .setNegativeButton("Salta", (d, w) -> checkForBackupRestore())
                .setCancelable(false)
                .show();
    }

    private void openStorageSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent intent = StoragePermissionHelper.buildManageStorageIntent(this);
            if (intent != null) storageSettingsLauncher.launch(intent);
        } else {
            requestStorageLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
    }

    /**
     * Controlla all'avvio se esiste un backup da ripristinare.
     * Il flag restore_offered viene impostato a true solo se:
     * - abbiamo il permesso e confermato che non esistono backup, oppure
     * - abbiamo mostrato il dialogo all'utente.
     */
    private void checkForBackupRestore() {
        SharedPreferences prefs = getSharedPreferences("zerogradi_prefs", MODE_PRIVATE);
        if (prefs.getBoolean("restore_offered", false)) return;

        if (!BackupWorker.hasBackup(this)) {
            // Marca come verificato solo se abbiamo il permesso (altrimenti riproviamo al prossimo avvio)
            if (StoragePermissionHelper.hasStorageAccess(this)) {
                prefs.edit().putBoolean("restore_offered", true).apply();
            }
            return;
        }

        // Backup trovato: mostra il dialogo e segna come offerto
        prefs.edit().putBoolean("restore_offered", true).apply();

        String lastDate = BackupWorker.getLastBackupDate(this);
        String msg = "È stato trovato un backup dei tuoi dati"
                + (lastDate != null ? " del " + lastDate : "") + ".\n\n"
                + "Vuoi ripristinarlo?";

        new MaterialAlertDialogBuilder(this)
                .setTitle("Ripristina dati")
                .setMessage(msg)
                .setPositiveButton("Ripristina", (d, w) -> performRestoreAndRestart())
                .setNegativeButton("No, ricomincia", null)
                .setCancelable(false)
                .show();
    }

    /**
     * Salva il percorso del backup più recente e riavvia il processo.
     * Il ripristino avviene in ZeroGradiApp.applyPendingRestore() prima che Room si apra.
     */
    private void performRestoreAndRestart() {
        File[] backups = BackupWorker.getAllBackups(this);
        if (backups.length == 0) {
            Toast.makeText(this, "Nessun backup trovato.", Toast.LENGTH_SHORT).show();
            return;
        }

        getSharedPreferences(ZeroGradiApp.PREFS, MODE_PRIVATE)
                .edit()
                .putString(ZeroGradiApp.KEY_PENDING_RESTORE, backups[0].getAbsolutePath())
                .commit(); // sincrono: deve essere scritto prima di killProcess()

        Toast.makeText(this, "Ripristino in corso. Riavvio…", Toast.LENGTH_SHORT).show();

        Intent restart = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (restart != null) {
            restart.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(restart);
        }
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    public void navigateToTab(int tabId) {
        binding.bottomNavigation.setSelectedItemId(tabId);
    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }
}
