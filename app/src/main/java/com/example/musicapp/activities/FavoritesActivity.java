package com.example.musicapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.musicapp.favorites.FavoriteSong;
import com.example.musicapp.database.FavoriteSongDao;
import com.example.musicapp.adapters.FavoritesAdapter;
import com.example.musicapp.service.PlayerService;
import com.example.musicapp.R;
import com.example.musicapp.database.AppDatabase;
import com.example.musicapp.models.AudioModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class FavoritesActivity extends AppCompatActivity implements Serializable {

    private FavoritesAdapter adapter;
    private List<FavoriteSong> allFavorites;
    private FavoriteSongDao favoriteSongDao;
    private RecyclerView recyclerView;
    private TextView noFavoritesText;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        favoriteSongDao = AppDatabase.getInstance(this).favoriteSongDao();
        recyclerView = findViewById(R.id.favorites_recycler_view);
        noFavoritesText = findViewById(R.id.no_favorites_text);
        searchView = findViewById(R.id.searchViewFavorites);

        allFavorites = favoriteSongDao.getAllFavorites();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FavoritesAdapter(new ArrayList<>(allFavorites), this);
        recyclerView.setAdapter(adapter);

        toggleNoFavoritesText();

        Spinner spinnerSort = findViewById(R.id.spinnerSort);

        String[] sortOptions = {"A-Z", "Z-A", "Newest", "Latest"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sortOptions);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sortFavorites(sortOptions[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });



        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                List<FavoriteSong> filtered = allFavorites.stream()
                        .filter(song -> song.title.toLowerCase().contains(newText.toLowerCase()))
                        .collect(Collectors.toList());

                adapter.updateList(filtered);
                toggleNoFavoritesText();
                return true;
            }
        });

        BottomNavigationView nav = findViewById(R.id.bottom_navigation);

// Highlight tab favorites
        nav.setSelectedItemId(R.id.nav_favorites);

        nav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(0, 0); // opsional: hilangkan animasi transisi
                return true;
            } else if (item.getItemId() == R.id.nav_favorites) {
                // Sudah di FavoritesActivity, tidak perlu pindah
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        allFavorites = favoriteSongDao.getAllFavorites();
        adapter.updateList(new ArrayList<>(allFavorites));
        toggleNoFavoritesText();
    }


    private void sortFavorites(String criteria) {
        List<FavoriteSong> sortedList = new ArrayList<>(allFavorites); // salin data

        switch (criteria) {
            case "A-Z":
                sortedList.sort(Comparator.comparing(f -> f.title.toLowerCase()));
                break;
            case "Z-A":
                sortedList.sort((f1, f2) -> f2.title.toLowerCase().compareTo(f1.title.toLowerCase()));
                break;
            case "Newest":
                sortedList.sort((f1, f2) -> Long.compare(f2.id, f1.id)); // asumsi ID bertambah sesuai urutan insert
                break;
            case "Latest":
                sortedList.sort(Comparator.comparingLong(f -> f.id)); // asumsi ID lama = urutan lama
                break;
        }

        adapter.updateList(sortedList);
        toggleNoFavoritesText();
    }


    private void toggleNoFavoritesText() {
        if (adapter.getItemCount() == 0) {
            noFavoritesText.setVisibility(TextView.VISIBLE);
        } else {
            noFavoritesText.setVisibility(TextView.GONE);
        }
    }

    public void playSelectedFavorites(List<FavoriteSong> favorites, int position) {
        // Konversi FavoriteSong ke AudioModel
        ArrayList<AudioModel> audioList = new ArrayList<>();
        for (FavoriteSong song : favorites) {
            audioList.add(new AudioModel(song.path, song.title, song.duration));
        }

        // Simpan daftar ke MusicPlayerActivity dan mulai player
        Intent intent = new Intent(this, MusicPlayerActivity.class);
        intent.putExtra("all_songs", audioList);
        intent.putExtra("position", position);
        startService(new Intent(this, PlayerService.class)); // Start service supaya bisa latar belakang
        startActivity(intent);
    }

}

