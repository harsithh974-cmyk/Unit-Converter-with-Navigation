package com.convertx.unitconverter.ui.activities;

import com.convertx.unitconverter.model.CategoryType;
import com.convertx.unitconverter.ui.base.BaseConverterActivity;

/**
 * Screen 2: Length Converter (Meter, Kilometer, Centimeter, Millimeter, Mile, Foot).
 */
public class LengthConverterActivity extends BaseConverterActivity {
    @Override
    protected CategoryType getDefaultCategory() {
        return CategoryType.LENGTH;
    }
}
