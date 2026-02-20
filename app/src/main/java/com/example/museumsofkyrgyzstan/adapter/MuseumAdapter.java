package com.example.museumsofkyrgyzstan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.museumsofkyrgyzstan.R;
import com.example.museumsofkyrgyzstan.model.Museum;
import java.util.List;

public class MuseumAdapter extends RecyclerView.Adapter<MuseumAdapter.MuseumViewHolder> {
    private List<Museum> museumList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Museum museum);
    }

    public MuseumAdapter(List<Museum> museumList, OnItemClickListener listener) {
        this.museumList = museumList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MuseumViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_museum, parent, false);
        return new MuseumViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MuseumViewHolder holder, int position) {
        Museum museum = museumList.get(position);

        holder.textViewName.setText(museum.getName());

        // Отображаем город и тип музея
        String cityText = museum.getCity();
        String museumType = determineMuseumType(museum.getName());
        holder.textViewCity.setText(cityText + " • " + museumType);

        holder.textViewHours.setText("Часы: " + museum.getOpeningHours());

        // Загрузка изображения с помощью Glide
        Glide.with(holder.itemView.getContext())
                .load(museum.getCoverImageUrl())
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_error)
                .into(holder.imageViewCover);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(museum);
            }
        });
    }

    @Override
    public int getItemCount() {
        return museumList == null ? 0 : museumList.size();
    }

    public void updateData(List<Museum> newMuseumList) {
        museumList = newMuseumList;
        notifyDataSetChanged();
    }

    // Метод для определения типа музея
    private String determineMuseumType(String museumName) {
        if (museumName == null) return "Музей";

        String name = museumName.toLowerCase();

        if (name.contains("истори")) return "Исторический";
        if (name.contains("худож") || name.contains("искусств") || name.contains("изобразительн"))
            return "Художественный";
        if (name.contains("мемориал") || name.contains("фрунзе") || name.contains("айтматов"))
            return "Мемориальный";
        if (name.contains("этнограф") || name.contains("краевед"))
            return "Этнографический";
        if (name.contains("железнодорож") || name.contains("археолог") || name.contains("манас"))
            return "Специализированный";

        return "Музей";
    }

    static class MuseumViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewCover;
        TextView textViewName;
        TextView textViewCity;
        TextView textViewHours;

        public MuseumViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewCover = itemView.findViewById(R.id.imageViewMuseumCover);
            textViewName = itemView.findViewById(R.id.textViewMuseumName);
            textViewCity = itemView.findViewById(R.id.textViewMuseumCity);
            textViewHours = itemView.findViewById(R.id.textViewMuseumHours);
        }
    }
}