package com.example.partiekarte;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PlayerDAO {

    @Insert
    void insertPlayer(Player player);

    @Delete
    void deletePlayer(Player player);

    @Query("SELECT * FROM Player")
    LiveData<List<Player>> getAllPlayers();

    @Query("SELECT * FROM Player WHERE playerUserName = :userName")
    Player getPlayerByUserName(String userName);

    @Query("DELETE FROM Player")
    void deleteAllPlayers();
}