package com.convertx.unitconverter.conversion;

import com.convertx.unitconverter.model.CategoryType;
import com.convertx.unitconverter.model.ConversionResult;
import com.convertx.unitconverter.model.UnitDefinition;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure Java conversion engine providing mathematically exact conversions
 * across Length, Weight, Temperature, Area, Volume, and Speed.
 */
public final class ConversionEngine {

    public static final int DEFAULT_PRECISION = 4;
    private static final double EPSILON_ZERO = 1e-12;
    private static final double ABSOLUTE_ZERO_CELSIUS = -273.15;
    private static final double ABSOLUTE_ZERO_FAHRENHEIT = -459.67;
    private static final double ABSOLUTE_ZERO_KELVIN = 0.0;

    private static final Map<CategoryType, List<UnitDefinition>> UNIT_REGISTRY =
            new EnumMap<>(CategoryType.class);

    static {
        // Length (base unit: Meter)
        List<UnitDefinition> lengthUnits = new ArrayList<>();
        lengthUnits.add(new UnitDefinition("m", "Meter", "m", CategoryType.LENGTH, 1.0));
        lengthUnits.add(new UnitDefinition("km", "Kilometer", "km", CategoryType.LENGTH, 1000.0));
        lengthUnits.add(new UnitDefinition("cm", "Centimeter", "cm", CategoryType.LENGTH, 0.01));
        lengthUnits.add(new UnitDefinition("mm", "Millimeter", "mm", CategoryType.LENGTH, 0.001));
        lengthUnits.add(new UnitDefinition("mi", "Mile", "mi", CategoryType.LENGTH, 1609.344));
        lengthUnits.add(new UnitDefinition("ft", "Foot", "ft", CategoryType.LENGTH, 0.3048));
        UNIT_REGISTRY.put(CategoryType.LENGTH, Collections.unmodifiableList(lengthUnits));

        // Weight (base unit: Kilogram)
        List<UnitDefinition> weightUnits = new ArrayList<>();
        weightUnits.add(new UnitDefinition("kg", "Kilogram", "kg", CategoryType.WEIGHT, 1.0));
        weightUnits.add(new UnitDefinition("g", "Gram", "g", CategoryType.WEIGHT, 0.001));
        weightUnits.add(new UnitDefinition("mg", "Milligram", "mg", CategoryType.WEIGHT, 0.000001));
        weightUnits.add(new UnitDefinition("lb", "Pound", "lb", CategoryType.WEIGHT, 0.45359237));
        UNIT_REGISTRY.put(CategoryType.WEIGHT, Collections.unmodifiableList(weightUnits));

        // Temperature (non-linear formulas via Celsius)
        List<UnitDefinition> temperatureUnits = new ArrayList<>();
        temperatureUnits.add(new UnitDefinition("c", "Celsius", "°C", CategoryType.TEMPERATURE, 1.0));
        temperatureUnits.add(new UnitDefinition("f", "Fahrenheit", "°F", CategoryType.TEMPERATURE, 1.0));
        temperatureUnits.add(new UnitDefinition("k", "Kelvin", "K", CategoryType.TEMPERATURE, 1.0));
        UNIT_REGISTRY.put(CategoryType.TEMPERATURE, Collections.unmodifiableList(temperatureUnits));

        // Area (base unit: Square Meter)
        List<UnitDefinition> areaUnits = new ArrayList<>();
        areaUnits.add(new UnitDefinition("sqm", "Square Meter", "m²", CategoryType.AREA, 1.0));
        areaUnits.add(new UnitDefinition("sqkm", "Square Kilometer", "km²", CategoryType.AREA, 1_000_000.0));
        areaUnits.add(new UnitDefinition("sqcm", "Square Centimeter", "cm²", CategoryType.AREA, 0.0001));
        areaUnits.add(new UnitDefinition("sqft", "Square Foot", "ft²", CategoryType.AREA, 0.09290304));
        areaUnits.add(new UnitDefinition("acre", "Acre", "ac", CategoryType.AREA, 4046.8564224));
        areaUnits.add(new UnitDefinition("hectare", "Hectare", "ha", CategoryType.AREA, 10_000.0));
        UNIT_REGISTRY.put(CategoryType.AREA, Collections.unmodifiableList(areaUnits));

        // Volume (base unit: Liter)
        List<UnitDefinition> volumeUnits = new ArrayList<>();
        volumeUnits.add(new UnitDefinition("l", "Liter", "L", CategoryType.VOLUME, 1.0));
        volumeUnits.add(new UnitDefinition("ml", "Milliliter", "mL", CategoryType.VOLUME, 0.001));
        volumeUnits.add(new UnitDefinition("cum", "Cubic Meter", "m³", CategoryType.VOLUME, 1000.0));
        volumeUnits.add(new UnitDefinition("gal", "US Gallon", "gal", CategoryType.VOLUME, 3.785411784));
        volumeUnits.add(new UnitDefinition("cup", "US Cup", "cup", CategoryType.VOLUME, 0.2365882365));
        volumeUnits.add(new UnitDefinition("floz", "US Fluid Ounce", "fl oz", CategoryType.VOLUME, 0.0295735295625));
        UNIT_REGISTRY.put(CategoryType.VOLUME, Collections.unmodifiableList(volumeUnits));

        // Speed (base unit: Meter per second)
        List<UnitDefinition> speedUnits = new ArrayList<>();
        speedUnits.add(new UnitDefinition("mps", "Meter per Second", "m/s", CategoryType.SPEED, 1.0));
        speedUnits.add(new UnitDefinition("kmh", "Kilometer per Hour", "km/h", CategoryType.SPEED, 1.0 / 3.6));
        speedUnits.add(new UnitDefinition("mph", "Mile per Hour", "mph", CategoryType.SPEED, 0.44704));
        speedUnits.add(new UnitDefinition("knot", "Knot", "kn", CategoryType.SPEED, 1852.0 / 3600.0));
        speedUnits.add(new UnitDefinition("fps", "Foot per Second", "ft/s", CategoryType.SPEED, 0.3048));
        UNIT_REGISTRY.put(CategoryType.SPEED, Collections.unmodifiableList(speedUnits));
    }

