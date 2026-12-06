package com.convertx.unitconverter.ui.activities;

import com.convertx.unitconverter.model.CategoryType;
import com.convertx.unitconverter.ui.base.BaseConverterActivity;

/**
 * Converter screen for Area, Volume, and Speed categories launched from Other Converters or Search.
 */
public class CategoryConverterActivity extends BaseConverterActivity {
    @Override
    protected CategoryType getDefaultCategory() {
        return CategoryType.AREA;
    }
}
