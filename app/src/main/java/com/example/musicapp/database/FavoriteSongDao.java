package com.example.musicapp.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.musicapp.favorites.FavoriteSong;

import java.util.List;

@Dao
public interface FavoriteSongDao {
    @Insert
    void insert(FavoriteSong song);

    @Delete
    void delete(FavoriteSong song);

    @Query("SELECT * FROM favorites")
    List<FavoriteSong> getAllFavorites();

    @Query("SELECT COUNT(*) FROM favorites WHERE path = :path")
    int isFavorite(String path);

    @Query("DELETE FROM favorites WHERE path = :path")
    void deleteByPath(String path);
}