    private ConversionEngine() {
    }

    public static List<UnitDefinition> getUnitsForCategory(CategoryType category) {
        List<UnitDefinition> units = UNIT_REGISTRY.get(category);
        return units != null ? units : Collections.emptyList();
    }

    public static UnitDefinition findUnitById(CategoryType category, String unitId) {
        List<UnitDefinition> units = getUnitsForCategory(category);
        if (unitId != null) {
            for (UnitDefinition unit : units) {
                if (unit.getId().equalsIgnoreCase(unitId)) {
                    return unit;
                }
            }
        }
        return units.isEmpty() ? null : units.get(0);
    }

    public static int getUnitIndex(CategoryType category, String unitId) {
        List<UnitDefinition> units = getUnitsForCategory(category);
        if (unitId != null) {
            for (int i = 0; i < units.size(); i++) {
                if (units.get(i).getId().equalsIgnoreCase(unitId)) {
                    return i;
                }
            }
        }
        return 0;
    }

    /**
     * Searches all registered units across every category matching the query text.
     */
    public static List<UnitDefinition> searchUnits(String query) {
        List<UnitDefinition> matches = new ArrayList<>();
        for (CategoryType category : CategoryType.values()) {
            for (UnitDefinition unit : getUnitsForCategory(category)) {
                if (unit.matchesQuery(query)) {
                    matches.add(unit);
                }
            }
        }
        return matches;
    }

    /**
     * Searches units within the specified categories.
     */
    public static List<UnitDefinition> searchUnitsInCategories(String query, CategoryType... categories) {
        List<UnitDefinition> matches = new ArrayList<>();
        if (categories == null) {
            return matches;
        }
        for (CategoryType category : categories) {
            for (UnitDefinition unit : getUnitsForCategory(category)) {
                if (unit.matchesQuery(query)) {
                    matches.add(unit);
                }
            }
        }
        return matches;
    }

    /**
     * Parses raw text input and performs conversion with full validation.
     */
    public static ConversionResult convert(
            CategoryType category,
            UnitDefinition fromUnit,
            UnitDefinition toUnit,
            String rawInput,
            int decimalPrecision
    ) {
        if (category == null || fromUnit == null || toUnit == null) {
            return ConversionResult.error("Select valid units to convert.", "", fromUnit, toUnit);
        }

        String formula = buildFormulaSummary(category, fromUnit, toUnit, decimalPrecision);

        if (rawInput == null || rawInput.trim().isEmpty()) {
            return ConversionResult.empty(formula, fromUnit, toUnit);
        }

        String trimmed = rawInput.trim().replace(",", "");
        if (".".equals(trimmed) || "-".equals(trimmed) || "-.".equals(trimmed) || "+".equals(trimmed)) {
            return ConversionResult.error("Enter a complete numeric value.", formula, fromUnit, toUnit);
        }

        double parsed;
        try {
            parsed = Double.parseDouble(trimmed);
        } catch (NumberFormatException ex) {
            return ConversionResult.error("Invalid number format.", formula, fromUnit, toUnit);
        }

        if (Double.isNaN(parsed) || Double.isInfinite(parsed)) {
            return ConversionResult.error("Value is out of supported range.", formula, fromUnit, toUnit);
        }

        String domainError = validateDomainValue(category, fromUnit, parsed);
        if (domainError != null) {
            return ConversionResult.error(domainError, formula, fromUnit, toUnit);
        }

        double converted = convertNumeric(category, fromUnit, toUnit, parsed);
        if (Double.isNaN(converted) || Double.isInfinite(converted)) {
            return ConversionResult.error("Result exceeds numeric limits.", formula, fromUnit, toUnit);
        }

        double cleaned = cleanFloatingPointNoise(converted);
        String formatted = formatNumber(cleaned, decimalPrecision);
        return ConversionResult.success(parsed, cleaned, formatted, formula, fromUnit, toUnit);
    }

