package com.example.partiekarte;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Player.class, Partie.class, StringEntity.class}, version = 7, exportSchema = false)
public abstract class PartieDatabase extends RoomDatabase {
    // Define DAO methods
    public abstract PlayerDAO playerDAO();
    public abstract PartieDAO partieDAO();
    public abstract StringEntityDAO stringEntityDAO(); // Corrected method name

    // Singleton pattern to ensure only one instance of the database is created
    private static volatile PartieDatabase INSTANCE;

    public static PartieDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (PartieDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    PartieDatabase.class, "PartieDatabase")
                            // Add migration if needed
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4,MIGRATION_4_5,MIGRATION_5_6,MIGRATION_6_7)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    // Migration strategies if needed
    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Perform migration logic here
        }
    };

    private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Perform migration logic here
        }
    };

    private static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Perform migration logic here
            // Add a new column to the Player table
            database.execSQL("ALTER TABLE Player ADD COLUMN partiesWinCount INTEGER NOT NULL DEFAULT 0");
        }
    };
    private static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Perform migration logic here for upgrading from version 4 to version 5
            database.execSQL("CREATE TABLE IF NOT EXISTS `strings` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `stringValue` TEXT)");

        }
    };
    private static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Perform migration logic here for upgrading from version 5 to version 6
            database.execSQL("ALTER TABLE strings ADD COLUMN isHidden INTEGER DEFAULT 0"); // Allow null values by omitting NOT NULL

        }
    };
    private static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Perform migration logic here for upgrading from version 5 to version 6
            database.execSQL("ALTER TABLE Player ADD COLUMN lastGame INTEGER NOT NULL DEFAULT 10000"); // Allow null values by omitting NOT NULL

        }
    };
}