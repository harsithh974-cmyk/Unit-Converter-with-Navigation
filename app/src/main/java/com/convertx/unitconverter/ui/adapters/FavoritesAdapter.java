package com.convertx.unitconverter.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.convertx.unitconverter.R;
import com.convertx.unitconverter.model.FavoritePair;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying favorite unit conversion pairs.
 */
public class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.ViewHolder> {

    public interface FavoritesActionListener {
        void onFavoriteClicked(FavoritePair pair);
        void onRemoveFavorite(FavoritePair pair);
    }

    private final List<FavoritePair> items = new ArrayList<>();
    private final FavoritesActionListener listener;

    public FavoritesAdapter(FavoritesActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<FavoritePair> favorites) {
        items.clear();
        if (favorites != null) {
            items.addAll(favorites);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FavoritePair pair = items.get(position);
        holder.tvCategory.setText(pair.getCategory().getDisplayName());
        holder.tvPair.setText(pair.getPairTitle());
        holder.itemView.setOnClickListener(v -> listener.onFavoriteClicked(pair));
        holder.btnRemove.setOnClickListener(v -> listener.onRemoveFavorite(pair));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCategory;
        final TextView tvPair;
        final ImageButton btnRemove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvFavoriteCategory);
            tvPair = itemView.findViewById(R.id.tvFavoritePair);
            btnRemove = itemView.findViewById(R.id.btnRemoveFavorite);
        }
    }
}
