package com.example.musicapp.activities;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.musicapp.service.MyMediaPlayer;
import com.example.musicapp.R;
import com.example.musicapp.favorites.FavoriteSong;
import com.example.musicapp.models.AudioModel;

import java.io.IOException;
import java.util.List;

public class MusicPlayerActivity extends AppCompatActivity {

    private TextView titleText, currentTime, totalTime;
    private SeekBar seekBar;
    private ImageView pausePlay, nextBtn, previousBtn, musicIcon;

    private List<AudioModel> allSongs;
    private List<FavoriteSong> favoriteSongs;
    private int currentIndex = 0;
    private boolean isFavoriteMode = false;

    private Handler handler = new Handler();
    private Runnable updateSeekBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_player);

        titleText = findViewById(R.id.song_title);
        currentTime = findViewById(R.id.current_time);
        totalTime = findViewById(R.id.total_time);
        seekBar = findViewById(R.id.seek_bar);
        pausePlay = findViewById(R.id.pause_play);
        nextBtn = findViewById(R.id.next);
        previousBtn = findViewById(R.id.previous);
        musicIcon = findViewById(R.id.music_icon_big);

        Intent intent = getIntent();
        if (intent.hasExtra("favorites")) {
            isFavoriteMode = true;
            favoriteSongs = (List<FavoriteSong>) intent.getSerializableExtra("favorites");
            currentIndex = intent.getIntExtra("position", 0);
            playFavoriteSong(favoriteSongs.get(currentIndex));
        } else if (intent.hasExtra("all_songs")) {
            isFavoriteMode = false;
            allSongs = (List<AudioModel>) intent.getSerializableExtra("all_songs");
            currentIndex = intent.getIntExtra("position", 0);
            playAllSongs(allSongs.get(currentIndex));
        }

        pausePlay.setOnClickListener(v -> togglePlayPause());

        nextBtn.setOnClickListener(v -> {
            if (isFavoriteMode) {
                currentIndex = (currentIndex + 1) % favoriteSongs.size();
                playFavoriteSong(favoriteSongs.get(currentIndex));
            } else {
                currentIndex = (currentIndex + 1) % allSongs.size();
                playAllSongs(allSongs.get(currentIndex));
            }
        });

        previousBtn.setOnClickListener(v -> {
            if (isFavoriteMode) {
                currentIndex = (currentIndex - 1 + favoriteSongs.size()) % favoriteSongs.size();
                playFavoriteSong(favoriteSongs.get(currentIndex));
            } else {
                currentIndex = (currentIndex - 1 + allSongs.size()) % allSongs.size();
                playAllSongs(allSongs.get(currentIndex));
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && MyMediaPlayer.getInstance() != null) {
                    MyMediaPlayer.getInstance().seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void playAllSongs(AudioModel song) {
        MediaPlayer mediaPlayer = MyMediaPlayer.getInstance();

        if (mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
        }

        mediaPlayer.reset();
        try {
            mediaPlayer.setDataSource(song.getPath());
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (IOException e) {
            e.printStackTrace();
        }

        titleText.setText(song.getTitle());
        totalTime.setText(convertToMMSS(mediaPlayer.getDuration()));
        seekBar.setMax(mediaPlayer.getDuration());

        updateSeekBar = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null) {
                    seekBar.setProgress(mediaPlayer.getCurrentPosition());
                    currentTime.setText(convertToMMSS(mediaPlayer.getCurrentPosition()));
                    handler.postDelayed(this, 1000);
                }
            }
        };
        handler.post(updateSeekBar);

        mediaPlayer.setOnCompletionListener(mp -> nextBtn.performClick());

        pausePlay.setImageResource(R.drawable.baseline_pause_circle_outline_24);
    }

    private void playFavoriteSong(FavoriteSong song) {
        MediaPlayer mediaPlayer = MyMediaPlayer.getInstance();

        if (mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
        }

        mediaPlayer.reset();
        try {
            mediaPlayer.setDataSource(song.path);
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (IOException e) {
            e.printStackTrace();
        }

        titleText.setText(song.title);
        totalTime.setText(convertToMMSS(mediaPlayer.getDuration()));
        seekBar.setMax(mediaPlayer.getDuration());

        updateSeekBar = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null) {
                    seekBar.setProgress(mediaPlayer.getCurrentPosition());
                    currentTime.setText(convertToMMSS(mediaPlayer.getCurrentPosition()));
                    handler.postDelayed(this, 1000);
                }
            }
        };
        handler.post(updateSeekBar);

        mediaPlayer.setOnCompletionListener(mp -> nextBtn.performClick());

        pausePlay.setImageResource(R.drawable.baseline_pause_circle_outline_24);
    }

    private void togglePlayPause() {
        MediaPlayer mediaPlayer = MyMediaPlayer.getInstance();

        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            pausePlay.setImageResource(R.drawable.baseline_play_circle_outline_24);
        } else {
            mediaPlayer.start();
            pausePlay.setImageResource(R.drawable.baseline_pause_circle_outline_24);
        }
    }

    private String convertToMMSS(int duration) {
        int minutes = (duration / 1000) / 60;
        int seconds = (duration / 1000) % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(updateSeekBar);
        // Jangan stop atau release media player di sini agar tetap main di background
    }
}
