package com.example.museumsofkyrgyzstan.api; // Замените на ваш пакет

import com.example.museumsofkyrgyzstan.model.Museum;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface MuseumApiService {
    // Получить список всех музеев
    @GET("museums")
    Call<List<Museum>> getAllMuseums();

    // Получить подробную информацию об одном музее по ID
    @GET("museums/{id}")
    Call<Museum> getMuseumById(@Path("id") String id);// POST запрос для отправки оценки
    @POST("museums/{id}/ratings")
    Call<RatingResponse> submitRating(
            @Path("id") String museumId,
            @Body RatingRequest ratingRequest
    );

    // Модели для запроса/ответа
    class RatingRequest {
        private int rating;

        public RatingRequest(int rating) {
            this.rating = rating;
        }

        // геттеры/сеттеры
    }

    class RatingResponse {
        private float newAverageRating;
        private int totalRatings;

        // геттеры/сеттеры
    }
}