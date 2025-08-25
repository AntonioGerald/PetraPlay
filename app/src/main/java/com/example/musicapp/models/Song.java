package com.example.musicapp.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "songs")
public class Song {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;

    // Add a boolean to track the favorite status
    @ColumnInfo(name = "is_favorite")
    public boolean isFavorite;

    // Constructor
    public Song(String title) {
        this.title = title;
        this.isFavorite = false; // default value is false
    }

    // Getters and setters (optional but good practice)
    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }
}
