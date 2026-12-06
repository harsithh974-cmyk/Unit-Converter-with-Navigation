package com.convertx.unitconverter.model;

/**
 * Result of a unit conversion calculation, including validation state and formatted output.
 */
public final class ConversionResult {

    private final boolean valid;
    private final boolean emptyInput;
    private final double inputValue;
    private final double outputValue;
    private final String formattedResult;
    private final String formulaSummary;
    private final String errorMessage;
    private final UnitDefinition fromUnit;
    private final UnitDefinition toUnit;

    private ConversionResult(
            boolean valid,
            boolean emptyInput,
            double inputValue,
            double outputValue,
            String formattedResult,
            String formulaSummary,
            String errorMessage,
            UnitDefinition fromUnit,
            UnitDefinition toUnit
    ) {
        this.valid = valid;
        this.emptyInput = emptyInput;
        this.inputValue = inputValue;
        this.outputValue = outputValue;
        this.formattedResult = formattedResult;
        this.formulaSummary = formulaSummary;
        this.errorMessage = errorMessage;
        this.fromUnit = fromUnit;
        this.toUnit = toUnit;
    }

    public static ConversionResult success(
            double inputValue,
            double outputValue,
            String formattedResult,
            String formulaSummary,
            UnitDefinition fromUnit,
            UnitDefinition toUnit
    ) {
        return new ConversionResult(
                true, false, inputValue, outputValue,
                formattedResult, formulaSummary, null, fromUnit, toUnit
        );
    }

    public static ConversionResult empty(String formulaSummary, UnitDefinition fromUnit, UnitDefinition toUnit) {
        return new ConversionResult(
                false, true, 0.0, 0.0,
                "0", formulaSummary, null, fromUnit, toUnit
        );
    }

    public static ConversionResult error(String errorMessage, String formulaSummary, UnitDefinition fromUnit, UnitDefinition toUnit) {
        return new ConversionResult(
                false, false, 0.0, 0.0,
                "--", formulaSummary, errorMessage, fromUnit, toUnit
        );
    }

    public boolean isValid() {
        return valid;
    }

    public boolean isEmptyInput() {
        return emptyInput;
    }

    public double getInputValue() {
        return inputValue;
    }

    public double getOutputValue() {
        return outputValue;
    }

    public String getFormattedResult() {
        return formattedResult;
    }

    public String getFormulaSummary() {
        return formulaSummary;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public UnitDefinition getFromUnit() {
        return fromUnit;
    }

    public UnitDefinition getToUnit() {
        return toUnit;
    }
}
