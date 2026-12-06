package com.convertx.unitconverter.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.convertx.unitconverter.R;
import com.convertx.unitconverter.model.UnitDefinition;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying unit search results across categories.
 */
public class UnitSearchAdapter extends RecyclerView.Adapter<UnitSearchAdapter.ViewHolder> {

    public interface OnUnitClickListener {
        void onUnitClicked(UnitDefinition unit);
    }

    private final List<UnitDefinition> items = new ArrayList<>();
    private final OnUnitClickListener listener;

    public UnitSearchAdapter(OnUnitClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<UnitDefinition> units) {
        items.clear();
        if (units != null) {
            items.addAll(units);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_unit_search, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UnitDefinition unit = items.get(position);
        holder.tvTitle.setText(unit.getName());
        holder.tvCategory.setText(unit.getCategory().getDisplayName() + " Converter");
        holder.tvBadge.setText(unit.getSymbol());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUnitClicked(unit);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvCategory;
        final TextView tvBadge;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvSearchUnitTitle);
            tvCategory = itemView.findViewById(R.id.tvSearchUnitCategory);
            tvBadge = itemView.findViewById(R.id.tvSearchUnitBadge);
        }
    }
}
