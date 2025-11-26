package com.example.partiekarte;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;
@Dao
public interface PartieDAO {

    @Insert
    void insertPartieWithDateTime(Partie partie);
    @Update
    public void updatePartie(Partie partie);
    @Delete
    public void deletePartie(Partie partie);
    @Query("DELETE FROM partie")
    void deleteAllParties();
    @Query("select * from Partie")
    LiveData<List<Partie>> getAllParties();
    @Query("select * from partie where partie_id==:partie_id")

    public Partie getPartie(int partie_id);

}