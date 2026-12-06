package com.convertx.unitconverter.ui.adapters;

import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.convertx.unitconverter.R;
import com.convertx.unitconverter.model.HistoryEntry;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Adapter for displaying conversion history items stored in SharedPreferences.
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    public interface HistoryActionListener {
        void onHistoryItemClicked(HistoryEntry entry);
        void onCopyHistoryItem(HistoryEntry entry);
        void onDeleteHistoryItem(HistoryEntry entry);
    }

    private final List<HistoryEntry> entries = new ArrayList<>();
    private final HistoryActionListener listener;

    public HistoryAdapter(HistoryActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<HistoryEntry> newEntries) {
        entries.clear();
        if (newEntries != null) {
            entries.addAll(newEntries);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryEntry entry = entries.get(position);
        holder.tvCategory.setText(entry.getCategory().getDisplayName());
        holder.tvExpression.setText(entry.getExpressionText());
        CharSequence formattedTime = DateFormat.format("MMM dd, HH:mm", new Date(entry.getTimestampMillis()));
        holder.tvTime.setText(formattedTime);

        holder.itemView.setOnClickListener(v -> listener.onHistoryItemClicked(entry));
        holder.btnCopy.setOnClickListener(v -> listener.onCopyHistoryItem(entry));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteHistoryItem(entry));
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCategory;
        final TextView tvTime;
        final TextView tvExpression;
        final ImageButton btnCopy;
        final ImageButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvHistoryCategory);
            tvTime = itemView.findViewById(R.id.tvHistoryTime);
            tvExpression = itemView.findViewById(R.id.tvHistoryExpression);
            btnCopy = itemView.findViewById(R.id.btnCopyHistory);
            btnDelete = itemView.findViewById(R.id.btnDeleteHistory);
        }
    }
}
