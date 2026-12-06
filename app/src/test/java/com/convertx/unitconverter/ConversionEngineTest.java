package com.convertx.unitconverter;

import com.convertx.unitconverter.conversion.ConversionEngine;
import com.convertx.unitconverter.model.CategoryType;
import com.convertx.unitconverter.model.ConversionResult;
import com.convertx.unitconverter.model.UnitDefinition;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive unit test suite verifying all 6 conversion categories,
 * decimal inputs, edge cases, invalid values, and unit search.
 */
public class ConversionEngineTest {

    private static final double DELTA = 1e-6;

    private UnitDefinition unit(CategoryType category, String id) {
        UnitDefinition def = ConversionEngine.findUnitById(category, id);
        assertNotNull("Unit should exist: " + id, def);
        return def;
    }

    // --- 1. LENGTH ---

    @Test
    public void testLengthConversions() {
        assertEquals(1000.0, ConversionEngine.convertNumeric(
                CategoryType.LENGTH, unit(CategoryType.LENGTH, "km"), unit(CategoryType.LENGTH, "m"), 1.0), DELTA);
        assertEquals(100.0, ConversionEngine.convertNumeric(
                CategoryType.LENGTH, unit(CategoryType.LENGTH, "m"), unit(CategoryType.LENGTH, "cm"), 1.0), DELTA);
        assertEquals(1000.0, ConversionEngine.convertNumeric(
                CategoryType.LENGTH, unit(CategoryType.LENGTH, "m"), unit(CategoryType.LENGTH, "mm"), 1.0), DELTA);
        assertEquals(1609.344, ConversionEngine.convertNumeric(
                CategoryType.LENGTH, unit(CategoryType.LENGTH, "mi"), unit(CategoryType.LENGTH, "m"), 1.0), DELTA);
        assertEquals(5280.0, ConversionEngine.convertNumeric(
                CategoryType.LENGTH, unit(CategoryType.LENGTH, "mi"), unit(CategoryType.LENGTH, "ft"), 1.0), 1e-4);
        assertEquals(3.048, ConversionEngine.convertNumeric(
                CategoryType.LENGTH, unit(CategoryType.LENGTH, "ft"), unit(CategoryType.LENGTH, "m"), 10.0), DELTA);
    }

    // --- 2. WEIGHT ---

    @Test
    public void testWeightConversions() {
        assertEquals(1000.0, ConversionEngine.convertNumeric(
                CategoryType.WEIGHT, unit(CategoryType.WEIGHT, "kg"), unit(CategoryType.WEIGHT, "g"), 1.0), DELTA);
        assertEquals(1_000_000.0, ConversionEngine.convertNumeric(
                CategoryType.WEIGHT, unit(CategoryType.WEIGHT, "kg"), unit(CategoryType.WEIGHT, "mg"), 1.0), DELTA);
        assertEquals(0.45359237, ConversionEngine.convertNumeric(
                CategoryType.WEIGHT, unit(CategoryType.WEIGHT, "lb"), unit(CategoryType.WEIGHT, "kg"), 1.0), DELTA);
        assertEquals(2.20462262, ConversionEngine.convertNumeric(
                CategoryType.WEIGHT, unit(CategoryType.WEIGHT, "kg"), unit(CategoryType.WEIGHT, "lb"), 1.0), 1e-6);
    }

    // --- 3. TEMPERATURE ---

    @Test
    public void testTemperatureConversions() {
        UnitDefinition c = unit(CategoryType.TEMPERATURE, "c");
        UnitDefinition f = unit(CategoryType.TEMPERATURE, "f");
        UnitDefinition k = unit(CategoryType.TEMPERATURE, "k");

        assertEquals(32.0, ConversionEngine.convertNumeric(CategoryType.TEMPERATURE, c, f, 0.0), DELTA);
        assertEquals(212.0, ConversionEngine.convertNumeric(CategoryType.TEMPERATURE, c, f, 100.0), DELTA);
        assertEquals(-40.0, ConversionEngine.convertNumeric(CategoryType.TEMPERATURE, c, f, -40.0), DELTA);
        assertEquals(-40.0, ConversionEngine.convertNumeric(CategoryType.TEMPERATURE, f, c, -40.0), DELTA);

        assertEquals(273.15, ConversionEngine.convertNumeric(CategoryType.TEMPERATURE, c, k, 0.0), DELTA);
        assertEquals(373.15, ConversionEngine.convertNumeric(CategoryType.TEMPERATURE, c, k, 100.0), DELTA);
        assertEquals(0.0, ConversionEngine.convertNumeric(CategoryType.TEMPERATURE, k, c, 273.15), DELTA);

        assertEquals(273.15, ConversionEngine.convertNumeric(CategoryType.TEMPERATURE, f, k, 32.0), DELTA);
        assertEquals(32.0, ConversionEngine.convertNumeric(CategoryType.TEMPERATURE, k, f, 273.15), DELTA);
    }

    // --- 4. AREA ---

    @Test
    public void testAreaConversions() {
        assertEquals(10_000.0, ConversionEngine.convertNumeric(
                CategoryType.AREA, unit(CategoryType.AREA, "hectare"), unit(CategoryType.AREA, "sqm"), 1.0), DELTA);
        assertEquals(100.0, ConversionEngine.convertNumeric(
                CategoryType.AREA, unit(CategoryType.AREA, "sqkm"), unit(CategoryType.AREA, "hectare"), 1.0), DELTA);
        assertEquals(10_000.0, ConversionEngine.convertNumeric(
                CategoryType.AREA, unit(CategoryType.AREA, "sqm"), unit(CategoryType.AREA, "sqcm"), 1.0), DELTA);
        assertEquals(43560.0, ConversionEngine.convertNumeric(
                CategoryType.AREA, unit(CategoryType.AREA, "acre"), unit(CategoryType.AREA, "sqft"), 1.0), 1e-3);
    }

