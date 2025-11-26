package com.example.partiekarte;

import android.annotation.SuppressLint;
import android.database.Cursor;

import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

public class MigrationFrom1To2 extends Migration {

    public MigrationFrom1To2() {
        // Define the migration from version 1 to version 2
        super(1, 2);
    }

    @Override
    public void migrate(@NonNull SupportSQLiteDatabase database) {
        // Create the Player table if it doesn't exist
        database.execSQL("CREATE TABLE IF NOT EXISTS Player (playerUserName TEXT NOT NULL PRIMARY KEY, playerName TEXT, playerLastName TEXT)");

        // Add column playerName to the Player table if it doesn't exist
        Cursor cursor = database.query("PRAGMA table_info(Player)");
        boolean playerNameExists = false;
        if (cursor != null) {
            while (cursor.moveToNext()) {
                @SuppressLint("Range") String columnName = cursor.getString(cursor.getColumnIndex("name"));
                if ("playerName".equals(columnName)) {
                    playerNameExists = true;
                    break;
                }
            }
            cursor.close();
        }
        if (!playerNameExists) {
            database.execSQL("ALTER TABLE Player ADD COLUMN playerName TEXT");
        }

        // Add column playerLastName to the Player table if it doesn't exist
        cursor = database.query("PRAGMA table_info(Player)");
        boolean playerLastNameExists = false;
        if (cursor != null) {
            while (cursor.moveToNext()) {
                @SuppressLint("Range") String columnName = cursor.getString(cursor.getColumnIndex("name"));
                if ("playerLastName".equals(columnName)) {
                    playerLastNameExists = true;
                    break;
                }
            }
            cursor.close();
        }
        if (!playerLastNameExists) {
            database.execSQL("ALTER TABLE Player ADD COLUMN playerLastName TEXT");
        }

        // Additional migrations if needed
    }}