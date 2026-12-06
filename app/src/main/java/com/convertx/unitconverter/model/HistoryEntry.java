package com.convertx.unitconverter.model;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Persisted record of a completed unit conversion.
 */
public final class HistoryEntry {

    private final String id;
    private final CategoryType category;
    private final String fromUnitId;
    private final String fromSymbol;
    private final String toUnitId;
    private final String toSymbol;
    private final String inputText;
    private final String resultText;
    private final long timestampMillis;

    public HistoryEntry(
            String id,
            CategoryType category,
            String fromUnitId,
            String fromSymbol,
            String toUnitId,
            String toSymbol,
            String inputText,
            String resultText,
            long timestampMillis
    ) {
        this.id = id;
        this.category = category;
        this.fromUnitId = fromUnitId;
        this.fromSymbol = fromSymbol;
        this.toUnitId = toUnitId;
        this.toSymbol = toSymbol;
        this.inputText = inputText;
        this.resultText = resultText;
        this.timestampMillis = timestampMillis;
    }

    public String getId() {
        return id;
    }

    public CategoryType getCategory() {
        return category;
    }

    public String getFromUnitId() {
        return fromUnitId;
    }

    public String getFromSymbol() {
        return fromSymbol;
    }

    public String getToUnitId() {
        return toUnitId;
    }

    public String getToSymbol() {
        return toSymbol;
    }

    public String getInputText() {
        return inputText;
    }

    public String getResultText() {
        return resultText;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }

    public String getExpressionText() {
        return inputText + " " + fromSymbol + " = " + resultText + " " + toSymbol;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("category", category.name());
        obj.put("fromUnitId", fromUnitId);
        obj.put("fromSymbol", fromSymbol);
        obj.put("toUnitId", toUnitId);
        obj.put("toSymbol", toSymbol);
        obj.put("inputText", inputText);
        obj.put("resultText", resultText);
        obj.put("timestampMillis", timestampMillis);
        return obj;
    }

    public static HistoryEntry fromJson(JSONObject obj) throws JSONException {
        return new HistoryEntry(
                obj.getString("id"),
                CategoryType.fromNameOrDefault(obj.getString("category"), CategoryType.LENGTH),
                obj.getString("fromUnitId"),
                obj.getString("fromSymbol"),
                obj.getString("toUnitId"),
                obj.getString("toSymbol"),
                obj.getString("inputText"),
                obj.getString("resultText"),
                obj.optLong("timestampMillis", System.currentTimeMillis())
        );
    }
}
