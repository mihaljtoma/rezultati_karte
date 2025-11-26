package com.example.partiekarte;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "strings")
public class StringEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String stringValue;
    private Integer isHidden=0; // Change Boolean to Integer

    public Integer getIsHidden() {
        return isHidden;
    }

    public void setIsHidden(Integer isHidden) {
        this.isHidden = isHidden;
    }

    public StringEntity(String stringValue) {
        this.stringValue = stringValue;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStringValue() {
        return stringValue;
    }

    public void setStringValue(String stringValue) {
        this.stringValue = stringValue;
    }



    // Rest of the class implementation...
    }
