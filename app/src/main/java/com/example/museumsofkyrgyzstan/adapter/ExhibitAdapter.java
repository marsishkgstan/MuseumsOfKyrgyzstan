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
import com.example.museumsofkyrgyzstan.model.Exhibit;
import java.util.List;

public class ExhibitAdapter extends RecyclerView.Adapter<ExhibitAdapter.ExhibitViewHolder> {
    private List<Exhibit> exhibitList;

    public ExhibitAdapter(List<Exhibit> exhibitList) {
        this.exhibitList = exhibitList;
    }

    @NonNull
    @Override
    public ExhibitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exhibit, parent, false);
        return new ExhibitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExhibitViewHolder holder, int position) {
        Exhibit exhibit = exhibitList.get(position);

        // Устанавливаем текст
        holder.textViewTitle.setText(exhibit.getTitle());
        holder.textViewDescription.setText(exhibit.getDescription());

        // Загружаем изображение экспоната
        String imageUrl = exhibit.getImageUrl();

        if (imageUrl != null && !imageUrl.isEmpty()) {
            // Загружаем картинку с помощью Glide
            Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_placeholder)  // Заглушка при загрузке
                    .error(R.drawable.ic_error)              // Если ошибка
                    .centerCrop()
                    .into(holder.imageViewExhibit);
        } else {
            // Если URL пустой, показываем заглушку
            holder.imageViewExhibit.setImageResource(R.drawable.ic_placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return exhibitList == null ? 0 : exhibitList.size();
    }

    // Метод для обновления данных
    public void updateData(List<Exhibit> newExhibitList) {
        exhibitList = newExhibitList;
        notifyDataSetChanged();
    }

    // Вложенный класс ViewHolder
    static class ExhibitViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewExhibit;
        TextView textViewTitle;
        TextView textViewDescription;

        public ExhibitViewHolder(@NonNull View itemView) {
            super(itemView);
            // Находим все элементы по ID
            imageViewExhibit = itemView.findViewById(R.id.imageViewExhibit);
            textViewTitle = itemView.findViewById(R.id.textViewExhibitTitle);
            textViewDescription = itemView.findViewById(R.id.textViewExhibitDescription);
        }
    }
}