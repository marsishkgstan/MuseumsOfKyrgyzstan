package com.example.museumsofkyrgyzstan.model; // Замените на ваш пакет

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Museum {
    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;
    @SerializedName("rating")
    private float rating = 0.0f;  // Средний рейтинг

    @SerializedName("rating_count")
    private int ratingCount = 0;  // Количество оценок

    // Геттеры и сеттеры
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }
    @SerializedName("city")
    private String city;

    @SerializedName("address")
    private String address;

    @SerializedName("description")
    private String description;

    @SerializedName("opening_hours")
    private String openingHours;

    @SerializedName("ticket_price")
    private String ticketPrice;

    @SerializedName("cover_image")
    private String coverImageUrl;

    @SerializedName("exhibits")
    private List<Exhibit> exhibits;

    // Конструктор, геттеры и сеттеры (Generate -> Constructor & Getter/Setter)
    public Museum(String id, String name, String city, String address, String description, String openingHours, String ticketPrice, String coverImageUrl, List<Exhibit> exhibits) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.address = address;
        this.description = description;
        this.openingHours = openingHours;
        this.ticketPrice = ticketPrice;
        this.coverImageUrl = coverImageUrl;
        this.exhibits = exhibits;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(String openingHours) {
        this.openingHours = openingHours;
    }

    public String getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(String ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public List<Exhibit> getExhibits() {
        return exhibits;
    }

    public void setExhibits(List<Exhibit> exhibits) {
        this.exhibits = exhibits;
    }
    // ... геттеры и сеттеры ...
}