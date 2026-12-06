package com.convertx.unitconverter.model;

/**
 * Supported conversion categories in ConvertX.
 */
public enum CategoryType {
    LENGTH("Length", "m, km, cm, mm, mi, ft", true),
    WEIGHT("Weight", "kg, g, mg, lb", true),
    TEMPERATURE("Temperature", "°C, °F, K", true),
    AREA("Area", "m², km², cm², ft², ac, ha", false),
    VOLUME("Volume", "L, mL, m³, gal, cup, fl oz", false),
    SPEED("Speed", "m/s, km/h, mph, kn, ft/s", false);

    private final String displayName;
    private final String unitSummary;
    private final boolean primary;

    CategoryType(String displayName, String unitSummary, boolean primary) {
        this.displayName = displayName;
        this.unitSummary = unitSummary;
        this.primary = primary;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getUnitSummary() {
        return unitSummary;
    }

    public boolean isPrimary() {
        return primary;
    }

    public static CategoryType fromNameOrDefault(String name, CategoryType fallback) {
        if (name == null || name.trim().isEmpty()) {
            return fallback;
        }
        try {
            return CategoryType.valueOf(name.trim().toUpperCase(java.util.Locale.US));
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
