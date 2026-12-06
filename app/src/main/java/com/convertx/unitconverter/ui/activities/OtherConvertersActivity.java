package com.convertx.unitconverter.ui.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.convertx.unitconverter.R;
import com.convertx.unitconverter.conversion.ConversionEngine;
import com.convertx.unitconverter.model.CategoryType;
import com.convertx.unitconverter.model.UnitDefinition;
import com.convertx.unitconverter.navigation.Navigator;
import com.convertx.unitconverter.ui.adapters.UnitSearchAdapter;

import java.util.List;

/**
 * Screen 5: Other Converters hub providing Area, Volume, and Speed conversion screens
 * along with unit search across those three categories.
 */
public class OtherConvertersActivity extends AppCompatActivity {

    private RecyclerView rvOtherSearchResults;
    private UnitSearchAdapter searchAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_other_converters);

        findViewById(R.id.btnBack).setOnClickListener(v -> Navigator.pop(this));

        findViewById(R.id.cardArea).setOnClickListener(v ->
                Navigator.pushConverter(this, CategoryType.AREA));
        findViewById(R.id.cardVolume).setOnClickListener(v ->
                Navigator.pushConverter(this, CategoryType.VOLUME));
        findViewById(R.id.cardSpeed).setOnClickListener(v ->
                Navigator.pushConverter(this, CategoryType.SPEED));

        rvOtherSearchResults = findViewById(R.id.rvOtherSearchResults);
        rvOtherSearchResults.setLayoutManager(new LinearLayoutManager(this));
        searchAdapter = new UnitSearchAdapter(unit ->
                Navigator.pushConverter(this, unit.getCategory(), unit.getId(), null, null));
        rvOtherSearchResults.setAdapter(searchAdapter);

        EditText etSearch = findViewById(R.id.etSearchOtherUnits);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s == null ? "" : s.toString().trim();
                if (query.isEmpty()) {
                    rvOtherSearchResults.setVisibility(View.GONE);
                } else {
                    List<UnitDefinition> matches = ConversionEngine.searchUnitsInCategories(
                            query, CategoryType.AREA, CategoryType.VOLUME, CategoryType.SPEED);
                    searchAdapter.submitList(matches);
                    rvOtherSearchResults.setVisibility(matches.isEmpty() ? View.GONE : View.VISIBLE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Navigator.pop(OtherConvertersActivity.this);
            }
        });
    }
}
