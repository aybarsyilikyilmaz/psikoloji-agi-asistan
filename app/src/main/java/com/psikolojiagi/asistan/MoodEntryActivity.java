package com.psikolojiagi.asistan;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;
import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.ApiInterface;
import com.psikolojiagi.asistan.api.models.MoodCreateRequest;
import com.psikolojiagi.asistan.api.models.MoodEntryResponse;
import com.psikolojiagi.asistan.api.models.MoodEnumsResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Mod ve Günlük Kayıt Giriş Ekranı
 * Slider'lar, metin girişleri ve dinamik Chip'ler aracılığıyla veri toplar ve sunucuya gönderir.
 */
public class MoodEntryActivity extends AppCompatActivity {

    private TextView tvMoodEmoji, tvMoodScoreText;
    private Slider sliderMood, sliderSleepHours, sliderSleepQuality, sliderEnergy;
    private TextView tvSleepHoursLabel, tvSleepQualityLabel, tvEnergyLabel, tvEntryHeaderTitle;
    private ChipGroup chipGroupEmotions, chipGroupActivities, chipGroupTriggers;
    private TextInputEditText etNote;
    private SwitchCompat switchShare;
    private Button btnSave;

    private ApiInterface apiService;
    private boolean isEditMode = false;
    private String entryId = null;

    private List<String> availableEmotions = new ArrayList<>();
    private List<String> availableActivities = new ArrayList<>();
    private List<String> availableTriggers = new ArrayList<>();

