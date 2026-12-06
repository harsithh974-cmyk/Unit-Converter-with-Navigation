package com.convertx.unitconverter.ui.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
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
import com.convertx.unitconverter.model.HistoryEntry;
import com.convertx.unitconverter.navigation.Navigator;
import com.convertx.unitconverter.storage.PreferencesManager;
import com.convertx.unitconverter.ui.adapters.HistoryAdapter;

import java.util.List;

/**
 * Screen 7: Conversion History backed by SharedPreferences.
 */
public class HistoryActivity extends AppCompatActivity {

    private PreferencesManager prefsManager;
    private HistoryAdapter adapter;
    private RecyclerView rvHistory;
    private LinearLayout layoutEmpty;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        prefsManager = new PreferencesManager(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> Navigator.pop(this));
        findViewById(R.id.btnClearAllHistory).setOnClickListener(v -> confirmClearAll());

        rvHistory = findViewById(R.id.rvHistory);
        layoutEmpty = findViewById(R.id.layoutEmptyHistory);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter(new HistoryAdapter.HistoryActionListener() {
            @Override
            public void onHistoryItemClicked(HistoryEntry entry) {
                Navigator.pushConverter(
                        HistoryActivity.this,
                        entry.getCategory(),
                        entry.getFromUnitId(),
                        entry.getToUnitId(),
                        entry.getInputText()
                );
            }

            @Override
            public void onCopyHistoryItem(HistoryEntry entry) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("ConvertX History", entry.getExpressionText()));
                    Toast.makeText(HistoryActivity.this, R.string.msg_copied, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onDeleteHistoryItem(HistoryEntry entry) {
                prefsManager.removeHistoryEntry(entry.getId());
                loadHistory();
            }
        });
        rvHistory.setAdapter(adapter);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Navigator.pop(HistoryActivity.this);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }

    private void loadHistory() {
        List<HistoryEntry> list = prefsManager.getHistory();
        adapter.submitList(list);
        boolean empty = list.isEmpty();
        rvHistory.setVisibility(empty ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void confirmClearAll() {
        if (prefsManager.getHistory().isEmpty()) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Clear History")
                .setMessage("Delete all saved conversion history?")
                .setPositiveButton("Clear", (dialog, which) -> {
                    prefsManager.clearHistory();
                    loadHistory();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