    /**
     * Pure numeric conversion without formatting.
     */
    public static double convertNumeric(
            CategoryType category,
            UnitDefinition fromUnit,
            UnitDefinition toUnit,
            double value
    ) {
        if (fromUnit.getId().equals(toUnit.getId())) {
            return value;
        }
        if (category == CategoryType.TEMPERATURE) {
            return convertTemperature(fromUnit.getId(), toUnit.getId(), value);
        }
        double valueInBase = value * fromUnit.getFactorToBase();
        return valueInBase / toUnit.getFactorToBase();
    }

    private static double convertTemperature(String fromId, String toId, double value) {
        double celsius;
        switch (fromId) {
            case "c":
                celsius = value;
                break;
            case "f":
                celsius = (value - 32.0) * 5.0 / 9.0;
                break;
            case "k":
                celsius = value - 273.15;
                break;
            default:
                throw new IllegalArgumentException("Unknown temperature unit: " + fromId);
        }

        switch (toId) {
            case "c":
                return celsius;
            case "f":
                return (celsius * 9.0 / 5.0) + 32.0;
            case "k":
                return celsius + 273.15;
            default:
                throw new IllegalArgumentException("Unknown temperature unit: " + toId);
        }
    }

    private static String validateDomainValue(CategoryType category, UnitDefinition fromUnit, double value) {
        if (category == CategoryType.TEMPERATURE) {
            switch (fromUnit.getId()) {
                case "c":
                    if (value < ABSOLUTE_ZERO_CELSIUS - 1e-9) {
                        return "Celsius cannot be below absolute zero (-273.15 °C).";
                    }
                    break;
                case "f":
                    if (value < ABSOLUTE_ZERO_FAHRENHEIT - 1e-9) {
                        return "Fahrenheit cannot be below absolute zero (-459.67 °F).";
                    }
                    break;
                case "k":
                    if (value < ABSOLUTE_ZERO_KELVIN - 1e-9) {
                        return "Kelvin cannot be negative (minimum 0 K).";
                    }
                    break;
                default:
                    break;
            }
            return null;
        }

        if (value < 0.0) {
            return category.getDisplayName() + " cannot be negative.";
        }
        return null;
    }

    private static double cleanFloatingPointNoise(double value) {
        if (Math.abs(value) < EPSILON_ZERO) {
            return 0.0;
        }
        return value;
    }

    public static String buildFormulaSummary(
            CategoryType category,
            UnitDefinition fromUnit,
            UnitDefinition toUnit,
            int precision
    ) {
        if (fromUnit == null || toUnit == null) {
            return "";
        }
        if (fromUnit.getId().equals(toUnit.getId())) {
            return "1 " + fromUnit.getSymbol() + " = 1 " + toUnit.getSymbol();
        }
        if (category == CategoryType.TEMPERATURE) {
            return getTemperatureFormulaText(fromUnit.getId(), toUnit.getId());
        }
        double oneUnit = convertNumeric(category, fromUnit, toUnit, 1.0);
        return "1 " + fromUnit.getSymbol() + " = " + formatNumber(oneUnit, Math.max(precision, 4)) + " " + toUnit.getSymbol();
    }

    private static String getTemperatureFormulaText(String fromId, String toId) {
        if ("c".equals(fromId) && "f".equals(toId)) {
            return "Formula: °F = (°C × 9/5) + 32";
        } else if ("f".equals(fromId) && "c".equals(toId)) {
            return "Formula: °C = (°F − 32) × 5/9";
        } else if ("c".equals(fromId) && "k".equals(toId)) {
            return "Formula: K = °C + 273.15";
        } else if ("k".equals(fromId) && "c".equals(toId)) {
            return "Formula: °C = K − 273.15";
        } else if ("f".equals(fromId) && "k".equals(toId)) {
            return "Formula: K = (°F − 32) × 5/9 + 273.15";
        } else if ("k".equals(fromId) && "f".equals(toId)) {
            return "Formula: °F = (K − 273.15) × 9/5 + 32";
        }
        return "";
    }

    /**
     * Formats numbers cleanly without trailing zeroes, switching to scientific notation
     * only for extremely large or tiny non-zero magnitudes.
     */
    public static String formatNumber(double value, int decimalPrecision) {
        double normalized = cleanFloatingPointNoise(value);
        if (normalized == 0.0) {
            return "0";
        }

        int clampedPrecision = Math.max(1, Math.min(decimalPrecision, 10));
        double abs = Math.abs(normalized);

        if (abs >= 1e12 || abs < 1e-7) {
            DecimalFormat sciFormat = new DecimalFormat("0.####E0", DecimalFormatSymbols.getInstance(Locale.US));
            return sciFormat.format(normalized);
        }

        BigDecimal bd = BigDecimal.valueOf(normalized)
                .setScale(clampedPrecision, RoundingMode.HALF_UP)
                .stripTrailingZeros();

        if (bd.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }

        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        DecimalFormat standardFormat = new DecimalFormat("#,##0.##########", symbols);
        standardFormat.setMaximumFractionDigits(clampedPrecision);
        standardFormat.setGroupingUsed(true);
        return standardFormat.format(bd);
    }
}