    private List<String> preSelectedEmotions = new ArrayList<>();
    private List<String> preSelectedActivities = new ArrayList<>();
    private List<String> preSelectedTriggers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_entry);

        apiService = ApiClient.getApiInterface();

        // Check Mode
        if (getIntent() != null) {
            isEditMode = getIntent().getBooleanExtra("IS_EDIT_MODE", false);
            entryId = getIntent().getStringExtra("ENTRY_ID");
        }

        // Bind Views
        tvEntryHeaderTitle = findViewById(R.id.tvEntryHeaderTitle);
        tvMoodEmoji = findViewById(R.id.tvMoodEmoji);
        tvMoodScoreText = findViewById(R.id.tvMoodScoreText);
        sliderMood = findViewById(R.id.sliderMood);
        
        tvSleepHoursLabel = findViewById(R.id.tvSleepHoursLabel);
        sliderSleepHours = findViewById(R.id.sliderSleepHours);
        
        tvSleepQualityLabel = findViewById(R.id.tvSleepQualityLabel);
        sliderSleepQuality = findViewById(R.id.sliderSleepQuality);
        
        tvEnergyLabel = findViewById(R.id.tvEnergyLabel);
        sliderEnergy = findViewById(R.id.sliderEnergy);
        
        chipGroupEmotions = findViewById(R.id.chipGroupEmotions);
        chipGroupActivities = findViewById(R.id.chipGroupActivities);
        chipGroupTriggers = findViewById(R.id.chipGroupTriggers);
        
        etNote = findViewById(R.id.etNote);
        switchShare = findViewById(R.id.switchShare);
        btnSave = findViewById(R.id.btnSave);

        if (isEditMode) {
            tvEntryHeaderTitle.setText("Mod Kaydını Güncelle");
            btnSave.setText("Kaydı Güncelle");
        }

        setupSliders();
        loadEnumsAndData();

        btnSave.setOnClickListener(v -> saveMoodEntry());
    }

    private void setupSliders() {
        // Mood Score Slider
        sliderMood.addOnChangeListener((slider, value, fromUser) -> {
            int score = (int) value;
            tvMoodEmoji.setText(getMoodEmoji(score));
            tvMoodScoreText.setText(score + " - " + getMoodLabelText(score));
        });

        // Sleep Hours Slider
        sliderSleepHours.addOnChangeListener((slider, value, fromUser) -> {
            tvSleepHoursLabel.setText(String.format(Locale.getDefault(), "Uyku Süresi: %.1f Saat", value));
        });

        // Sleep Quality Slider
        sliderSleepQuality.addOnChangeListener((slider, value, fromUser) -> {
            tvSleepQualityLabel.setText(String.format(Locale.getDefault(), "Uyku Kalitesi: %d / 5", (int) value));
        });

        // Energy Slider
        sliderEnergy.addOnChangeListener((slider, value, fromUser) -> {
            tvEnergyLabel.setText(String.format(Locale.getDefault(), "Enerji Seviyesi: %d / 5", (int) value));
        });
    }

    private void loadEnumsAndData() {
        // Enums listesini yükle
        apiService.getMoodEnums().enqueue(new Callback<MoodEnumsResponse>() {
            @Override
            public void onResponse(Call<MoodEnumsResponse> call, Response<MoodEnumsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    MoodEnumsResponse.MoodEnums enums = response.body().data;
                    
                    availableEmotions = enums.emotions;
                    availableActivities = enums.activities;
                    availableTriggers = enums.triggers;

                    if (isEditMode && entryId != null) {
                        // Edit modundaysak önce bugünün verisini çek, sonra chip'leri oluştur
                        loadTodayData();
                    } else {
                        // Yeni kayıt ise direkt boş seçili chip'leri çiz
                        populateChips();
                    }
                } else {
                    Toast.makeText(MoodEntryActivity.this, "Seçenekler yüklenemedi.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MoodEnumsResponse> call, Throwable t) {
                Toast.makeText(MoodEntryActivity.this, "Seçenekler yüklenemedi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTodayData() {
        apiService.getMoodToday().enqueue(new Callback<MoodEntryResponse>() {
            @Override
            public void onResponse(Call<MoodEntryResponse> call, Response<MoodEntryResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    MoodEntryResponse.MoodEntryData data = response.body().data;
                    
                    // Sliders
                    sliderMood.setValue(data.mood);
                    if (data.sleepHours != null) sliderSleepHours.setValue(data.sleepHours.floatValue());
                    if (data.sleepQuality != null) sliderSleepQuality.setValue(data.sleepQuality);
                    if (data.energyLevel != null) sliderEnergy.setValue(data.energyLevel);
                    
                    // Notes & Sharing
                    if (data.note != null) etNote.setText(data.note);
                    switchShare.setChecked(data.isSharedWithTherapist);

                    // Pre-selections
                    preSelectedEmotions = data.emotions != null ? data.emotions : new ArrayList<>();
                    preSelectedActivities = data.activities != null ? data.activities : new ArrayList<>();
                    preSelectedTriggers = data.triggers != null ? data.triggers : new ArrayList<>();
                }
                
                // Chip'leri çiz ve seçilileri ayarla
                populateChips();
            }

            @Override
            public void onFailure(Call<MoodEntryResponse> call, Throwable t) {
                populateChips();
                Toast.makeText(MoodEntryActivity.this, "Mevcut veri çekilemedi, boş form yüklendi.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateChips() {
        chipGroupEmotions.removeAllViews();
        chipGroupActivities.removeAllViews();
        chipGroupTriggers.removeAllViews();

        ColorStateList bgColors = getResources().getColorStateList(R.color.chip_mood_bg_color);
        ColorStateList textColors = getResources().getColorStateList(R.color.chip_mood_text_color);

        // 1. Emotions
        for (String emotion : availableEmotions) {
            Chip chip = createChip(emotion, bgColors, textColors);
            if (preSelectedEmotions.contains(emotion)) {
                chip.setChecked(true);
            }
            chipGroupEmotions.addView(chip);
        }

        // 2. Activities
        for (String activity : availableActivities) {
            Chip chip = createChip(activity, bgColors, textColors);
            if (preSelectedActivities.contains(activity)) {
                chip.setChecked(true);
            }
            chipGroupActivities.addView(chip);
        }

        // 3. Triggers
        for (String trigger : availableTriggers) {
            Chip chip = createChip(trigger, bgColors, textColors);
            if (preSelectedTriggers.contains(trigger)) {
                chip.setChecked(true);
            }
            chipGroupTriggers.addView(chip);
        }
    }

    private Chip createChip(String text, ColorStateList bgColors, ColorStateList textColors) {
        Chip chip = new Chip(this);
        chip.setText(capitalize(text));
        chip.setTag(text); // API'ye ham halini göndermek için tag'e yazıyoruz
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);
        chip.setChipBackgroundColor(bgColors);
        chip.setTextColor(textColors);
        chip.setChipStrokeWidth(0f);
        return chip;
    }

    private void saveMoodEntry() {
        btnSave.setEnabled(false);

        // Get selections
        int mood = (int) sliderMood.getValue();
        double sleepHours = sliderSleepHours.getValue();
        int sleepQuality = (int) sliderSleepQuality.getValue();
        int energy = (int) sliderEnergy.getValue();
        String note = etNote.getText().toString().trim();
        boolean isShared = switchShare.isChecked();

        List<String> selectedEmotions = getSelectedChipTags(chipGroupEmotions);
        List<String> selectedActivities = getSelectedChipTags(chipGroupActivities);
        List<String> selectedTriggers = getSelectedChipTags(chipGroupTriggers);

        // Request Body
        MoodCreateRequest request = new MoodCreateRequest();
        request.mood = mood;
        request.emotions = selectedEmotions;
        request.sleepHours = sleepHours;
        request.sleepQuality = sleepQuality;
        request.energyLevel = energy;
        if (!note.isEmpty()) {
            request.note = note;
        }
        request.activities = selectedActivities;
        request.triggers = selectedTriggers;

        // POST /api/mood (Upsert)
        apiService.createMoodEntry(request).enqueue(new Callback<MoodEntryResponse>() {
            @Override
            public void onResponse(Call<MoodEntryResponse> call, Response<MoodEntryResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    String savedId = response.body().data._id;
                    
                    // Paylaşım ayarını güncelle (PUT /api/mood/:id)
                    updateSharingStatus(savedId, isShared);
                } else {
                    btnSave.setEnabled(true);
                    Toast.makeText(MoodEntryActivity.this, "Kayıt başarısız oldu.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MoodEntryResponse> call, Throwable t) {
                btnSave.setEnabled(true);
                Toast.makeText(MoodEntryActivity.this, "Sunucu bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateSharingStatus(String id, boolean isShared) {
        MoodCreateRequest updateReq = new MoodCreateRequest();
        // PUT isteğinde sadece paylaşım durumunu da göndermek yeterlidir, ya da tüm nesneyi
        // isSharedWithTherapist alanını PUT API'de update etmek için body'ye eklemeliyiz.
        // ApiInterface'te updateMoodEntry(id, request) modelini kullanıyoruz.
        // request.isSharedWithTherapist alanı için MoodCreateRequest class'ını güncelleyebiliriz veya bir boolean parametre ekleyebiliriz.
        // Gelin MoodCreateRequest.java dosyasına public Boolean isSharedWithTherapist ekleyelim.
        // Hemen onu setleyelim:
        
        com.psikolojiagi.asistan.api.models.MoodCreateRequest shareReq = new com.psikolojiagi.asistan.api.models.MoodCreateRequest();
        // model sınıfını zenginleştirip direct çağıracağız.
        shareReq.isSharedWithTherapist = isShared;

        apiService.updateMoodEntry(id, shareReq).enqueue(new Callback<MoodEntryResponse>() {
            @Override
            public void onResponse(Call<MoodEntryResponse> call, Response<MoodEntryResponse> response) {
                Toast.makeText(MoodEntryActivity.this, "Kaydınız başarıyla yüklendi.", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Call<MoodEntryResponse> call, Throwable t) {
                // Paylaşım güncellenemese bile ana kayıt yapılmıştır
                Toast.makeText(MoodEntryActivity.this, "Kayıt kaydedildi ancak paylaşım durumu güncellenemedi.", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private List<String> getSelectedChipTags(ChipGroup chipGroup) {
        List<String> selected = new ArrayList<>();
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            Chip chip = (Chip) chipGroup.getChildAt(i);
            if (chip.isChecked()) {
                selected.add((String) chip.getTag());
            }
        }
        return selected;
    }

    private String getMoodEmoji(int score) {
        if (score <= 2) return "😢";
        if (score <= 4) return "😕";
        if (score <= 6) return "😐";
        if (score <= 8) return "😊";
        return "😁";
    }

    private String getMoodLabelText(int score) {
        if (score <= 2) return "Çok Kötü";
        if (score <= 4) return "Kötü";
        if (score <= 6) return "Nötr";
        if (score <= 8) return "İyi";
        return "Harika";
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return "";
        return str.substring(0, 1).toUpperCase(new Locale("tr")) + str.substring(1);
    }
}
