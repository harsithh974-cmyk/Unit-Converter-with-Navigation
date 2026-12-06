package com.convertx.unitconverter.ui.activities;

import com.convertx.unitconverter.model.CategoryType;
import com.convertx.unitconverter.ui.base.BaseConverterActivity;

/**
 * Screen 3: Weight Converter (Kilogram, Gram, Milligram, Pound).
 */
public class WeightConverterActivity extends BaseConverterActivity {
    @Override
    protected CategoryType getDefaultCategory() {
        return CategoryType.WEIGHT;
    }
}
