package com.example.museumsofkyrgyzstan.model;

public class MuseumFilter {
    private String searchQuery;
    private String selectedCity;
    private String selectedType;

    public MuseumFilter() {
        this.searchQuery = "";
        this.selectedCity = "Все города";
        this.selectedType = "Все типы";
    }

    public MuseumFilter(String searchQuery, String selectedCity, String selectedType) {
        this.searchQuery = searchQuery != null ? searchQuery.toLowerCase() : "";
        this.selectedCity = selectedCity;
        this.selectedType = selectedType;
    }

    // Проверяет, соответствует ли музей фильтру
    public boolean matches(Museum museum) {
        boolean matches = true;

        // Фильтр по поисковому запросу (название или описание)
        if (!searchQuery.isEmpty()) {
            String name = museum.getName() != null ? museum.getName().toLowerCase() : "";
            String description = museum.getDescription() != null ? museum.getDescription().toLowerCase() : "";
            matches = name.contains(searchQuery) || description.contains(searchQuery);
        }

        // Фильтр по городу
        if (matches && !selectedCity.equals("Все города") && !selectedCity.isEmpty()) {
            matches = museum.getCity().equals(selectedCity);
        }

        // Фильтр по типу (определяем по названию музея)
        if (matches && !selectedType.equals("Все типы") && !selectedType.isEmpty()) {
            String museumName = museum.getName().toLowerCase();
            String filterType = selectedType.toLowerCase();

            if (filterType.contains("истори")) {
                matches = museumName.contains("истори") || museumName.contains("археолог");
            } else if (filterType.contains("худож")) {
                matches = museumName.contains("худож") || museumName.contains("искусств") || museumName.contains("изобразительн");
            } else if (filterType.contains("мемориал")) {
                matches = museumName.contains("мемориал") || museumName.contains("фрунзе") || museumName.contains("айтматов");
            } else if (filterType.contains("этнограф")) {
                matches = museumName.contains("этнограф") || museumName.contains("национал");
            } else if (filterType.contains("специализир")) {
                matches = museumName.contains("железнодорож") || museumName.contains("манас");
            }
        }

        return matches;
    }

    // Геттеры и сеттеры
    public String getSearchQuery() { return searchQuery; }
    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery != null ? searchQuery.toLowerCase() : "";
    }

    public String getSelectedCity() { return selectedCity; }
    public void setSelectedCity(String selectedCity) { this.selectedCity = selectedCity; }

    public String getSelectedType() { return selectedType; }
    public void setSelectedType(String selectedType) { this.selectedType = selectedType; }

    // Проверяет, активен ли какой-либо фильтр
    public boolean isActive() {
        return !searchQuery.isEmpty() ||
                !selectedCity.equals("Все города") ||
                !selectedType.equals("Все типы");
    }
}