    // --- 5. VOLUME ---

    @Test
    public void testVolumeConversions() {
        assertEquals(1000.0, ConversionEngine.convertNumeric(
                CategoryType.VOLUME, unit(CategoryType.VOLUME, "l"), unit(CategoryType.VOLUME, "ml"), 1.0), DELTA);
        assertEquals(1000.0, ConversionEngine.convertNumeric(
                CategoryType.VOLUME, unit(CategoryType.VOLUME, "cum"), unit(CategoryType.VOLUME, "l"), 1.0), DELTA);
        assertEquals(16.0, ConversionEngine.convertNumeric(
                CategoryType.VOLUME, unit(CategoryType.VOLUME, "gal"), unit(CategoryType.VOLUME, "cup"), 1.0), DELTA);
        assertEquals(128.0, ConversionEngine.convertNumeric(
                CategoryType.VOLUME, unit(CategoryType.VOLUME, "gal"), unit(CategoryType.VOLUME, "floz"), 1.0), DELTA);
    }

    // --- 6. SPEED ---

    @Test
    public void testSpeedConversions() {
        assertEquals(36.0, ConversionEngine.convertNumeric(
                CategoryType.SPEED, unit(CategoryType.SPEED, "mps"), unit(CategoryType.SPEED, "kmh"), 10.0), DELTA);
        assertEquals(10.0, ConversionEngine.convertNumeric(
                CategoryType.SPEED, unit(CategoryType.SPEED, "kmh"), unit(CategoryType.SPEED, "mps"), 36.0), DELTA);
        assertEquals(0.44704, ConversionEngine.convertNumeric(
                CategoryType.SPEED, unit(CategoryType.SPEED, "mph"), unit(CategoryType.SPEED, "mps"), 1.0), DELTA);
        assertEquals(1.852, ConversionEngine.convertNumeric(
                CategoryType.SPEED, unit(CategoryType.SPEED, "knot"), unit(CategoryType.SPEED, "kmh"), 1.0), DELTA);
        assertEquals(1.0, ConversionEngine.convertNumeric(
                CategoryType.SPEED, unit(CategoryType.SPEED, "fps"), unit(CategoryType.SPEED, "fps"), 1.0), DELTA);
    }

    // --- 7. DECIMAL, FORMATTING & VALIDATION ---

    @Test
    public void testDecimalInputsAndFormatting() {
        ConversionResult result = ConversionEngine.convert(
                CategoryType.LENGTH,
                unit(CategoryType.LENGTH, "km"),
                unit(CategoryType.LENGTH, "m"),
                "2.75",
                4
        );
        assertTrue(result.isValid());
        assertEquals("2,750", result.getFormattedResult());

        ConversionResult negTemp = ConversionEngine.convert(
                CategoryType.TEMPERATURE,
                unit(CategoryType.TEMPERATURE, "c"),
                unit(CategoryType.TEMPERATURE, "f"),
                "-40",
                2
        );
        assertTrue(negTemp.isValid());
        assertEquals("-40", negTemp.getFormattedResult());
    }

    @Test
    public void testInvalidInputsAndPhysicalBounds() {
        UnitDefinition meter = unit(CategoryType.LENGTH, "m");
        UnitDefinition cm = unit(CategoryType.LENGTH, "cm");

        ConversionResult empty = ConversionEngine.convert(CategoryType.LENGTH, meter, cm, "", 4);
        assertFalse(empty.isValid());
        assertTrue(empty.isEmptyInput());

        ConversionResult partialDot = ConversionEngine.convert(CategoryType.LENGTH, meter, cm, ".", 4);
        assertFalse(partialDot.isValid());
        assertNotNull(partialDot.getErrorMessage());

        ConversionResult alpha = ConversionEngine.convert(CategoryType.LENGTH, meter, cm, "12abc", 4);
        assertFalse(alpha.isValid());

        ConversionResult nanInput = ConversionEngine.convert(CategoryType.LENGTH, meter, cm, "NaN", 4);
        assertFalse(nanInput.isValid());

        ConversionResult negativeLength = ConversionEngine.convert(CategoryType.LENGTH, meter, cm, "-5", 4);
        assertFalse(negativeLength.isValid());
        assertTrue(negativeLength.getErrorMessage().contains("negative"));

        ConversionResult belowAbsZeroC = ConversionEngine.convert(
                CategoryType.TEMPERATURE,
                unit(CategoryType.TEMPERATURE, "c"),
                unit(CategoryType.TEMPERATURE, "k"),
                "-300",
                4
        );
        assertFalse(belowAbsZeroC.isValid());
        assertTrue(belowAbsZeroC.getErrorMessage().contains("absolute zero"));

        ConversionResult negativeKelvin = ConversionEngine.convert(
                CategoryType.TEMPERATURE,
                unit(CategoryType.TEMPERATURE, "k"),
                unit(CategoryType.TEMPERATURE, "c"),
                "-1",
                4
        );
        assertFalse(negativeKelvin.isValid());
    }

    // --- 8. UNIT SEARCH ---

    @Test
    public void testUnitSearch() {
        List<UnitDefinition> mileMatches = ConversionEngine.searchUnits("mile");
        assertTrue(mileMatches.size() >= 2); // Mile (Length) + Mile per Hour (Speed)

        List<UnitDefinition> otherOnly = ConversionEngine.searchUnitsInCategories(
                "gallon", CategoryType.AREA, CategoryType.VOLUME, CategoryType.SPEED);
        assertEquals(1, otherOnly.size());
        assertEquals("gal", otherOnly.get(0).getId());
    }
}
