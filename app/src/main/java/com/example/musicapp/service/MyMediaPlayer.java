package com.example.musicapp.service;

import android.media.MediaPlayer;

public class MyMediaPlayer {
    public static MediaPlayer mediaPlayer;
    public static int currentIndex = 0;  // Menambahkan currentIndex untuk menandai lagu yang sedang diputar

    public static MediaPlayer getInstance() {
        if (mediaPlayer == null) {
            mediaPlayer = new MediaPlayer();
        }
        return mediaPlayer;
    }

    public static void reset() {
        if (mediaPlayer != null) {
            mediaPlayer.reset();
        }
    }

    public static void release() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
