package com.convertx.unitconverter.ui.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.convertx.unitconverter.R;
import com.convertx.unitconverter.model.FavoritePair;
import com.convertx.unitconverter.navigation.Navigator;
import com.convertx.unitconverter.storage.PreferencesManager;
import com.convertx.unitconverter.ui.adapters.FavoritesAdapter;

import java.util.List;

/**
 * Screen 6: Favorites screen showing pinned conversion unit pairs.
 */
public class FavoritesActivity extends AppCompatActivity {

    private PreferencesManager prefsManager;
    private FavoritesAdapter adapter;
    private RecyclerView rvFavorites;
    private LinearLayout layoutEmpty;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        prefsManager = new PreferencesManager(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> Navigator.pop(this));
        findViewById(R.id.btnClearAllFavorites).setOnClickListener(v -> confirmClearAll());

        rvFavorites = findViewById(R.id.rvFavorites);
        layoutEmpty = findViewById(R.id.layoutEmptyFavorites);

        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FavoritesAdapter(new FavoritesAdapter.FavoritesActionListener() {
            @Override
            public void onFavoriteClicked(FavoritePair pair) {
                Navigator.pushConverter(
                        FavoritesActivity.this,
                        pair.getCategory(),
                        pair.getFromUnitId(),
                        pair.getToUnitId(),
                        null
                );
            }

            @Override
            public void onRemoveFavorite(FavoritePair pair) {
                prefsManager.removeFavorite(pair.getKey());
                loadFavorites();
                Toast.makeText(FavoritesActivity.this, R.string.msg_favorite_removed, Toast.LENGTH_SHORT).show();
            }
        });
        rvFavorites.setAdapter(adapter);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Navigator.pop(FavoritesActivity.this);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        List<FavoritePair> list = prefsManager.getFavorites();
        adapter.submitList(list);
        boolean empty = list.isEmpty();
        rvFavorites.setVisibility(empty ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void confirmClearAll() {
        if (prefsManager.getFavorites().isEmpty()) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Clear Favorites")
                .setMessage("Remove all saved favorite conversion pairs?")
                .setPositiveButton("Clear", (dialog, which) -> {
                    prefsManager.clearFavorites();
                    loadFavorites();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
