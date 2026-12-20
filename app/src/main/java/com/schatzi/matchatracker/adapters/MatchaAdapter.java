package com.schatzi.matchatracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.schatzi.matchatracker.R;
import com.schatzi.matchatracker.models.Matcha;
import com.schatzi.matchatracker.utils.ImageUtils;

import java.util.List;

public class MatchaAdapter extends RecyclerView.Adapter<MatchaAdapter.MatchaViewHolder> {

    private final List<Matcha> matchas;
    private final OnMatchaClickListener listener;

    public MatchaAdapter(List<Matcha> matchas, OnMatchaClickListener listener) {
        this.matchas = matchas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MatchaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_matcha, parent, false);

        return new MatchaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchaViewHolder holder, int position) {

        Matcha matcha = matchas.get(position);

        holder.name.setText("🍵 " + matcha.getName());
        holder.cafe.setText("☕ " + matcha.getCafe());
        holder.rating.setText("⭐ " + matcha.getRating());
        holder.price.setText("$ " + matcha.getPrice());

        if (matcha.isFavorite()) {
            holder.textFavorite.setVisibility(View.VISIBLE);
        } else {
            holder.textFavorite.setVisibility(View.GONE);
        }

        if (matcha.getLocation() != null && !matcha.getLocation().isEmpty()) {
            holder.textLocation.setVisibility(View.VISIBLE);
            holder.textLocation.setText("📍 " + matcha.getLocation());
        } else {
            holder.textLocation.setVisibility(View.GONE);
        }

        if (matcha.getTags() != null && !matcha.getTags().isEmpty()) {
            holder.textTags.setVisibility(View.VISIBLE);
            holder.textTags.setText("🏷️ " + matcha.getTags());
        } else {
            holder.textTags.setVisibility(View.GONE);
        }

        if (matcha.getImagePath() != null && !matcha.getImagePath().isEmpty()) {
            ImageUtils.loadImage(holder.imageThumbnail, matcha.getImagePath());
            holder.imageThumbnail.setOnClickListener(v -> {
                ImageUtils.showFullImageDialog(v.getContext(), matcha.getImagePath());
            });
        } else {
            holder.imageThumbnail.setVisibility(View.GONE);
            holder.imageThumbnail.setOnClickListener(null);
        }

        holder.itemView.setOnClickListener(v ->
                listener.onMatchaClick(position));
    }

    @Override
    public int getItemCount() {
        return matchas.size();
    }

    static class MatchaViewHolder extends RecyclerView.ViewHolder {

        TextView name;
        TextView cafe;
        TextView textLocation;
        TextView textTags;
        TextView textFavorite;
        TextView rating;
        TextView price;
        ImageView imageThumbnail;

        public MatchaViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.textName);
            cafe = itemView.findViewById(R.id.textCafe);
            textLocation = itemView.findViewById(R.id.textLocation);
            textTags = itemView.findViewById(R.id.textTags);
            textFavorite = itemView.findViewById(R.id.textFavorite);
            rating = itemView.findViewById(R.id.textRating);
            price = itemView.findViewById(R.id.textPrice);
            imageThumbnail = itemView.findViewById(R.id.imageThumbnail);
        }
    }
}
