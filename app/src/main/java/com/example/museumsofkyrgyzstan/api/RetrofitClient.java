package com.example.museumsofkyrgyzstan.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    // Указываем ваш базовый URL MockAPI
    private static final String BASE_URL = "https://697e16fc97386252a269d4ce.mockapi.io/";
    private static Retrofit retrofit = null;

    public static MuseumApiService getApiService() {
        if (retrofit == null) {
            // Настройка логирования сетевых запросов (для отладки)
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            // Создание экземпляра Retrofit
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create()) // Конвертер JSON в Java-объекты
                    .build();
        }
        return retrofit.create(MuseumApiService.class);
    }
}