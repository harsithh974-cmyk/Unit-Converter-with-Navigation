package com.convertx.unitconverter.ui.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.convertx.unitconverter.R;
import com.convertx.unitconverter.conversion.ConversionEngine;
import com.convertx.unitconverter.model.CategoryType;
import com.convertx.unitconverter.model.HistoryEntry;
import com.convertx.unitconverter.model.UnitDefinition;
import com.convertx.unitconverter.navigation.Navigator;
import com.convertx.unitconverter.storage.PreferencesManager;
import com.convertx.unitconverter.ui.adapters.UnitSearchAdapter;

import java.util.List;

/**
 * Screen 1: ConvertX Home Dashboard with category cards, live unit search,
 * workspace shortcuts, and recent conversions preview.
 */
public class MainActivity extends AppCompatActivity {

    private PreferencesManager prefsManager;

    private EditText etSearchUnits;
    private ImageButton btnClearSearch;
    private LinearLayout layoutSearchResults;
    private LinearLayout layoutDashboardContent;
    private TextView tvSearchResultsCount;
    private TextView tvNoSearchResults;
    private UnitSearchAdapter searchAdapter;

    private TextView tvFavoritesCount;
    private TextView tvHistoryCount;
    private TextView tvPrecisionSummary;
    private LinearLayout layoutRecentContainer;
    private TextView tvRecentEmpty;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefsManager = new PreferencesManager(this);

        bindViews();
        configureSearch();
        configureNavigationCards();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboardSummaries();
    }

    private void bindViews() {
        etSearchUnits = findViewById(R.id.etSearchUnits);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        layoutSearchResults = findViewById(R.id.layoutSearchResults);
        layoutDashboardContent = findViewById(R.id.layoutDashboardContent);
        tvSearchResultsCount = findViewById(R.id.tvSearchResultsCount);
        tvNoSearchResults = findViewById(R.id.tvNoSearchResults);

        tvFavoritesCount = findViewById(R.id.tvFavoritesCount);
        tvHistoryCount = findViewById(R.id.tvHistoryCount);
        tvPrecisionSummary = findViewById(R.id.tvPrecisionSummary);
        layoutRecentContainer = findViewById(R.id.layoutRecentContainer);
        tvRecentEmpty = findViewById(R.id.tvRecentEmpty);
    }

    private void configureSearch() {
        RecyclerView rvSearchResults = findViewById(R.id.rvSearchResults);
        rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        searchAdapter = new UnitSearchAdapter(unit -> {
            Navigator.pushConverter(this, unit.getCategory(), unit.getId(), null, null);
        });
        rvSearchResults.setAdapter(searchAdapter);

        btnClearSearch.setOnClickListener(v -> etSearchUnits.setText(""));

        etSearchUnits.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateSearchState(s == null ? "" : s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void updateSearchState(String rawQuery) {
        String query = rawQuery.trim();
        if (query.isEmpty()) {
            btnClearSearch.setVisibility(View.GONE);
            layoutSearchResults.setVisibility(View.GONE);
            layoutDashboardContent.setVisibility(View.VISIBLE);
            return;
        }

        btnClearSearch.setVisibility(View.VISIBLE);
        layoutSearchResults.setVisibility(View.VISIBLE);
        layoutDashboardContent.setVisibility(View.GONE);

        List<UnitDefinition> matches = ConversionEngine.searchUnits(query);
        searchAdapter.submitList(matches);
        tvSearchResultsCount.setText(matches.size() + " matching units");
        tvNoSearchResults.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void configureNavigationCards() {
        findViewById(R.id.cardLength).setOnClickListener(v ->
                Navigator.pushConverter(this, CategoryType.LENGTH));
        findViewById(R.id.cardWeight).setOnClickListener(v ->
                Navigator.pushConverter(this, CategoryType.WEIGHT));
        findViewById(R.id.cardTemperature).setOnClickListener(v ->
                Navigator.pushConverter(this, CategoryType.TEMPERATURE));
        findViewById(R.id.cardOtherConverters).setOnClickListener(v ->
                Navigator.push(this, OtherConvertersActivity.class));

        findViewById(R.id.cardFavorites).setOnClickListener(v ->
                Navigator.push(this, FavoritesActivity.class));
        findViewById(R.id.btnHeaderFavorites).setOnClickListener(v ->
                Navigator.push(this, FavoritesActivity.class));

        findViewById(R.id.cardHistory).setOnClickListener(v ->
                Navigator.push(this, HistoryActivity.class));
        findViewById(R.id.tvViewAllHistory).setOnClickListener(v ->
                Navigator.push(this, HistoryActivity.class));

        findViewById(R.id.cardSettings).setOnClickListener(v ->
                Navigator.push(this, SettingsActivity.class));
        findViewById(R.id.btnHeaderSettings).setOnClickListener(v ->
                Navigator.push(this, SettingsActivity.class));
    }

    private void refreshDashboardSummaries() {
        int favCount = prefsManager.getFavorites().size();
        List<HistoryEntry> history = prefsManager.getHistory();
        int precision = prefsManager.getDecimalPrecision();

        tvFavoritesCount.setText(favCount + (favCount == 1 ? " saved" : " saved"));
        tvHistoryCount.setText(history.size() + (history.size() == 1 ? " item" : " items"));
        tvPrecisionSummary.setText(precision + " decimals");

        renderRecentHistory(history);
    }

    private void renderRecentHistory(List<HistoryEntry> history) {
        // Keep tvRecentEmpty as child 0 and remove dynamic rows
        for (int i = layoutRecentContainer.getChildCount() - 1; i >= 0; i--) {
            View child = layoutRecentContainer.getChildAt(i);
            if (child.getId() != R.id.tvRecentEmpty) {
                layoutRecentContainer.removeViewAt(i);
            }
        }

        if (history.isEmpty()) {
            tvRecentEmpty.setVisibility(View.VISIBLE);
            return;
        }

        tvRecentEmpty.setVisibility(View.GONE);
        int limit = Math.min(3, history.size());
        for (int i = 0; i < limit; i++) {
            HistoryEntry entry = history.get(i);
            TextView row = new TextView(this);
            row.setText(entry.getCategory().getDisplayName() + ":  " + entry.getExpressionText());
            row.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            row.setTextSize(14f);
            row.setPadding(8, 14, 8, 14);
            row.setOnClickListener(v -> Navigator.pushConverter(
                    this,
                    entry.getCategory(),
                    entry.getFromUnitId(),
                    entry.getToUnitId(),
                    entry.getInputText()
            ));
            layoutRecentContainer.addView(row);

            if (i < limit - 1) {
                View divider = new View(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 2);
                divider.setLayoutParams(lp);
                divider.setBackgroundColor(ContextCompat.getColor(this, R.color.divider_subtle));
                layoutRecentContainer.addView(divider);
            }
        }
    }
}
