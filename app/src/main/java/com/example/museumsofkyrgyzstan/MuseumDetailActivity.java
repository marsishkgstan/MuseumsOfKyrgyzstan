package com.example.museumsofkyrgyzstan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.museumsofkyrgyzstan.adapter.ExhibitAdapter;
import com.example.museumsofkyrgyzstan.api.RetrofitClient;
import com.example.museumsofkyrgyzstan.model.Exhibit;
import com.example.museumsofkyrgyzstan.model.Museum;
import com.example.museumsofkyrgyzstan.view.RatingBarView;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MuseumDetailActivity extends AppCompatActivity {

    // Элементы для основной информации музея
    private ImageView imageViewCover;
    private TextView textViewName;
    private TextView textViewCity;
    private TextView textViewAddress;
    private TextView textViewHours;
    private TextView textViewPrice;
    private TextView textViewDescription;

    // Элементы для списка экспонатов
    private TextView textViewExhibitsTitle;
    private RecyclerView recyclerViewExhibits;
    private ExhibitAdapter exhibitAdapter;

    // Элементы для рейтинга
    private RatingBarView ratingBarView;
    private Button buttonSubmitRating;
    private TextView textViewAverageRating;
    private TextView textViewRatingMessage;

    // Кнопка назад
    private Button buttonBack;

    // Данные
    private int userRating = 0;
    private String currentMuseumId;
    private Museum currentMuseum;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_museum_detail);

        // 1. Находим все элементы по их ID
        findViews();

        // 2. Настраиваем кнопку "Назад"
        setupBackButton();

        // 3. Получаем и загружаем данные музея
        loadMuseumData();
    }

    // Метод для поиска всех View элементов
    private void findViews() {
        // Основная информация музея
        imageViewCover = findViewById(R.id.imageViewDetailCover);
        textViewName = findViewById(R.id.textViewDetailName);
        textViewCity = findViewById(R.id.textViewDetailCity);
        textViewAddress = findViewById(R.id.textViewDetailAddress);
        textViewHours = findViewById(R.id.textViewDetailHours);
        textViewPrice = findViewById(R.id.textViewDetailPrice);
        textViewDescription = findViewById(R.id.textViewDetailDescription);

        // Элементы для экспонатов
        textViewExhibitsTitle = findViewById(R.id.textViewExhibitsTitle);
        recyclerViewExhibits = findViewById(R.id.recyclerViewExhibits);

        // Элементы для рейтинга
        textViewAverageRating = findViewById(R.id.textViewAverageRating);
        ratingBarView = findViewById(R.id.ratingBarView);
        buttonSubmitRating = findViewById(R.id.buttonSubmitRating);
        textViewRatingMessage = findViewById(R.id.textViewRatingMessage);

        // Кнопка
        buttonBack = findViewById(R.id.buttonBack);

        // Настраиваем RecyclerView для экспонатов
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerViewExhibits.setLayoutManager(layoutManager);
    }

    // Метод для настройки кнопки "Назад"
    private void setupBackButton() {
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Закрываем текущую Activity и возвращаемся на главный экран
                finish();
            }
        });
    }

    // Метод для загрузки данных музея
    private void loadMuseumData() {
        // Получаем ID музея из Intent
        Intent intent = getIntent();

        if (intent != null && intent.hasExtra("MUSEUM_ID")) {
            String museumId = intent.getStringExtra("MUSEUM_ID");
            currentMuseumId = museumId;

            // Показываем сообщение о загрузке
            textViewName.setText("Загрузка...");

            // Делаем запрос к API
            loadMuseumFromApi(museumId);
        } else {
            // Если ID нет, показываем ошибку
            Toast.makeText(this, "Ошибка: не передан ID музея", Toast.LENGTH_SHORT).show();
            finish(); // Закрываем экран
        }
    }

    // Метод для загрузки данных с API
    private void loadMuseumFromApi(String museumId) {
        // Делаем запрос к API по ID музея
        RetrofitClient.getApiService().getMuseumById(museumId).enqueue(new Callback<Museum>() {
            @Override
            public void onResponse(Call<Museum> call, Response<Museum> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Получаем данные музея
                    currentMuseum = response.body();

                    // Отображаем данные
                    displayMuseumData(currentMuseum);
                } else {
                    // Ошибка при загрузке
                    Toast.makeText(MuseumDetailActivity.this,
                            "Ошибка загрузки данных музея", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Call<Museum> call, Throwable t) {
                // Ошибка сети
                Toast.makeText(MuseumDetailActivity.this,
                        "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    // Метод для отображения данных музея
    private void displayMuseumData(Museum museum) {
        // 1. Загружаем основное изображение музея
        if (museum.getCoverImageUrl() != null && !museum.getCoverImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(museum.getCoverImageUrl())
                    .placeholder(R.drawable.ic_placeholder)
                    .error(android.R.drawable.ic_menu_report_image)
                    .centerCrop()
                    .into(imageViewCover);
        } else {
            // Если нет картинки, показываем заглушку
            imageViewCover.setImageResource(R.drawable.ic_placeholder);
        }

        // 2. Устанавливаем текстовые данные
        textViewName.setText(museum.getName());
        textViewCity.setText("Город: " + museum.getCity());
        textViewAddress.setText("Адрес: " + museum.getAddress());
        textViewHours.setText("Часы работы: " + museum.getOpeningHours());
        textViewPrice.setText("Стоимость билета: " + museum.getTicketPrice() + " сом");
        textViewDescription.setText(museum.getDescription());

        // 3. Устанавливаем заголовок окна
        setTitle(museum.getName());

        // 4. Отображаем экспонаты, если они есть
        List<Exhibit> exhibits = museum.getExhibits();
        displayExhibits(exhibits);

        // 5. Настраиваем систему рейтинга
        setupRatingSystem(museum);
    }

    // Метод для отображения списка экспонатов
    private void displayExhibits(List<Exhibit> exhibits) {
        if (exhibits != null && exhibits.size() > 0) {
            // Показываем заголовок
            textViewExhibitsTitle.setVisibility(View.VISIBLE);
            textViewExhibitsTitle.setText("Экспонаты (" + exhibits.size() + "):");

            // Показываем RecyclerView
            recyclerViewExhibits.setVisibility(View.VISIBLE);

            // Создаем и настраиваем адаптер
            exhibitAdapter = new ExhibitAdapter(exhibits);
            recyclerViewExhibits.setAdapter(exhibitAdapter);

        } else {
            // Скрываем, если экспонатов нет
            textViewExhibitsTitle.setVisibility(View.GONE);
            recyclerViewExhibits.setVisibility(View.GONE);
        }
    }

    // Метод для настройки системы рейтинга
    private void setupRatingSystem(Museum museum) {
        // Получаем рейтинг из музея (если есть в API)
        float averageRating = museum.getRating() > 0 ? museum.getRating() : 4.2f;
        int ratingCount = museum.getRatingCount() > 0 ? museum.getRatingCount() : 0;
        displayFractionalRating(averageRating);
        // Отображаем средний рейтинг
        updateRatingDisplay(averageRating, ratingCount);

        // Настраиваем слушатель для рейтинг-бара
        ratingBarView.setOnRatingChangedListener(new RatingBarView.OnRatingChangedListener() {
            @Override
            public void onRatingChanged(int rating) {
                userRating = rating;
                // Показываем кнопку отправки
                buttonSubmitRating.setVisibility(View.VISIBLE);
                textViewRatingMessage.setVisibility(View.GONE);
            }
        });

        // Настраиваем кнопку отправки рейтинга
        buttonSubmitRating.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitRating(userRating);
            }
        });

        // Проверяем, оценивал ли уже пользователь этот музей
        checkIfUserRated(museum.getId());
    }

    // Метод для обновления отображения рейтинга
    private void updateRatingDisplay(float averageRating, int ratingCount) {
        String ratingText = String.format("Средняя оценка: %.1f (%d оценок)",
                averageRating, ratingCount);
        textViewAverageRating.setText(ratingText);
    }

    // Метод для отправки оценки
    private void submitRating(int rating) {
        if (rating == 0) {
            Toast.makeText(this, "Выберите оценку от 1 до 5 звезд", Toast.LENGTH_SHORT).show();
            return;
        }

        // Сохраняем оценку локально
        saveRatingLocally(rating);

        // Показываем сообщение об успехе
        textViewRatingMessage.setText("Спасибо! Ваша оценка: " + rating + " звезд");
        textViewRatingMessage.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        textViewRatingMessage.setVisibility(View.VISIBLE);

        // Скрываем кнопку
        buttonSubmitRating.setVisibility(View.GONE);

        // Делаем рейтинг-бар неактивным
        ratingBarView.setEditable(false);

        // Обновляем средний рейтинг (локально)
        updateLocalAverageRating(rating);

        // Здесь можно добавить отправку на сервер:
        // sendRatingToServer(rating);
    }

    // Локальное сохранение оценки в SharedPreferences
    private void saveRatingLocally(int rating) {
        SharedPreferences prefs = getSharedPreferences("MuseumRatings", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("museum_" + currentMuseumId, rating);
        editor.apply();
    }

    // Проверка, оценивал ли пользователь уже этот музей
    private void checkIfUserRated(String museumId) {
        SharedPreferences prefs = getSharedPreferences("MuseumRatings", MODE_PRIVATE);
        int savedRating = prefs.getInt("museum_" + museumId, 0);

        if (savedRating > 0) {
            // Пользователь уже оценивал
            userRating = savedRating;
            ratingBarView.setRating(savedRating);
            ratingBarView.setEditable(false);

            textViewRatingMessage.setText("Вы уже оценили этот музей: " + savedRating + " звезд");
            textViewRatingMessage.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
            textViewRatingMessage.setVisibility(View.VISIBLE);

            buttonSubmitRating.setVisibility(View.GONE);
        } else {
            // Можно оценить
            ratingBarView.setEditable(true);
            buttonSubmitRating.setVisibility(View.GONE);
        }
    }

    // Обновление среднего рейтинга (локально)
    private void updateLocalAverageRating(int newRating) {
        // Парсим текущий текст рейтинга
        String currentText = textViewAverageRating.getText().toString();

        try {
            // Ищем числа в строке "Средняя оценка: X.X (Y оценок)"
            String[] parts = currentText.split("[\\(\\)]");

            if (parts.length >= 2) {
                // Извлекаем текущий средний рейтинг
                String avgPart = parts[0].replace("Средняя оценка:", "").trim();
                float currentAvg = Float.parseFloat(avgPart);

                // Извлекаем количество оценок
                String countPart = parts[1].replace("оценок", "").trim();
                int currentCount = Integer.parseInt(countPart);

                // Рассчитываем новый средний
                float newAverage = ((currentAvg * currentCount) + newRating) / (currentCount + 1);

                // Обновляем отображение
                updateRatingDisplay(newAverage, currentCount + 1);
            }
        } catch (Exception e) {
            // Если парсинг не удался, используем значения по умолчанию
            updateRatingDisplay(newRating, 1);
        }
    }
    // Метод для отображения дробного рейтинга
    private void displayFractionalRating(float rating) {
        int fullStars = (int) rating;  // Целая часть (полные звезды)
        boolean hasHalfStar = (rating - fullStars) >= 0.5f;  // Есть ли половинка

        // Устанавливаем полные звезды
        for (int i = 1; i <= fullStars; i++) {
            setStarImage(i, R.drawable.ic_star_filled);
        }

        // Устанавливаем половинную звезду если есть
        if (hasHalfStar && fullStars < 5) {
            setStarImage(fullStars + 1, R.drawable.ic_star_half);
        }

        // Остальные звезды - пустые
        for (int i = fullStars + (hasHalfStar ? 2 : 1); i <= 5; i++) {
            setStarImage(i, R.drawable.ic_star_border);
        }
    }

    // Вспомогательный метод для установки изображения звезды
    private void setStarImage(int starNumber, int drawableId) {
        switch (starNumber) {
            case 1:
                ratingBarView.findViewById(R.id.star1).setBackgroundResource(drawableId);
                break;
            case 2:
                ratingBarView.findViewById(R.id.star2).setBackgroundResource(drawableId);
                break;
            case 3:
                ratingBarView.findViewById(R.id.star3).setBackgroundResource(drawableId);
                break;
            case 4:
                ratingBarView.findViewById(R.id.star4).setBackgroundResource(drawableId);
                break;
            case 5:
                ratingBarView.findViewById(R.id.star5).setBackgroundResource(drawableId);
                break;
        }
    }
    // Метод для отправки оценки на сервер (заготовка)
    private void sendRatingToServer(int rating) {
        // TODO: Реализовать отправку на MockAPI
        // RetrofitClient.getApiService().submitRating(currentMuseumId, new RatingRequest(rating))
        //     .enqueue(new Callback<RatingResponse>() { ... });

        Toast.makeText(this, "Оценка отправлена на сервер", Toast.LENGTH_SHORT).show();
    }
}