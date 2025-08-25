package com.example.musicapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.musicapp.activities.MusicPlayerActivity;
import com.example.musicapp.service.MyMediaPlayer;
import com.example.musicapp.R;
import com.example.musicapp.database.AppDatabase;
import com.example.musicapp.database.FavoriteSongDao;
import com.example.musicapp.favorites.FavoriteSong;
import com.example.musicapp.models.AudioModel;

import java.util.ArrayList;
import java.util.concurrent.Executors;

public class MusicListAdapter extends RecyclerView.Adapter<MusicListAdapter.ViewHolder> {

    ArrayList<AudioModel> songsList;
    Context context;
    private FavoriteSongDao favoriteSongDao;

    public MusicListAdapter(ArrayList<AudioModel> songsList, Context context) {
        this.songsList = songsList;
        this.context = context;
        this.favoriteSongDao = AppDatabase.getInstance(context).favoriteSongDao();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recycler_item, parent, false);
        return new MusicListAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(MusicListAdapter.ViewHolder holder, int position) {
        AudioModel songData = songsList.get(position);
        holder.titleTextView.setText(songData.getTitle());

        // Cek apakah lagu ini sudah jadi favorite dari database
        boolean isFavorite = favoriteSongDao.isFavorite(songData.getPath()) > 0;

        // Highlight lagu yang sedang diputar
        if (MyMediaPlayer.currentIndex == position) {
            holder.titleTextView.setTextColor(Color.parseColor("#FF0000"));
        } else {
            holder.titleTextView.setTextColor(Color.parseColor("#000000"));
        }

        // Tampilkan ikon favorite sesuai status
        holder.favoriteButton.setImageResource(
                isFavorite ? R.drawable.baseline_star_24 : R.drawable.baseline_star_border_24
        );

        // Aksi tombol favorite
        holder.favoriteButton.setOnClickListener(v -> {
            Executors.newSingleThreadExecutor().execute(() -> {
                boolean currentStatus = favoriteSongDao.isFavorite(songData.getPath()) > 0;

                if (currentStatus) {
                    favoriteSongDao.deleteByPath(songData.getPath());

                    // Tampilkan Toast untuk Unfavorite
                    ((AppCompatActivity) context).runOnUiThread(() -> {
                        notifyItemChanged(holder.getAdapterPosition());
                        Toast.makeText(context, "Audio dihapus dari favorit", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    favoriteSongDao.insert(new FavoriteSong(songData.getPath(), songData.getTitle(), songData.getDuration()));

                    // Tampilkan Toast untuk Favorite
                    ((AppCompatActivity) context).runOnUiThread(() -> {
                        notifyItemChanged(holder.getAdapterPosition());
                        Toast.makeText(context, "Audio berhasil ditambahkan ke favorit", Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });


        // Aksi ketika item diklik
        holder.itemView.setOnClickListener(v -> {
            MyMediaPlayer.getInstance().reset();
            MyMediaPlayer.currentIndex = position;

            Intent intent = new Intent(context, MusicPlayerActivity.class);
            intent.putExtra("all_songs", songsList);
            intent.putExtra("position", position);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return songsList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public ImageButton favoriteButton;
        TextView titleTextView;
        ImageView iconImageView;

        public ViewHolder(View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.music_title_text);
            iconImageView = itemView.findViewById(R.id.icon_view);
            favoriteButton = itemView.findViewById(R.id.add_favorite_button);
        }
    }
}
