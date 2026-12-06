package com.convertx.unitconverter.ui.activities;

import com.convertx.unitconverter.model.CategoryType;
import com.convertx.unitconverter.ui.base.BaseConverterActivity;

/**
 * Screen 4: Temperature Converter (Celsius, Fahrenheit, Kelvin).
 */
public class TemperatureConverterActivity extends BaseConverterActivity {
    @Override
    protected CategoryType getDefaultCategory() {
        return CategoryType.TEMPERATURE;
    }
}
