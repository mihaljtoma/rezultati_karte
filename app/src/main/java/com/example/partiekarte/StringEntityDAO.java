package com.example.partiekarte;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface StringEntityDAO {
    @Insert
    void insertString(StringEntity stringEntity);
    @Update
    public void updateString(StringEntity string);

    @Query("SELECT * FROM strings WHERE id = :id")
    StringEntity getStringById(int id);
    @Delete
    void deleteString(StringEntity string);
    @Query("SELECT * FROM strings")
    LiveData<List<StringEntity>> getAllStrings();
    @Query("DELETE FROM strings")
    void deleteAllStrings();

}