package com.convertx.unitconverter.ui.base;

import android.animation.ValueAnimator;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.convertx.unitconverter.R;
import com.convertx.unitconverter.conversion.ConversionEngine;
import com.convertx.unitconverter.model.CategoryType;
import com.convertx.unitconverter.model.ConversionResult;
import com.convertx.unitconverter.model.UnitDefinition;
import com.convertx.unitconverter.navigation.Navigator;
import com.convertx.unitconverter.storage.PreferencesManager;
import com.convertx.unitconverter.ui.activities.HistoryActivity;
import com.convertx.unitconverter.ui.adapters.UnitSpinnerAdapter;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Base Activity powering all ConvertX unit converter screens with live conversion,
 * animated results, unit filtering, swap, copy, favorites, and SharedPreferences history.
 */
public abstract class BaseConverterActivity extends AppCompatActivity {

    private static final long AUTO_SAVE_DELAY_MS = 1000L;

    protected PreferencesManager prefsManager;
    protected CategoryType category;

    private List<UnitDefinition> allUnits = new ArrayList<>();
    private List<UnitDefinition> filteredUnits = new ArrayList<>();
    private UnitSpinnerAdapter fromAdapter;
    private UnitSpinnerAdapter toAdapter;

    private EditText etInputValue;
    private EditText etFilterUnits;
    private Spinner spinnerFromUnit;
    private Spinner spinnerToUnit;
    private TextView tvInputUnitBadge;
    private TextView tvOutputUnitBadge;
    private TextView tvResultValue;
    private TextView tvFormulaSummary;
    private TextView tvErrorMessage;
    private ImageButton btnFavoriteToggle;
    private ImageButton btnSwapUnits;

    private ValueAnimator resultAnimator;
    private double lastDisplayedNumericValue = 0.0;
    private ConversionResult latestResult;
    private boolean suppressSpinnerCallbacks = false;

    private final Handler autoSaveHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingAutoSaveRunnable;

