package com.example.museumsofkyrgyzstan;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.museumsofkyrgyzstan.adapter.MuseumAdapter;
import com.example.museumsofkyrgyzstan.api.RetrofitClient;
import com.example.museumsofkyrgyzstan.model.Museum;
import com.example.museumsofkyrgyzstan.model.MuseumFilter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView textViewNoResults;
    private MuseumAdapter adapter;

    // Элементы фильтрации
    private EditText editTextSearch;
    private Spinner spinnerCity;
    private Spinner spinnerType;
    private Button buttonApplyFilter;
    private Button buttonResetFilter;

    // Данные
    private List<Museum> allMuseums = new ArrayList<>();
    private List<Museum> filteredMuseums = new ArrayList<>();
    private MuseumFilter currentFilter = new MuseumFilter();

    // Списки для фильтров
    private List<String> cities = new ArrayList<>();
    private List<String> museumTypes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация элементов
        initViews();

        // Настройка фильтров
        setupFilterSpinners();

        // Загрузка данных
        loadMuseums();

        // Настройка слушателей
        setupListeners();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewMuseums);
        progressBar = findViewById(R.id.progressBar);
        textViewNoResults = findViewById(R.id.textViewNoResults);

        // Элементы фильтрации
        editTextSearch = findViewById(R.id.editTextSearch);
        spinnerCity = findViewById(R.id.spinnerCity);
        spinnerType = findViewById(R.id.spinnerType);
        buttonApplyFilter = findViewById(R.id.buttonApplyFilter);
        buttonResetFilter = findViewById(R.id.buttonResetFilter);

        // Настройка RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupFilterSpinners() {
        // Базовые значения для фильтров
        cities.add("Все города");
        museumTypes.add("Все типы");
        museumTypes.add("Исторические");
        museumTypes.add("Художественные");
        museumTypes.add("Мемориальные");
        museumTypes.add("Этнографические");
        museumTypes.add("Специализированные");

        // Настройка адаптеров для Spinner
        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, cities);
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCity.setAdapter(cityAdapter);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, museumTypes);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);
    }

    private void setupListeners() {
        // Поиск при вводе текста (с задержкой)
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                // Применяем фильтр с небольшой задержкой
                editTextSearch.postDelayed(() -> {
                    currentFilter.setSearchQuery(s.toString());
                    applyFilter();
                }, 300); // 300ms задержка
            }
        });

        // Выбор города
        spinnerCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCity = (String) parent.getItemAtPosition(position);
                currentFilter.setSelectedCity(selectedCity);
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Выбор типа
        spinnerType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedType = (String) parent.getItemAtPosition(position);
                currentFilter.setSelectedType(selectedType);
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Кнопка применения фильтра (уже не нужна, но оставим)
        buttonApplyFilter.setOnClickListener(v -> applyFilter());

        // Кнопка сброса фильтров
        buttonResetFilter.setOnClickListener(v -> resetFilters());
    }

    private void loadMuseums() {
        progressBar.setVisibility(View.VISIBLE);
        textViewNoResults.setVisibility(View.GONE);

        RetrofitClient.getApiService().getAllMuseums().enqueue(new Callback<List<Museum>>() {
            @Override
            public void onResponse(Call<List<Museum>> call, Response<List<Museum>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    allMuseums = response.body();

                    // Собираем уникальные города из данных
                    extractCitiesFromMuseums();

                    // Первоначальное отображение
                    filteredMuseums = new ArrayList<>(allMuseums);
                    updateMuseumList();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Ошибка загрузки данных", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Museum>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this,
                        "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void extractCitiesFromMuseums() {
        Set<String> uniqueCities = new HashSet<>();
        uniqueCities.add("Все города");

        for (Museum museum : allMuseums) {
            if (museum.getCity() != null && !museum.getCity().isEmpty()) {
                uniqueCities.add(museum.getCity());
            }
        }

        // Обновляем список городов
        cities.clear();
        cities.addAll(uniqueCities);

        // Обновляем адаптер Spinner
        ArrayAdapter<String> cityAdapter = (ArrayAdapter<String>) spinnerCity.getAdapter();
        cityAdapter.notifyDataSetChanged();
    }

    private void applyFilter() {
        if (allMuseums.isEmpty()) return;

        filteredMuseums.clear();

        for (Museum museum : allMuseums) {
            if (currentFilter.matches(museum)) {
                filteredMuseums.add(museum);
            }
        }

        updateMuseumList();
    }

    private void resetFilters() {
        // Сброс текстового поля
        editTextSearch.setText("");

        // Сброс Spinner
        spinnerCity.setSelection(0);
        spinnerType.setSelection(0);

        // Сброс фильтра
        currentFilter = new MuseumFilter();

        // Применяем сброс
        filteredMuseums = new ArrayList<>(allMuseums);
        updateMuseumList();

        Toast.makeText(this, "Фильтры сброшены", Toast.LENGTH_SHORT).show();
    }

    private void updateMuseumList() {
        if (filteredMuseums.isEmpty()) {
            textViewNoResults.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            textViewNoResults.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            if (adapter == null) {
                adapter = new MuseumAdapter(filteredMuseums, museum -> {
                    Intent intent = new Intent(MainActivity.this, MuseumDetailActivity.class);
                    intent.putExtra("MUSEUM_ID", museum.getId());
                    startActivity(intent);
                });
                recyclerView.setAdapter(adapter);
            } else {
                adapter.updateData(filteredMuseums);
            }
        }

        // Показываем количество найденных музеев в заголовке
        String title = "Музеи Кыргызстана";
        if (currentFilter.isActive()) {
            title += " (" + filteredMuseums.size() + " из " + allMuseums.size() + ")";
        }
        setTitle(title);
    }
}