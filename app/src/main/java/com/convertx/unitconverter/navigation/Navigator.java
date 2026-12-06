package com.convertx.unitconverter.navigation;

import android.app.Activity;
import android.content.Intent;

import com.convertx.unitconverter.R;
import com.convertx.unitconverter.model.CategoryType;
import com.convertx.unitconverter.ui.activities.CategoryConverterActivity;
import com.convertx.unitconverter.ui.activities.LengthConverterActivity;
import com.convertx.unitconverter.ui.activities.TemperatureConverterActivity;
import com.convertx.unitconverter.ui.activities.WeightConverterActivity;

/**
 * Android navigation utility providing explicit {@code push()} and {@code pop()} semantics
 * equivalent to stack-based navigation patterns.
 */
public final class Navigator {

    public static final String EXTRA_CATEGORY = "extra_category";
    public static final String EXTRA_FROM_UNIT_ID = "extra_from_unit_id";
    public static final String EXTRA_TO_UNIT_ID = "extra_to_unit_id";
    public static final String EXTRA_PRESET_INPUT = "extra_preset_input";

    private Navigator() {
    }

    /**
     * Pushes a destination Activity onto the Android back stack.
     */
    @SuppressWarnings("deprecation")
    public static void push(Activity current, Class<? extends Activity> destination) {
        Intent intent = new Intent(current, destination);
        current.startActivity(intent);
        current.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    /**
     * Pushes a configured Intent onto the Android back stack.
     */
    @SuppressWarnings("deprecation")
    public static void push(Activity current, Intent intent) {
        current.startActivity(intent);
        current.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    /**
     * Routes to the appropriate Converter screen for the requested category.
     */
    public static void pushConverter(Activity current, CategoryType category) {
        pushConverter(current, category, null, null, null);
    }

    /**
     * Routes to the appropriate Converter screen with pre-selected units and optional preset input.
     */
    public static void pushConverter(
            Activity current,
            CategoryType category,
            String fromUnitId,
            String toUnitId,
            String presetInput
    ) {
        Class<? extends Activity> target;
        switch (category) {
            case LENGTH:
                target = LengthConverterActivity.class;
                break;
            case WEIGHT:
                target = WeightConverterActivity.class;
                break;
            case TEMPERATURE:
                target = TemperatureConverterActivity.class;
                break;
            case AREA:
            case VOLUME:
            case SPEED:
            default:
                target = CategoryConverterActivity.class;
                break;
        }

        Intent intent = new Intent(current, target);
        intent.putExtra(EXTRA_CATEGORY, category.name());
        if (fromUnitId != null) {
            intent.putExtra(EXTRA_FROM_UNIT_ID, fromUnitId);
        }
        if (toUnitId != null) {
            intent.putExtra(EXTRA_TO_UNIT_ID, toUnitId);
        }
        if (presetInput != null) {
            intent.putExtra(EXTRA_PRESET_INPUT, presetInput);
        }
        push(current, intent);
    }

    /**
     * Pops the current Activity from the Android back stack.
     */
    @SuppressWarnings("deprecation")
    public static void pop(Activity current) {
        current.finish();
        current.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
