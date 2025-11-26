package com.example.partiekarte;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity(tableName = "Partie")
@TypeConverters(Converters.class)
public class Partie {
    @ColumnInfo(name = "partie_id")
    @PrimaryKey(autoGenerate = true)
    int partie_id;
    @ColumnInfo(name = "game_name")
    private String name;
    private List<String> winnerPlayerList;

    private List<String> playerList;
    private int numOfRounds;

    private Date dateTime=new Date();
    public Partie(String name, List<String> winnerPlayerList, List<String> playerList, int numOfRounds, Date dateTime) {
        this.name = name;
        this.winnerPlayerList = winnerPlayerList;
        this.playerList = playerList;
        this.numOfRounds = numOfRounds;
        this.dateTime = dateTime;
    }
    @Ignore

    public Partie(String name, List<String> winnerPlayerList, List<String> playerList, int numOfRounds) {
        this.name = name;
        this.winnerPlayerList = winnerPlayerList;
        this.playerList = playerList;
        this.numOfRounds = numOfRounds;

    }
    @Ignore
    public Partie(){};
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getWinnerPlayerList() {
        return winnerPlayerList;
    }
    public List<String> getAllPlayerList() {
        return playerList;
    }

    public void setWinnerPlayerList(List<String> winnerPlayerList) {
        this.winnerPlayerList = winnerPlayerList;
    }

    public List<String> getPlayerList() {
        return playerList;
    }

    public void setPlayerList(List<String> playerList) {
        this.playerList = playerList;
    }

    public int getNumOfRounds() {
        return numOfRounds;
    }

    public void setNumOfRounds(int numOfRounds) {
        this.numOfRounds = numOfRounds;
    }

    public Date getDateTime() {
        return dateTime;
    }

    public void setDateTime(Date dateTime) {
        this.dateTime = dateTime;
    }
}