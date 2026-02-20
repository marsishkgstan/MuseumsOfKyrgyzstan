package com.example.museumsofkyrgyzstan.model;

import com.google.gson.annotations.SerializedName;

public class Exhibit {
    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("image")  // Добавляем поддержку второго названия поля
    private String image;

    // Конструктор
    public Exhibit(String title, String description, String imageUrl) {
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    // Геттеры и сеттеры
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    // Умный геттер, который возвращает imageUrl ИЛИ image
    public String getImageUrl() {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            return imageUrl;
        } else if (image != null && !image.isEmpty()) {
            return image;
        }
        return ""; // Возвращаем пустую строку, если оба поля пустые
    }

    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}