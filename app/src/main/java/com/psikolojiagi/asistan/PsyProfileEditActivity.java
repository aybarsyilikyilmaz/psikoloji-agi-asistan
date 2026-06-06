package com.psikolojiagi.asistan;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.models.ProfileUpdateRequest;
import com.psikolojiagi.asistan.api.models.Psychologist;
import com.psikolojiagi.asistan.api.models.PsychologistDetailResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PsyProfileEditActivity extends AppCompatActivity {

    private ImageButton btnBackEdit;
    private MaterialButton btnSaveProfile, btnSelectExpertises;
    private TextInputEditText etEditProfession, etEditAboutMe;
    private TextView tvSelectedExpertisesSummary;

    // Available expertises from MasterData in database
    private final String[] allExpertises = {
            "Depresyon", "Anksiyete", "Panik Atak", "İlişki Problemleri", "Boşanma Süreci",
            "Sınav Kaygısı", "Davranış Bozuklukları", "Anksiyete(Kaygı)Bozuklukları",
            "Obsesif Kompulsif Bozukluk(OKB)", "Travma Sonrası Stres Bozukluğu(TSSB)",
            "Sosyal Fobi", "Özgüven Sorunları", "Öfke Kontrolü", "Yeme Bozuklukları(Anoreksiya, Bulimia)",
            "Bağımlılık(Alkol, Madde, Teknoloji)", "Yas Süreci", "Tükenmişlik Sendromu",
            "Uyku Bozuklukları", "Kişilik Bozuklukları", "Bipolar Bozukluk", "İletişim Sorunları",
            "Aldatma / Aldatılma", "Kıskançlık", "Aile İçi Çatışmalar", "Ebeveynlik Tutumları",
            "Cinsel İsteksizlik", "Vajinismus", "Erken Boşalma", "Erektil Disfonksiyon(Sertleşme Sorunu)",
            "Dikkat Eksikliği ve Hiperaktivite Bozukluğu(DEHB)", "Akran Zorbalığı",
            "Otizm Spektrum Bozukluğu", "Tuvalet Eğitimi Sorunları", "Ergenlik Çatışmaları",
            "Öğrenme Güçlüğü(Disleksi)", "Okul Reddi"
    };

    private boolean[] checkedExpertises;
    private List<String> selectedExpertises = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_psy_profile_edit);

        btnBackEdit = findViewById(R.id.btnBackEdit);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnSelectExpertises = findViewById(R.id.btnSelectExpertises);
        etEditProfession = findViewById(R.id.etEditProfession);
        etEditAboutMe = findViewById(R.id.etEditAboutMe);
        tvSelectedExpertisesSummary = findViewById(R.id.tvSelectedExpertisesSummary);

        checkedExpertises = new boolean[allExpertises.length];

        btnBackEdit.setOnClickListener(v -> finish());
        btnSelectExpertises.setOnClickListener(v -> showExpertiseDialog());
        btnSaveProfile.setOnClickListener(v -> saveProfileChanges());

        loadCurrentProfile();
    }

    private void loadCurrentProfile() {
        ApiClient.getApiInterface().getMyProfile().enqueue(new Callback<PsychologistDetailResponse>() {
            @Override
            public void onResponse(Call<PsychologistDetailResponse> call, Response<PsychologistDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    prefillFields(response.body().getData());
                } else {
                    Toast.makeText(PsyProfileEditActivity.this, "Mevcut profil yüklenemedi.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PsychologistDetailResponse> call, Throwable t) {
                Toast.makeText(PsyProfileEditActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void prefillFields(Psychologist profile) {
        etEditProfession.setText(profile.getTitle());
        etEditAboutMe.setText(profile.getAboutMe());

        // Parse expertises
        String expStr = profile.getExpertise();
        if (expStr != null && !expStr.isEmpty()) {
            String[] exps = expStr.split(", ");
            selectedExpertises.clear();
            selectedExpertises.addAll(Arrays.asList(exps));
            tvSelectedExpertisesSummary.setText(TextUtils.join(", ", selectedExpertises));

            // Set checked states
            for (int i = 0; i < allExpertises.length; i++) {
                if (selectedExpertises.contains(allExpertises[i])) {
                    checkedExpertises[i] = true;
                }
            }
        }
    }

    private void showExpertiseDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Uzmanlık Alanı Seçin (En fazla 5)");
        builder.setMultiChoiceItems(allExpertises, checkedExpertises, (dialog, which, isChecked) -> {
            if (isChecked) {
                // Limit to 5
                int count = 0;
                for (boolean b : checkedExpertises) {
                    if (b) count++;
                }
                if (count > 5) {
                    checkedExpertises[which] = false;
                    ((AlertDialog) dialog).getListView().setItemChecked(which, false);
                    Toast.makeText(PsyProfileEditActivity.this, "En fazla 5 uzmanlık alanı seçebilirsiniz.", Toast.LENGTH_SHORT).show();
                } else {
                    if (!selectedExpertises.contains(allExpertises[which])) {
                        selectedExpertises.add(allExpertises[which]);
                    }
                }
            } else {
                selectedExpertises.remove(allExpertises[which]);
            }
        });

        builder.setPositiveButton("Tamam", (dialog, which) -> {
            if (selectedExpertises.isEmpty()) {
                tvSelectedExpertisesSummary.setText("Hiçbiri seçilmedi.");
            } else {
                tvSelectedExpertisesSummary.setText(TextUtils.join(", ", selectedExpertises));
            }
        });

        builder.setNegativeButton("İptal", null);
        builder.create().show();
    }

    private void saveProfileChanges() {
        String profession = etEditProfession.getText().toString().trim();
        String aboutMe = etEditAboutMe.getText().toString().trim();

        if (profession.isEmpty()) {
            Toast.makeText(this, "Lütfen unvanınızı girin.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (aboutMe.length() < 500 || aboutMe.length() > 1500) {
            Toast.makeText(this, "Hakkımda alanı en az 500, en fazla 1500 karakter olmalıdır.\nŞu anki karakter sayısı: " + aboutMe.length(), Toast.LENGTH_LONG).show();
            return;
        }

        if (selectedExpertises.isEmpty()) {
            Toast.makeText(this, "Lütfen en az 1 uzmanlık alanı seçin.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSaveProfile.setEnabled(false);
        btnSaveProfile.setText("...");

        ProfileUpdateRequest request = new ProfileUpdateRequest(profession, aboutMe, selectedExpertises);
        ApiClient.getApiInterface().updateProfile(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("Kaydet");
                
                if (response.isSuccessful()) {
                    Toast.makeText(PsyProfileEditActivity.this, "Profil başarıyla güncellendi!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(PsyProfileEditActivity.this, "Güncelleme başarısız oldu.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("Kaydet");
                Toast.makeText(PsyProfileEditActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
