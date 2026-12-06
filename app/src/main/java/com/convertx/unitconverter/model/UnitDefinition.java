package com.convertx.unitconverter.model;

import java.util.Locale;

/**
 * Immutable definition of a measurement unit belonging to a {@link CategoryType}.
 */
public final class UnitDefinition {

    private final String id;
    private final String name;
    private final String symbol;
    private final CategoryType category;
    private final double factorToBase;

    public UnitDefinition(
            String id,
            String name,
            String symbol,
            CategoryType category,
            double factorToBase
    ) {
        this.id = id;
        this.name = name;
        this.symbol = symbol;
        this.category = category;
        this.factorToBase = factorToBase;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSymbol() {
        return symbol;
    }

    public CategoryType getCategory() {
        return category;
    }

    /**
     * Multiplicative factor that converts 1 unit into the category's base unit.
     * For non-linear categories such as Temperature, this value is 1.0 and unused.
     */
    public double getFactorToBase() {
        return factorToBase;
    }

    public String getDisplayLabel() {
        return name + " (" + symbol + ")";
    }

    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase(Locale.US);
        return name.toLowerCase(Locale.US).contains(q)
                || symbol.toLowerCase(Locale.US).contains(q)
                || id.toLowerCase(Locale.US).contains(q)
                || category.getDisplayName().toLowerCase(Locale.US).contains(q);
    }

    @Override
    public String toString() {
        return getDisplayLabel();
    }
}
