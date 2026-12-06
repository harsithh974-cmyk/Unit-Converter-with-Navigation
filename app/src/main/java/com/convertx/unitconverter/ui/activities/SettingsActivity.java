package com.convertx.unitconverter.ui.activities;

import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.convertx.unitconverter.R;
import com.convertx.unitconverter.navigation.Navigator;
import com.convertx.unitconverter.storage.PreferencesManager;
import com.google.android.material.switchmaterial.SwitchMaterial;

/**
 * Screen 8: Application Settings for decimal precision, auto-save history,
 * result animations, and local data management.
 */
public class SettingsActivity extends AppCompatActivity {

    private PreferencesManager prefsManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefsManager = new PreferencesManager(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> Navigator.pop(this));

        configurePrecisionSelector();
        configureSwitches();
        configureStorageActions();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Navigator.pop(SettingsActivity.this);
            }
        });
    }

    private void configurePrecisionSelector() {
        RadioGroup rgPrecision = findViewById(R.id.rgPrecision);
        int currentPrecision = prefsManager.getDecimalPrecision();
        if (currentPrecision == 2) {
            rgPrecision.check(R.id.rbPrecision2);
        } else if (currentPrecision == 6) {
            rgPrecision.check(R.id.rbPrecision6);
        } else if (currentPrecision == 8) {
            rgPrecision.check(R.id.rbPrecision8);
        } else {
            rgPrecision.check(R.id.rbPrecision4);
        }

        rgPrecision.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbPrecision2) {
                prefsManager.setDecimalPrecision(2);
            } else if (checkedId == R.id.rbPrecision6) {
                prefsManager.setDecimalPrecision(6);
            } else if (checkedId == R.id.rbPrecision8) {
                prefsManager.setDecimalPrecision(8);
            } else {
                prefsManager.setDecimalPrecision(4);
            }
        });
    }

    private void configureSwitches() {
        SwitchMaterial switchAutoSave = findViewById(R.id.switchAutoSave);
        SwitchMaterial switchAnimate = findViewById(R.id.switchAnimateResults);

        switchAutoSave.setChecked(prefsManager.isAutoSaveHistoryEnabled());
        switchAnimate.setChecked(prefsManager.isAnimateResultsEnabled());

        switchAutoSave.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefsManager.setAutoSaveHistoryEnabled(isChecked));

        switchAnimate.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefsManager.setAnimateResultsEnabled(isChecked));
    }

    private void configureStorageActions() {
        findViewById(R.id.btnClearHistorySetting).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Clear Conversion History")
                        .setMessage("Delete all saved conversion history items?")
                        .setPositiveButton("Clear", (dialog, which) -> {
                            prefsManager.clearHistory();
                            Toast.makeText(this, "Conversion history cleared.", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        findViewById(R.id.btnClearFavoritesSetting).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Clear Saved Favorites")
                        .setMessage("Remove all pinned favorite unit pairs?")
                        .setPositiveButton("Clear", (dialog, which) -> {
                            prefsManager.clearFavorites();
                            Toast.makeText(this, "Favorites cleared.", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());
    }
}
