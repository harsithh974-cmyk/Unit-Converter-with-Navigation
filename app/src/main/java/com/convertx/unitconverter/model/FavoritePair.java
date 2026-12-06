package com.convertx.unitconverter.model;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Persisted favorite unit pair for one-tap access.
 */
public final class FavoritePair {

    private final CategoryType category;
    private final String fromUnitId;
    private final String toUnitId;
    private final String fromName;
    private final String fromSymbol;
    private final String toName;
    private final String toSymbol;
    private final long createdAtMillis;

    public FavoritePair(
            CategoryType category,
            String fromUnitId,
            String toUnitId,
            String fromName,
            String fromSymbol,
            String toName,
            String toSymbol,
            long createdAtMillis
    ) {
        this.category = category;
        this.fromUnitId = fromUnitId;
        this.toUnitId = toUnitId;
        this.fromName = fromName;
        this.fromSymbol = fromSymbol;
        this.toName = toName;
        this.toSymbol = toSymbol;
        this.createdAtMillis = createdAtMillis;
    }

    public static String buildKey(CategoryType category, String fromUnitId, String toUnitId) {
        return category.name() + "|" + fromUnitId + "->" + toUnitId;
    }

    public String getKey() {
        return buildKey(category, fromUnitId, toUnitId);
    }

    public CategoryType getCategory() {
        return category;
    }

    public String getFromUnitId() {
        return fromUnitId;
    }

    public String getToUnitId() {
        return toUnitId;
    }

    public String getFromName() {
        return fromName;
    }

    public String getFromSymbol() {
        return fromSymbol;
    }

    public String getToName() {
        return toName;
    }

    public String getToSymbol() {
        return toSymbol;
    }

    public long getCreatedAtMillis() {
        return createdAtMillis;
    }

    public String getPairTitle() {
        return fromName + " (" + fromSymbol + ") → " + toName + " (" + toSymbol + ")";
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("category", category.name());
        obj.put("fromUnitId", fromUnitId);
        obj.put("toUnitId", toUnitId);
        obj.put("fromName", fromName);
        obj.put("fromSymbol", fromSymbol);
        obj.put("toName", toName);
        obj.put("toSymbol", toSymbol);
        obj.put("createdAtMillis", createdAtMillis);
        return obj;
    }

    public static FavoritePair fromJson(JSONObject obj) throws JSONException {
        return new FavoritePair(
                CategoryType.fromNameOrDefault(obj.getString("category"), CategoryType.LENGTH),
                obj.getString("fromUnitId"),
                obj.getString("toUnitId"),
                obj.getString("fromName"),
                obj.getString("fromSymbol"),
                obj.getString("toName"),
                obj.getString("toSymbol"),
                obj.optLong("createdAtMillis", System.currentTimeMillis())
        );
    }
}
