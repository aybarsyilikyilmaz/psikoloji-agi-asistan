package com.psikolojiagi.asistan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.ApiInterface;
import com.psikolojiagi.asistan.api.models.MoodEntryResponse.MoodEntryData;
import com.psikolojiagi.asistan.api.models.MoodListResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Mod ve Günlük Geçmiş Ekranı
 * Tüm geçmiş kayıtları listeler ve silme olanağı sunar.
 */
public class MoodHistoryActivity extends AppCompatActivity {

    private RecyclerView rvMoodHistory;
    private LinearLayout layoutEmptyHistory;
    private Button btnEmptyAddEntry;
    private ProgressBar pbHistoryLoading;

    private ApiInterface apiService;
    private MoodHistoryAdapter adapter;
    private final List<MoodEntryData> moodEntries = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_history);

        apiService = ApiClient.getApiInterface();

        // Bind Views
        rvMoodHistory = findViewById(R.id.rvMoodHistory);
        layoutEmptyHistory = findViewById(R.id.layoutEmptyHistory);
        btnEmptyAddEntry = findViewById(R.id.btnEmptyAddEntry);
        pbHistoryLoading = findViewById(R.id.pbHistoryLoading);

        // RecyclerView Setup
        rvMoodHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MoodHistoryAdapter(this, moodEntries, this::showDeleteConfirmation);
        rvMoodHistory.setAdapter(adapter);

        btnEmptyAddEntry.setOnClickListener(v -> {
            Intent intent = new Intent(MoodHistoryActivity.this, MoodEntryActivity.class);
            startActivity(intent);
            finish();
        });

        loadHistory();
    }

    private void loadHistory() {
        pbHistoryLoading.setVisibility(View.VISIBLE);
        layoutEmptyHistory.setVisibility(View.GONE);
        rvMoodHistory.setVisibility(View.GONE);

        apiService.getMoodList(1, 50).enqueue(new Callback<MoodListResponse>() {
            @Override
            public void onResponse(Call<MoodListResponse> call, Response<MoodListResponse> response) {
                pbHistoryLoading.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    List<MoodEntryData> entries = response.body().data.entries;
                    
                    moodEntries.clear();
                    if (entries != null && !entries.isEmpty()) {
                        moodEntries.addAll(entries);
                        adapter.notifyDataSetChanged();
                        rvMoodHistory.setVisibility(View.VISIBLE);
                        layoutEmptyHistory.setVisibility(View.GONE);
                    } else {
                        rvMoodHistory.setVisibility(View.GONE);
                        layoutEmptyHistory.setVisibility(View.VISIBLE);
                    }
                } else {
                    rvMoodHistory.setVisibility(View.GONE);
                    layoutEmptyHistory.setVisibility(View.VISIBLE);
                    Toast.makeText(MoodHistoryActivity.this, "Kayıtlar çekilemedi.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MoodListResponse> call, Throwable t) {
                pbHistoryLoading.setVisibility(View.GONE);
                rvMoodHistory.setVisibility(View.GONE);
                layoutEmptyHistory.setVisibility(View.VISIBLE);
                Toast.makeText(MoodHistoryActivity.this, "Bağlantı Hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteConfirmation(MoodEntryData entry, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Kayıt Silinsin mi?")
                .setMessage("Bu mod kaydını ve günlüğünüzü silmek istediğinizden emin misiniz?")
                .setPositiveButton("Sil", (dialog, which) -> deleteEntry(entry, position))
                .setNegativeButton("İptal", null)
                .show();
    }

    private void deleteEntry(MoodEntryData entry, int position) {
        pbHistoryLoading.setVisibility(View.VISIBLE);
        
        apiService.deleteMoodEntry(entry._id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                pbHistoryLoading.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    moodEntries.remove(position);
                    adapter.notifyItemRemoved(position);
                    adapter.notifyItemRangeChanged(position, moodEntries.size());
                    
                    Toast.makeText(MoodHistoryActivity.this, "Kayıt silindi.", Toast.LENGTH_SHORT).show();
                    
                    if (moodEntries.isEmpty()) {
                        rvMoodHistory.setVisibility(View.GONE);
                        layoutEmptyHistory.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(MoodHistoryActivity.this, "Silme başarısız oldu.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                pbHistoryLoading.setVisibility(View.GONE);
                Toast.makeText(MoodHistoryActivity.this, "Hata oluştu: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
