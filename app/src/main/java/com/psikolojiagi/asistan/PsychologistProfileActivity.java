package com.psikolojiagi.asistan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.ApiInterface;
import com.psikolojiagi.asistan.api.models.Psychologist;
import com.psikolojiagi.asistan.api.models.PsychologistDetailResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Uygulama İçi Psikolog Profil Görüntüleyici (Native)
 */
public class PsychologistProfileActivity extends AppCompatActivity {

    private ProgressBar pbProfileLoading;
    private ImageView ivProfileAvatar;
    private TextView tvProfileInitials, tvProfileName, tvProfileTitle, tvProfileExpertise;
    private TextView tvProfileAbout, tvProfileEducation, tvProfileCity, tvProfileWage;
    
    private String slug;

    private Psychologist loadedProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_psychologist_profile);

        pbProfileLoading = findViewById(R.id.pbProfileLoading);
        ivProfileAvatar = findViewById(R.id.ivProfileAvatar);
        tvProfileInitials = findViewById(R.id.tvProfileInitials);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileTitle = findViewById(R.id.tvProfileTitle);
        tvProfileExpertise = findViewById(R.id.tvProfileExpertise);
        tvProfileAbout = findViewById(R.id.tvProfileAbout);
        tvProfileEducation = findViewById(R.id.tvProfileEducation);
        tvProfileCity = findViewById(R.id.tvProfileCity);
        tvProfileWage = findViewById(R.id.tvProfileWage);

        ImageButton btnClose = findViewById(R.id.btnCloseProfile);
        Button btnBookAppointment = findViewById(R.id.btnBookAppointment);

        // Kapat butonu
        btnClose.setOnClickListener(v -> finish());

        // Slug bilgisini intent'ten al
        slug = getIntent().getStringExtra("PROFILE_SLUG");
        if (slug == null || slug.isEmpty()) {
            Toast.makeText(this, "Profil bilgisi eksik.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Backend'den profili çek
        fetchProfileDetails();

        // Randevu Al butonu (Artık yeni sayfayı açıyor)
        btnBookAppointment.setOnClickListener(v -> {
            if (loadedProfile == null) {
                Toast.makeText(this, "Profil yükleniyor, lütfen bekleyin.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(PsychologistProfileActivity.this, AppointmentBookingActivity.class);
            intent.putExtra("PSYCHOLOGIST_NAME", loadedProfile.getFullName());
            intent.putExtra("PSYCHOLOGIST_TITLE", loadedProfile.getTitle());
            intent.putExtra("PSYCHOLOGIST_IMAGE", loadedProfile.getImage());
            intent.putExtra("PSYCHOLOGIST_SLUG", loadedProfile.getSlug());
            startActivity(intent);
        });
    }

    private void fetchProfileDetails() {
        pbProfileLoading.setVisibility(View.VISIBLE);

        ApiInterface apiService = ApiClient.getClient().create(ApiInterface.class);
        Call<PsychologistDetailResponse> call = apiService.getPsychologistBySlug(slug);

        call.enqueue(new Callback<PsychologistDetailResponse>() {
            @Override
            public void onResponse(Call<PsychologistDetailResponse> call, Response<PsychologistDetailResponse> response) {
                pbProfileLoading.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    Psychologist profile = response.body().getData();
                    if (profile != null) {
                        populateProfile(profile);
                    } else {
                        showError();
                    }
                } else {
                    showError();
                }
            }

            @Override
            public void onFailure(Call<PsychologistDetailResponse> call, Throwable t) {
                pbProfileLoading.setVisibility(View.GONE);
                Toast.makeText(PsychologistProfileActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateProfile(Psychologist profile) {
        this.loadedProfile = profile;
        String fullName = profile.getFullName();
        tvProfileName.setText(fullName);

        // Uzmanlık ve Unvan
        String exp = profile.getExpertise();
        tvProfileExpertise.setText(exp != null && !exp.isEmpty() ? exp : "Uzmanlık belirtilmemiş");

        String title = profile.getTitle();
        tvProfileTitle.setText(title != null && !title.isEmpty() ? title : "Uzman");

        // Hakkında
        String about = profile.getAboutMe();
        if (about != null && !about.isEmpty()) {
            // HTML tagları veya markdown varsa temizlenebilir ama şimdilik düz set edelim
            tvProfileAbout.setText(about);
        }

        // Eğitim
        String edu = profile.getEducation();
        if (edu != null && !edu.isEmpty()) {
            tvProfileEducation.setText(edu);
        }

        // Şehir
        String city = profile.getCity();
        if (city != null && !city.isEmpty()) {
            tvProfileCity.setText(city);
        }

        // Ücret
        Psychologist.HourlyWage wage = profile.getHourlyWage();
        if (wage != null && wage.getPrice() != null && !wage.getPrice().isEmpty()) {
            tvProfileWage.setText(wage.getPrice() + " ₺");
        }

        // Fotoğraf / Avatar
        String imageUrl = profile.getImage();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            if (!imageUrl.startsWith("http")) {
                String baseUrl = ApiClient.BASE_URL;
                if (baseUrl.endsWith("/")) {
                    baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
                }
                imageUrl = baseUrl + imageUrl;
            }
            ivProfileAvatar.setVisibility(View.VISIBLE);
            tvProfileInitials.setVisibility(View.GONE);
            Glide.with(this)
                 .load(imageUrl)
                 .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                 .skipMemoryCache(true)
                 .centerCrop()
                 .into(ivProfileAvatar);
        } else {
            ivProfileAvatar.setVisibility(View.GONE);
            tvProfileInitials.setVisibility(View.VISIBLE);
            
            // Baş harflerini bul
            if (fullName != null && !fullName.isEmpty()) {
                String[] parts = fullName.split(" ");
                StringBuilder initials = new StringBuilder();
                for (String part : parts) {
                    if (part.matches("^[a-zA-ZĞÜŞİÖÇğüşiöç].*")) {
                        initials.append(part.charAt(0));
                        if (initials.length() == 2) break;
                    }
                }
                tvProfileInitials.setText(initials.toString().toUpperCase());
            }
        }
    }

    private void showError() {
        Toast.makeText(this, "Profil yüklenirken bir hata oluştu.", Toast.LENGTH_SHORT).show();
    }
}
