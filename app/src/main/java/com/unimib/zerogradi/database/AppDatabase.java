package com.unimib.zerogradi.database;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.unimib.zerogradi.database.dao.GrossistaDao;
import com.unimib.zerogradi.database.dao.InterventoDao;
import com.unimib.zerogradi.database.dao.LocaleDao;
import com.unimib.zerogradi.database.dao.MaterialeDao;
import com.unimib.zerogradi.database.entities.GrossistaEntity;
import com.unimib.zerogradi.database.entities.InterventoEntity;
import com.unimib.zerogradi.database.entities.LocaleEntity;
import com.unimib.zerogradi.database.entities.MaterialeEntity;
import com.unimib.zerogradi.database.entities.MaterialeUtilizzatoEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Database Room principale dell'applicazione
 * Versione 1 - tutti i dati salvati localmente
 */
@Database(
        entities = {
                GrossistaEntity.class,
                InterventoEntity.class,
                MaterialeEntity.class,
                MaterialeUtilizzatoEntity.class,
                LocaleEntity.class
        },
        version = 3,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "gestione_interventi.db";
    private static volatile AppDatabase INSTANCE;

    // Thread pool per operazioni database in background
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(4);

    // DAO astratti
    public abstract GrossistaDao grossistaDao();
    public abstract InterventoDao interventoDao();
    public abstract MaterialeDao materialeDao();
    public abstract LocaleDao localeDao();

    // Migrazione 1→2: aggiunge tabella locali (con grossista_id) e colonna locale_id agli interventi
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `locali` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`grossista_id` INTEGER NOT NULL, " +
                    "`nome` TEXT, " +
                    "`indirizzo` TEXT, " +
                    "`note` TEXT, " +
                    "`data_creazione` INTEGER NOT NULL DEFAULT 0, " +
                    "FOREIGN KEY(`grossista_id`) REFERENCES `grossisti`(`id`) ON DELETE CASCADE)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_locali_grossista_id` ON `locali` (`grossista_id`)");
            database.execSQL("ALTER TABLE `interventi` ADD COLUMN `locale_id` INTEGER DEFAULT NULL");
        }
    };

    // Migrazione 2→3: locali diventano catalogo globale (rimuove grossista_id)
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `locali_new` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`nome` TEXT, " +
                    "`indirizzo` TEXT, " +
                    "`note` TEXT, " +
                    "`data_creazione` INTEGER NOT NULL DEFAULT 0)");
            database.execSQL("INSERT INTO `locali_new` " +
                    "SELECT `id`, `nome`, `indirizzo`, `note`, `data_creazione` FROM `locali`");
            database.execSQL("DROP TABLE `locali`");
            database.execSQL("ALTER TABLE `locali_new` RENAME TO `locali`");
        }
    };

    /**
     * Singleton thread-safe del database
     */
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, DATABASE_NAME)
                            .addCallback(sRoomDatabaseCallback)
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Callback chiamato alla prima creazione del database
     * Inserisce i materiali predefiniti
     */
    private static RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                MaterialeDao dao = INSTANCE.materialeDao();
                // Inserisce solo se il db è vuoto
                if (dao.countMateriali() == 0) {
                    dao.insertAllMateriali(getDefaultMateriali());
                }
            });
        }
    };

    /**
     * Lista dei materiali predefiniti
     */
    private static List<MaterialeEntity> getDefaultMateriali() {
        List<MaterialeEntity> list = new ArrayList<>();
        list.add(new MaterialeEntity("Sottobanco",         true, false, "pezzi",  1));
        list.add(new MaterialeEntity("Colonna",            true, false, "pezzi",  2));
        list.add(new MaterialeEntity("Rubinetti",          true, false, "pezzi",  3));
        list.add(new MaterialeEntity("Portamarchi",        true, false, "pezzi",  4));
        list.add(new MaterialeEntity("Riduttore di pressione", true, false, "pezzi", 5));
        list.add(new MaterialeEntity("Piastre",            true, true,  "misura", 6));
        list.add(new MaterialeEntity("Gocciolatoio",       true, false, "pezzi",  7));
        list.add(new MaterialeEntity("Teste di spillatura", true, false, "pezzi", 8));
        list.add(new MaterialeEntity("Tubo alta pressione", true, true, "metri",  9));
        return list;
    }

    /**
     * Chiude il database e invalida il singleton.
     * Chiamare PRIMA di sovrascrivere il file db con un backup.
     */
    public static synchronized void closeAndInvalidate() {
        if (INSTANCE != null) {
            if (INSTANCE.isOpen()) INSTANCE.close();
            INSTANCE = null;
        }
    }

    /**
     * Restituisce il path del file database (usato per il backup)
     */
    public static String getDatabasePath(Context context) {
        return context.getDatabasePath(DATABASE_NAME).getAbsolutePath();
    }
}