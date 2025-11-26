package com.example.partiekarte;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Player")
public class Player {
    @PrimaryKey
    @ColumnInfo(name = "playerUserName")
    @NonNull

    private String userName;
    @ColumnInfo(name = "playerName")
    private String name;
    @ColumnInfo(name = "playerLastName")
    private String lastName;

    private int partiesCount;
    private int partiesWinCount;
    private int lastGame;

    public int getLastGame() {
        return lastGame;
    }

    public void setLastGame(int lastGame) {
        this.lastGame = lastGame;
    }

    public int getPartiesWinCount() {
        return partiesWinCount;
    }

    public void setPartiesWinCount(int partiesWinCount) {
        this.partiesWinCount = partiesWinCount;
    }

    public int getPartiesCount() {
        return partiesCount;
    }

    public void setPartiesCount(int partiesCount) {
        this.partiesCount = partiesCount;
    }

    public Player(String userName, String name, String lastName) {
        this.userName = userName;
        this.name = name;
        this.lastName = lastName;
    }


    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
}
