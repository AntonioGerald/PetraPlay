package com.example.musicapp.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.musicapp.favorites.FavoriteSong;

@Database(entities = {FavoriteSong.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract FavoriteSongDao favoriteSongDao();

    private static AppDatabase INSTANCE;

    public static synchronized AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "music_app_db")
                    .allowMainThreadQueries()  //debug
                    .build();
        }
        return INSTANCE;
    }
}

