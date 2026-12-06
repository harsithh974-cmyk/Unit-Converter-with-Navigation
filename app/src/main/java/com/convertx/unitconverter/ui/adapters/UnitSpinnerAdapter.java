package com.convertx.unitconverter.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.convertx.unitconverter.R;
import com.convertx.unitconverter.model.UnitDefinition;

import java.util.List;

/**
 * Custom styled Spinner adapter displaying unit names and cyan symbol badges.
 */
public class UnitSpinnerAdapter extends ArrayAdapter<UnitDefinition> {

    private final LayoutInflater inflater;

    public UnitSpinnerAdapter(@NonNull Context context, @NonNull List<UnitDefinition> units) {
        super(context, R.layout.item_spinner_selected, units);
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.item_spinner_selected, parent, false);
        }
        UnitDefinition unit = getItem(position);
        TextView text = view.findViewById(android.R.id.text1);
        if (unit != null) {
            text.setText(unit.getDisplayLabel());
        }
        return view;
    }

    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.item_spinner_dropdown, parent, false);
        }
        UnitDefinition unit = getItem(position);
        TextView tvName = view.findViewById(R.id.tvUnitName);
        TextView tvSymbol = view.findViewById(R.id.tvUnitSymbol);
        if (unit != null) {
            tvName.setText(unit.getName());
            tvSymbol.setText(unit.getSymbol());
        }
        return view;
    }
}
