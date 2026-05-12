package com.unimib.zerogradi.utils;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.unimib.zerogradi.database.AppDatabase;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Worker per il backup automatico del database.
 *
 * STRATEGIA:
 * Copia sia il file .db che il file .db-wal (se presente) nella cartella Download.
 * SQLite ricostruisce lo stato completo del database dai due file insieme,
 * quindi non è necessario chiudere Room o fare un checkpoint.
 *
 * Al ripristino (in ZeroGradiApp.applyPendingRestore), entrambi i file vengono
 * copiati nella posizione originale prima che Room si apra.
 */
public class BackupWorker extends Worker {

    private static final String TAG = "BackupWorker";
    static final String BACKUP_FOLDER = "GestioneInterventi/backup";

    public BackupWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        return performBackup(getApplicationContext()) ? Result.success() : Result.failure();
    }

    // ─── BACKUP ──────────────────────────────────────────────────────────────

    /**
     * Chiude Room (forza il checkpoint WAL automatico alla chiusura), copia il .db,
     * poi Room si riaprirà da sola al prossimo accesso.
     * Quando SQLite chiude l'ultima connessione su un database WAL, esegue sempre
     * un checkpoint completo: il .db risultante è autosufficiente.
     */
    public static boolean performBackup(Context context) {
        try {
            String dbPath = AppDatabase.getDatabasePath(context);
            File dbFile = new File(dbPath);
            if (!dbFile.exists()) {
                Log.w(TAG, "DB non trovato: " + dbPath);
                return false;
            }

            // Chiudi Room: SQLite fa il checkpoint WAL automaticamente alla chiusura
            AppDatabase.closeAndInvalidate();
            Log.i(TAG, "Room chiuso, checkpoint WAL automatico eseguito");

            File backupDir = new File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    BACKUP_FOLDER
            );
            if (!backupDir.exists() && !backupDir.mkdirs()) {
                Log.e(TAG, "Impossibile creare directory: " + backupDir);
                return false;
            }

            String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File backupDb = new File(backupDir, "backup_" + ts + ".db");

            copyFile(dbFile, backupDb);
            Log.i(TAG, "backup .db: " + backupDb.length() + " B");

            // Copia il WAL solo se è rimasto qualcosa (raro dopo close, ma per sicurezza)
            File walFile = new File(dbPath + "-wal");
            if (walFile.exists() && walFile.length() > 0) {
                copyFile(walFile, new File(backupDb.getPath() + "-wal"));
                Log.i(TAG, "backup .db-wal residuo: " + walFile.length() + " B");
            }

            // Verifica che il backup contenga effettivamente dati
            int grossisti = countTableRows(backupDb, "grossisti");
            Log.i(TAG, "Verifica backup: " + grossisti + " grossisti nel file copiato");

            cleanOldBackups(backupDir, 5);
            Log.i(TAG, "Backup completato: " + backupDb.getAbsolutePath());
            return true;

        } catch (IOException e) {
            Log.e(TAG, "Errore backup", e);
            return false;
        }
    }

    /** Apre un file .db con SQLite grezzo e conta le righe di una tabella. */
    public static int countTableRows(File dbFile, String table) {
        try (android.database.sqlite.SQLiteDatabase raw =
                     android.database.sqlite.SQLiteDatabase.openDatabase(
                             dbFile.getAbsolutePath(), null,
                             android.database.sqlite.SQLiteDatabase.OPEN_READONLY)) {
            try (android.database.Cursor c = raw.rawQuery(
                    "SELECT COUNT(*) FROM " + table, null)) {
                if (c.moveToFirst()) return c.getInt(0);
            }
        } catch (Exception e) {
            Log.w(TAG, "countTableRows(" + table + "): " + e.getMessage());
        }
        return -1;
    }

    // ─── QUERY ───────────────────────────────────────────────────────────────

    /** Tutti i backup disponibili, ordinati dal più recente. Solo file .db (non .db-wal). */
    public static File[] getAllBackups(Context context) {
        File backupDir = new File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                BACKUP_FOLDER
        );
        if (!backupDir.exists()) return new File[0];
        File[] backups = backupDir.listFiles((dir, name) ->
                name.endsWith(".db") && !name.endsWith(".db-wal"));
        if (backups == null || backups.length == 0) return new File[0];
        java.util.Arrays.sort(backups, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        return backups;
    }

    public static boolean hasBackup(Context context) {
        return getAllBackups(context).length > 0;
    }

    public static String getLastBackupDate(Context context) {
        File[] backups = getAllBackups(context);
        if (backups.length == 0) return null;
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date(backups[0].lastModified()));
    }

    // ─── UTILITY ─────────────────────────────────────────────────────────────

    public static void copyFile(File src, File dst) throws IOException {
        try (FileChannel in  = new FileInputStream(src).getChannel();
             FileChannel out = new FileOutputStream(dst).getChannel()) {
            in.transferTo(0, in.size(), out);
            out.force(true); // garantisce flush su disco
        }
    }

    private static void cleanOldBackups(File dir, int max) {
        File[] backups = dir.listFiles((d, name) ->
                name.startsWith("backup_") && name.endsWith(".db") && !name.endsWith(".db-wal"));
        if (backups == null || backups.length <= max) return;
        java.util.Arrays.sort(backups, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        for (int i = max; i < backups.length; i++) {
            backups[i].delete();
            new File(backups[i].getPath() + "-wal").delete(); // elimina anche il WAL abbinato
        }
    }
}
