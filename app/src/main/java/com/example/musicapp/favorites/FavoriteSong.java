package com.example.musicapp.favorites;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "favorites")  // Pastikan nama tabel sesuai dengan query
public class FavoriteSong implements Serializable {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String path;
    public String title;
    public String duration;

    public FavoriteSong() {}

    public FavoriteSong(String path, String title, String duration) {
        this.path = path;
        this.title = title;
        this.duration = duration;
    }
}
