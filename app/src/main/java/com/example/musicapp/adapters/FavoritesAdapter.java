package com.example.musicapp.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.musicapp.favorites.FavoriteSong;
import com.example.musicapp.database.FavoriteSongDao;
import com.example.musicapp.service.MyMediaPlayer;
import com.example.musicapp.R;
import com.example.musicapp.activities.FavoritesActivity;
import com.example.musicapp.database.AppDatabase;

import java.util.List;
import java.util.concurrent.Executors;

public class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder> {

    private List<FavoriteSong> favoriteSongs;
    private Context context;
    private FavoriteSongDao favoriteSongDao;

    public FavoritesAdapter(List<FavoriteSong> favoriteSongs, Context context) {
        this.favoriteSongs = favoriteSongs;
        this.context = context;
        this.favoriteSongDao = AppDatabase.getInstance(context).favoriteSongDao();
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recycler_item, parent, false);
        return new FavoriteViewHolder(view);
    }



    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        FavoriteSong song = favoriteSongs.get(position);
        holder.titleTextView.setText(song.title);

        if (MyMediaPlayer.currentIndex == position) {
            holder.titleTextView.setTextColor(Color.parseColor("#FF0000")); // aktif
        } else {
            holder.titleTextView.setTextColor(Color.parseColor("#000000"));
        }

        holder.favoriteButton.setImageResource(R.drawable.baseline_star_24); // bintang aktif

        holder.titleTextView.setOnClickListener(v -> {
            if (context instanceof FavoritesActivity) {
                ((FavoritesActivity) context).playSelectedFavorites(favoriteSongs, holder.getAdapterPosition());
            }
        });


        // 🔻 Klik ikon bintang = unfavorite
        holder.favoriteButton.setOnClickListener(v -> {
            FavoriteSong removed = favoriteSongs.get(holder.getAdapterPosition());

            Executors.newSingleThreadExecutor().execute(() -> {
                favoriteSongDao.delete(removed);
            });

            favoriteSongs.remove(holder.getAdapterPosition());
            notifyItemRemoved(holder.getAdapterPosition());
            notifyItemRangeChanged(holder.getAdapterPosition(), favoriteSongs.size());

            Toast.makeText(context, "Audio dihapus dari favorit", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return favoriteSongs.size();
    }

    public void updateList(List<FavoriteSong> newList) {
        this.favoriteSongs = newList;
        notifyDataSetChanged();
    }

    public static class FavoriteViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        ImageButton favoriteButton;
        ImageView iconImageView;

        public FavoriteViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.music_title_text);
            favoriteButton = itemView.findViewById(R.id.add_favorite_button);
            iconImageView = itemView.findViewById(R.id.icon_view);
        }
    }
}
