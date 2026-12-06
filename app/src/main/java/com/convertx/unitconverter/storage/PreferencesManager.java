package com.convertx.unitconverter.storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.convertx.unitconverter.conversion.ConversionEngine;
import com.convertx.unitconverter.model.CategoryType;
import com.convertx.unitconverter.model.FavoritePair;
import com.convertx.unitconverter.model.HistoryEntry;
import com.convertx.unitconverter.model.UnitDefinition;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * SharedPreferences-backed persistence for conversion history, favorite pairs, and user settings.
 */
public final class PreferencesManager {

    private static final String PREFS_NAME = "convertx_preferences";
    private static final String KEY_HISTORY = "conversion_history_json";
    private static final String KEY_FAVORITES = "favorite_pairs_json";
    private static final String KEY_DECIMAL_PRECISION = "decimal_precision";
    private static final String KEY_AUTO_SAVE_HISTORY = "auto_save_history";
    private static final String KEY_ANIMATE_RESULTS = "animate_results";

    private static final int MAX_HISTORY_ITEMS = 100;

    private final SharedPreferences prefs;

    public PreferencesManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // --- Settings ---

    public int getDecimalPrecision() {
        return prefs.getInt(KEY_DECIMAL_PRECISION, ConversionEngine.DEFAULT_PRECISION);
    }

    public void setDecimalPrecision(int precision) {
        int clamped = Math.max(2, Math.min(precision, 8));
        prefs.edit().putInt(KEY_DECIMAL_PRECISION, clamped).apply();
    }

    public boolean isAutoSaveHistoryEnabled() {
        return prefs.getBoolean(KEY_AUTO_SAVE_HISTORY, true);
    }

    public void setAutoSaveHistoryEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_AUTO_SAVE_HISTORY, enabled).apply();
    }

    public boolean isAnimateResultsEnabled() {
        return prefs.getBoolean(KEY_ANIMATE_RESULTS, true);
    }

    public void setAnimateResultsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_ANIMATE_RESULTS, enabled).apply();
    }

    // --- Conversion History ---

    public List<HistoryEntry> getHistory() {
        String raw = prefs.getString(KEY_HISTORY, "[]");
        List<HistoryEntry> entries = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                entries.add(HistoryEntry.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
            // Return whatever valid entries were parsed.
        }
        return entries;
    }

    public void addHistoryEntry(
            CategoryType category,
            UnitDefinition fromUnit,
            UnitDefinition toUnit,
            String inputText,
            String resultText
    ) {
        if (category == null || fromUnit == null || toUnit == null) {
            return;
        }
        String cleanInput = inputText == null ? "" : inputText.trim();
        if (cleanInput.isEmpty()) {
            return;
        }

        List<HistoryEntry> current = getHistory();
        // Avoid duplicate consecutive identical entries
        if (!current.isEmpty()) {
            HistoryEntry top = current.get(0);
            if (top.getCategory() == category
                    && top.getFromUnitId().equals(fromUnit.getId())
                    && top.getToUnitId().equals(toUnit.getId())
                    && top.getInputText().equals(cleanInput)
                    && top.getResultText().equals(resultText)) {
                return;
            }
        }

        HistoryEntry newEntry = new HistoryEntry(
                UUID.randomUUID().toString(),
                category,
                fromUnit.getId(),
                fromUnit.getSymbol(),
                toUnit.getId(),
                toUnit.getSymbol(),
                cleanInput,
                resultText,
                System.currentTimeMillis()
        );
        current.add(0, newEntry);
        if (current.size() > MAX_HISTORY_ITEMS) {
            current = new ArrayList<>(current.subList(0, MAX_HISTORY_ITEMS));
        }
        saveHistory(current);
    }

    public void removeHistoryEntry(String id) {
        List<HistoryEntry> current = getHistory();
        List<HistoryEntry> updated = new ArrayList<>();
        for (HistoryEntry entry : current) {
            if (!entry.getId().equals(id)) {
                updated.add(entry);
            }
        }
        saveHistory(updated);
    }

    public void clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply();
    }

    private void saveHistory(List<HistoryEntry> entries) {
        JSONArray array = new JSONArray();
        for (HistoryEntry entry : entries) {
            try {
                array.put(entry.toJson());
            } catch (JSONException ignored) {
                // Skip malformed entry.
            }
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply();
    }

    // --- Favorites ---

    public List<FavoritePair> getFavorites() {
        String raw = prefs.getString(KEY_FAVORITES, "[]");
        List<FavoritePair> favorites = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                favorites.add(FavoritePair.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
            // Return parsed items.
        }
        return favorites;
    }

    public boolean isFavorite(CategoryType category, String fromUnitId, String toUnitId) {
        String targetKey = FavoritePair.buildKey(category, fromUnitId, toUnitId);
        for (FavoritePair pair : getFavorites()) {
            if (pair.getKey().equals(targetKey)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Toggles a favorite unit pair and returns true if it is now favorited, false if removed.
     */
    public boolean toggleFavorite(CategoryType category, UnitDefinition fromUnit, UnitDefinition toUnit) {
        if (category == null || fromUnit == null || toUnit == null) {
            return false;
        }
        String key = FavoritePair.buildKey(category, fromUnit.getId(), toUnit.getId());
        List<FavoritePair> favorites = getFavorites();
        for (int i = 0; i < favorites.size(); i++) {
            if (favorites.get(i).getKey().equals(key)) {
                favorites.remove(i);
                saveFavorites(favorites);
                return false;
            }
        }

        favorites.add(0, new FavoritePair(
                category,
                fromUnit.getId(),
                toUnit.getId(),
                fromUnit.getName(),
                fromUnit.getSymbol(),
                toUnit.getName(),
                toUnit.getSymbol(),
                System.currentTimeMillis()
        ));
        saveFavorites(favorites);
        return true;
    }

    public void removeFavorite(String key) {
        List<FavoritePair> favorites = getFavorites();
        List<FavoritePair> updated = new ArrayList<>();
        for (FavoritePair pair : favorites) {
            if (!pair.getKey().equals(key)) {
                updated.add(pair);
            }
        }
        saveFavorites(updated);
    }

    public void clearFavorites() {
        prefs.edit().remove(KEY_FAVORITES).apply();
    }

    private void saveFavorites(List<FavoritePair> favorites) {
        JSONArray array = new JSONArray();
        for (FavoritePair pair : favorites) {
            try {
                array.put(pair.toJson());
            } catch (JSONException ignored) {
                // Skip malformed item.
            }
        }
        prefs.edit().putString(KEY_FAVORITES, array.toString()).apply();
    }
}