    protected abstract CategoryType getDefaultCategory();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_converter);

        prefsManager = new PreferencesManager(this);

        String categoryExtra = getIntent().getStringExtra(Navigator.EXTRA_CATEGORY);
        category = CategoryType.fromNameOrDefault(categoryExtra, getDefaultCategory());

        allUnits = new ArrayList<>(ConversionEngine.getUnitsForCategory(category));
        filteredUnits = new ArrayList<>(allUnits);

        bindViews();
        configureHeader();
        configurePresets();
        configureSpinners();
        applyIntentDefaults();
        attachListeners();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Navigator.pop(BaseConverterActivity.this);
            }
        });

        performConversion(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateFavoriteIcon();
        performConversion(false);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (resultAnimator != null) {
            resultAnimator.cancel();
        }
        if (pendingAutoSaveRunnable != null) {
            autoSaveHandler.removeCallbacks(pendingAutoSaveRunnable);
        }
    }

    private void bindViews() {
        etInputValue = findViewById(R.id.etInputValue);
        etFilterUnits = findViewById(R.id.etFilterCategoryUnits);
        spinnerFromUnit = findViewById(R.id.spinnerFromUnit);
        spinnerToUnit = findViewById(R.id.spinnerToUnit);
        tvInputUnitBadge = findViewById(R.id.tvInputUnitBadge);
        tvOutputUnitBadge = findViewById(R.id.tvOutputUnitBadge);
        tvResultValue = findViewById(R.id.tvResultValue);
        tvFormulaSummary = findViewById(R.id.tvFormulaSummary);
        tvErrorMessage = findViewById(R.id.tvErrorMessage);
        btnFavoriteToggle = findViewById(R.id.btnFavoriteToggle);
        btnSwapUnits = findViewById(R.id.btnSwapUnits);
    }

    private void configureHeader() {
        TextView tvTitle = findViewById(R.id.tvCategoryTitle);
        TextView tvSubtitle = findViewById(R.id.tvCategorySubtitle);
        tvTitle.setText(category.getDisplayName() + " Converter");
        tvSubtitle.setText(category.getUnitSummary());

        findViewById(R.id.btnBack).setOnClickListener(v -> Navigator.pop(this));
        findViewById(R.id.btnOpenHistory).setOnClickListener(v -> Navigator.push(this, HistoryActivity.class));
    }

    private void configurePresets() {
        TextView chip1 = findViewById(R.id.chipPreset1);
        TextView chip2 = findViewById(R.id.chipPreset2);
        TextView chip3 = findViewById(R.id.chipPreset3);
        TextView chip4 = findViewById(R.id.chipPreset4);

        final String[] presets;
        if (category == CategoryType.TEMPERATURE) {
            presets = new String[]{"0", "25", "100", "-40"};
        } else {
            presets = new String[]{"1", "10", "100", "1000"};
        }

        TextView[] chips = new TextView[]{chip1, chip2, chip3, chip4};
        for (int i = 0; i < chips.length; i++) {
            final String value = presets[i];
            chips[i].setText(value);
            chips[i].setOnClickListener(v -> {
                etInputValue.setText(value);
                etInputValue.setSelection(value.length());
            });
        }
    }

    private void configureSpinners() {
        fromAdapter = new UnitSpinnerAdapter(this, filteredUnits);
        toAdapter = new UnitSpinnerAdapter(this, filteredUnits);

        spinnerFromUnit.setAdapter(fromAdapter);
        spinnerToUnit.setAdapter(toAdapter);
    }

    private void applyIntentDefaults() {
        String fromId = getIntent().getStringExtra(Navigator.EXTRA_FROM_UNIT_ID);
        String toId = getIntent().getStringExtra(Navigator.EXTRA_TO_UNIT_ID);
        String presetInput = getIntent().getStringExtra(Navigator.EXTRA_PRESET_INPUT);

        suppressSpinnerCallbacks = true;
        int fromIndex = fromId != null ? ConversionEngine.getUnitIndex(category, fromId) : 0;
        int toIndex;
        if (toId != null) {
            toIndex = ConversionEngine.getUnitIndex(category, toId);
        } else {
            toIndex = filteredUnits.size() > 1 ? 1 : 0;
            if (fromIndex == toIndex && filteredUnits.size() > 1) {
                toIndex = (fromIndex + 1) % filteredUnits.size();
            }
        }
        spinnerFromUnit.setSelection(fromIndex, false);
        spinnerToUnit.setSelection(toIndex, false);
        suppressSpinnerCallbacks = false;

        if (presetInput != null && !presetInput.trim().isEmpty()) {
            etInputValue.setText(presetInput);
            etInputValue.setSelection(presetInput.length());
        } else {
            etInputValue.setText("1");
            etInputValue.setSelection(1);
        }

        updateUnitBadges();
        updateFavoriteIcon();
    }

    private void attachListeners() {
        findViewById(R.id.tvClearInput).setOnClickListener(v -> {
            etInputValue.setText("");
            etInputValue.requestFocus();
        });

        etInputValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performConversion(true);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        etFilterUnits.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSpinnerUnits(s == null ? "" : s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        AdapterView.OnItemSelectedListener spinnerListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (suppressSpinnerCallbacks) {
                    return;
                }
                updateUnitBadges();
                updateFavoriteIcon();
                performConversion(true);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };

        spinnerFromUnit.setOnItemSelectedListener(spinnerListener);
        spinnerToUnit.setOnItemSelectedListener(spinnerListener);

        btnSwapUnits.setOnClickListener(v -> swapSelectedUnits());
        btnFavoriteToggle.setOnClickListener(v -> toggleCurrentFavorite());

        MaterialButton btnCopy = findViewById(R.id.btnCopyResult);
        btnCopy.setOnClickListener(v -> copyLatestResult());

        MaterialButton btnSaveHistory = findViewById(R.id.btnSaveHistory);
        btnSaveHistory.setOnClickListener(v -> saveCurrentToHistory(true));
    }

    private void filterSpinnerUnits(String query) {
        UnitDefinition prevFrom = getSelectedFromUnit();
        UnitDefinition prevTo = getSelectedToUnit();

        List<UnitDefinition> matches = ConversionEngine.searchUnitsInCategories(query, category);
        if (matches.isEmpty()) {
            return;
        }

        suppressSpinnerCallbacks = true;
        filteredUnits.clear();
        filteredUnits.addAll(matches);
        fromAdapter.notifyDataSetChanged();
        toAdapter.notifyDataSetChanged();

        int newFromIdx = findPositionById(filteredUnits, prevFrom != null ? prevFrom.getId() : null, 0);
        int newToIdx = findPositionById(filteredUnits, prevTo != null ? prevTo.getId() : null,
                filteredUnits.size() > 1 ? 1 : 0);
        spinnerFromUnit.setSelection(newFromIdx, false);
        spinnerToUnit.setSelection(newToIdx, false);
        suppressSpinnerCallbacks = false;

        updateUnitBadges();
        updateFavoriteIcon();
        performConversion(false);
    }

    private int findPositionById(List<UnitDefinition> list, String id, int fallback) {
        if (id != null) {
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getId().equals(id)) {
                    return i;
                }
            }
        }
        return Math.min(fallback, Math.max(0, list.size() - 1));
    }

    private void swapSelectedUnits() {
        int fromPos = spinnerFromUnit.getSelectedItemPosition();
        int toPos = spinnerToUnit.getSelectedItemPosition();
        if (fromPos < 0 || toPos < 0) {
            return;
        }

        btnSwapUnits.animate()
                .rotationBy(180f)
                .setDuration(240L)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        suppressSpinnerCallbacks = true;
        spinnerFromUnit.setSelection(toPos, false);
        spinnerToUnit.setSelection(fromPos, false);
        suppressSpinnerCallbacks = false;

        updateUnitBadges();
        updateFavoriteIcon();
        performConversion(true);
    }

    private void toggleCurrentFavorite() {
        UnitDefinition from = getSelectedFromUnit();
        UnitDefinition to = getSelectedToUnit();
        if (from == null || to == null) {
            return;
        }
        boolean nowFavorite = prefsManager.toggleFavorite(category, from, to);
        updateFavoriteIcon();
        Toast.makeText(
                this,
                nowFavorite ? R.string.msg_favorite_added : R.string.msg_favorite_removed,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void updateFavoriteIcon() {
        UnitDefinition from = getSelectedFromUnit();
        UnitDefinition to = getSelectedToUnit();
        if (from == null || to == null) {
            return;
        }
        boolean isFav = prefsManager.isFavorite(category, from.getId(), to.getId());
        btnFavoriteToggle.setImageResource(isFav ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
    }

    private void updateUnitBadges() {
        UnitDefinition from = getSelectedFromUnit();
        UnitDefinition to = getSelectedToUnit();
        tvInputUnitBadge.setText(from != null ? from.getSymbol() : "");
        tvOutputUnitBadge.setText(to != null ? to.getSymbol() : "");
    }

    private UnitDefinition getSelectedFromUnit() {
        Object item = spinnerFromUnit.getSelectedItem();
        return item instanceof UnitDefinition ? (UnitDefinition) item : null;
    }

    private UnitDefinition getSelectedToUnit() {
        Object item = spinnerToUnit.getSelectedItem();
        return item instanceof UnitDefinition ? (UnitDefinition) item : null;
    }

    private void performConversion(boolean scheduleAutoSave) {
        UnitDefinition from = getSelectedFromUnit();
        UnitDefinition to = getSelectedToUnit();
        String rawInput = etInputValue.getText() == null ? "" : etInputValue.getText().toString();
        int precision = prefsManager.getDecimalPrecision();

        ConversionResult result = ConversionEngine.convert(category, from, to, rawInput, precision);
        latestResult = result;
        tvFormulaSummary.setText(result.getFormulaSummary());

        if (result.isEmptyInput()) {
            tvErrorMessage.setVisibility(View.GONE);
            cancelAutoSave();
            displayAnimatedValue(0.0, "0");
            return;
        }

        if (!result.isValid()) {
            tvErrorMessage.setVisibility(View.VISIBLE);
            tvErrorMessage.setText(result.getErrorMessage());
            tvResultValue.setText("--");
            lastDisplayedNumericValue = 0.0;
            cancelAutoSave();
            return;
        }

        tvErrorMessage.setVisibility(View.GONE);
        displayAnimatedValue(result.getOutputValue(), result.getFormattedResult());

        if (scheduleAutoSave && prefsManager.isAutoSaveHistoryEnabled()) {
            scheduleHistoryAutoSave();
        }
    }

    private void displayAnimatedValue(double targetValue, String finalFormattedText) {
        if (resultAnimator != null) {
            resultAnimator.cancel();
        }

        if (!prefsManager.isAnimateResultsEnabled()) {
            lastDisplayedNumericValue = targetValue;
            tvResultValue.setText(finalFormattedText);
            return;
        }

        // Subtle scale + fade pop on result update
        tvResultValue.setAlpha(0.7f);
        tvResultValue.setScaleX(0.96f);
        tvResultValue.setScaleY(0.96f);
        tvResultValue.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220L)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        double startValue = lastDisplayedNumericValue;
        if (Double.isNaN(startValue) || Double.isInfinite(startValue)
                || Math.abs(targetValue - startValue) > 1e10
                || Math.abs(targetValue) < 1e-6) {
            lastDisplayedNumericValue = targetValue;
            tvResultValue.setText(finalFormattedText);
            return;
        }

        int precision = prefsManager.getDecimalPrecision();
        resultAnimator = ValueAnimator.ofFloat((float) startValue, (float) targetValue);
        resultAnimator.setDuration(240L);
        resultAnimator.setInterpolator(new DecelerateInterpolator());
        resultAnimator.addUpdateListener(anim -> {
            float fraction = anim.getAnimatedFraction();
            if (fraction >= 1f) {
                tvResultValue.setText(finalFormattedText);
            } else {
                double interpolated = startValue + (targetValue - startValue) * fraction;
                tvResultValue.setText(ConversionEngine.formatNumber(interpolated, precision));
            }
        });
        resultAnimator.start();
        lastDisplayedNumericValue = targetValue;
    }

    private void scheduleHistoryAutoSave() {
        cancelAutoSave();
        pendingAutoSaveRunnable = () -> saveCurrentToHistory(false);
        autoSaveHandler.postDelayed(pendingAutoSaveRunnable, AUTO_SAVE_DELAY_MS);
    }

    private void cancelAutoSave() {
        if (pendingAutoSaveRunnable != null) {
            autoSaveHandler.removeCallbacks(pendingAutoSaveRunnable);
            pendingAutoSaveRunnable = null;
        }
    }

    private void saveCurrentToHistory(boolean showConfirmation) {
        if (latestResult == null || !latestResult.isValid()) {
            if (showConfirmation) {
                Toast.makeText(this, "Enter a valid value first.", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        String inputText = etInputValue.getText() == null ? "" : etInputValue.getText().toString().trim();
        prefsManager.addHistoryEntry(
                category,
                latestResult.getFromUnit(),
                latestResult.getToUnit(),
                inputText,
                latestResult.getFormattedResult()
        );
        if (showConfirmation) {
            Toast.makeText(this, R.string.msg_saved_history, Toast.LENGTH_SHORT).show();
        }
    }

    private void copyLatestResult() {
        if (latestResult == null || !latestResult.isValid()) {
            Toast.makeText(this, "Nothing valid to copy yet.", Toast.LENGTH_SHORT).show();
            return;
        }
        String textToCopy = latestResult.getFormattedResult() + " " + latestResult.getToUnit().getSymbol();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("ConvertX Result", textToCopy));
            Toast.makeText(this, getString(R.string.msg_copied) + ": " + textToCopy, Toast.LENGTH_SHORT).show();
        }
    }
}
