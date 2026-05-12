package com.unimib.zerogradi;

import android.app.Application;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.unimib.zerogradi.database.AppDatabase;
import com.unimib.zerogradi.utils.BackupWorker;
import java.io.File;
import java.util.concurrent.TimeUnit;

public class ZeroGradiApp extends Application {

    private static final String TAG = "ZeroGradiApp";
    public static final String PREFS = "zerogradi_prefs";
    public static final String KEY_PENDING_RESTORE = "pending_restore_path";
    public static final String KEY_RESTORE_COUNT = "restore_grossisti_count";

    @Override
    public void onCreate() {
        super.onCreate();
        // DEVE essere il primo passo: Room non è ancora aperto qui.
        applyPendingRestore();
        scheduleAutoBackup();
    }

    /**
     * Se esiste un ripristino in sospeso, copia il backup sul DB prima che Room si apra.
     * Ripristina anche il file .db-wal abbinato (se presente nel backup),
     * così SQLite ricostruisce lo stato completo del database.
     */
    private void applyPendingRestore() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String backupPath = prefs.getString(KEY_PENDING_RESTORE, null);
        if (backupPath == null) {
            Log.d(TAG, "applyPendingRestore: nessun ripristino in sospeso");
            return;
        }
        Log.i(TAG, "applyPendingRestore: percorso=" + backupPath);

        // Cancella subito il flag per evitare loop se l'app crasha durante la copia
        prefs.edit().remove(KEY_PENDING_RESTORE).commit();

        File backupDb = new File(backupPath);
        if (!backupDb.exists()) {
            Log.e(TAG, "applyPendingRestore: FILE NON TROVATO → " + backupPath);
            return;
        }
        Log.i(TAG, "applyPendingRestore: backup trovato, dimensione=" + backupDb.length() + " B");

        String dbPath = AppDatabase.getDatabasePath(this);
        File dbFile  = new File(dbPath);
        File dbWal   = new File(dbPath + "-wal");
        File dbShm   = new File(dbPath + "-shm");

        try {
            // Crea la cartella databases/ se non esiste (primo avvio dopo reinstall)
            File parent = dbFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
                Log.d(TAG, "applyPendingRestore: cartella databases/ creata");
            }

            // Rimuovi lo stato SQLite precedente
            if (dbWal.exists()) { dbWal.delete(); Log.d(TAG, "wal eliminato"); }
            if (dbShm.exists()) { dbShm.delete(); Log.d(TAG, "shm eliminato"); }

            // Ripristina il file principale .db
            BackupWorker.copyFile(backupDb, dbFile);
            Log.i(TAG, "applyPendingRestore: .db copiato (" + dbFile.length() + " B)");

            // Ripristina anche il .db-wal del backup (se esiste)
            File backupWal = new File(backupPath + "-wal");
            if (backupWal.exists() && backupWal.length() > 0) {
                BackupWorker.copyFile(backupWal, dbWal);
                Log.i(TAG, "applyPendingRestore: .db-wal copiato (" + dbWal.length() + " B)");
            } else {
                Log.d(TAG, "applyPendingRestore: nessun .db-wal nel backup");
            }

            // Verifica: apri il DB ripristinato con SQLite grezzo e conta le righe
            int count = BackupWorker.countTableRows(dbFile, "grossisti");
            Log.i(TAG, "applyPendingRestore: COMPLETATO — grossisti nel DB: " + count);

            // Salva il conteggio per mostrarlo come Toast in MainActivity
            prefs.edit().putInt(KEY_RESTORE_COUNT, count).commit();

        } catch (Exception e) {
            Log.e(TAG, "applyPendingRestore: ERRORE", e);
            prefs.edit().putInt(KEY_RESTORE_COUNT, -1).commit();
        }
    }

    private void scheduleAutoBackup() {
        PeriodicWorkRequest backupRequest = new PeriodicWorkRequest.Builder(
                BackupWorker.class, 24, TimeUnit.HOURS)
                .setConstraints(new Constraints.Builder()
                        .setRequiresBatteryNotLow(true)
                        .build())
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "auto_backup",
                ExistingPeriodicWorkPolicy.KEEP,
                backupRequest
        );
    }
}
