package com.psikolojiagi.asistan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

/**
 * Onboarding Tanıtım Ekranı (Uygulama Bilgilendirme Slaytları)
 * 3 bilgilendirme sayfası gösterir ve ilk açılışta SharedPreferences'a tamamlandı bilgisini kaydeder.
 */
public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 vpOnboarding;
    private TabLayout tabLayoutIndicator;
    private Button btnNext;

    private static final String PREFS_NAME = "PsikolojiAgiPrefs";
    private static final String KEY_ONBOARDING_COMPLETED = "onboardingCompleted";
    private static final String KEY_JWT_TOKEN = "jwtToken";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        
        // 1. If already logged in, go directly to Dashboard
        if (!prefs.getString(KEY_JWT_TOKEN, "").isEmpty()) {
            startActivity(new Intent(this, MoodDashboardActivity.class));
            finish();
            return;
        }

        // 2. If onboarding is done but not logged in, go to Auth
        if (prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_onboarding);

        // Bind Views
        vpOnboarding = findViewById(R.id.vpOnboarding);
        tabLayoutIndicator = findViewById(R.id.tabLayoutIndicator);
        btnNext = findViewById(R.id.btnNext);

        // Setup Onboarding Data
        List<OnboardingPage> pages = new ArrayList<>();
        pages.add(new OnboardingPage("Modunu Keşfet", 
                "Günlük modunu, hissettiğin duyguları, yaptığın aktiviteleri ve uykunu kaydederek duygu günlüğü tut.", 
                R.drawable.onboarding_mood));
        pages.add(new OnboardingPage("Grafiklerle Analiz Et", 
                "Haftalık ve aylık duygu durum değişimlerini interaktif grafiklerle izle, modunu etkileyen unsurları keşfet.", 
                R.drawable.onboarding_chart));
        pages.add(new OnboardingPage("Uzman Desteği Al", 
                "Yapay zeka eşleştirme sihirbazı sayesinde sana en uygun psikologları bul ve anında randevu al.", 
                R.drawable.onboarding_therapy));

        // Setup Adapter
        OnboardingAdapter adapter = new OnboardingAdapter(pages);
        vpOnboarding.setAdapter(adapter);

        // Link TabLayout (Indicator Dots) with ViewPager2
        new TabLayoutMediator(tabLayoutIndicator, vpOnboarding, (tab, position) -> {}).attach();

        // Listen for slide changes to update button text
        vpOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (position == pages.size() - 1) {
                    btnNext.setText("Hadi Başlayalım!");
                } else {
                    btnNext.setText("Sonraki");
                }
            }
        });

        // Click Listeners
        btnNext.setOnClickListener(v -> {
            if (vpOnboarding.getCurrentItem() < pages.size() - 1) {
                vpOnboarding.setCurrentItem(vpOnboarding.getCurrentItem() + 1);
            } else {
                completeOnboarding();
            }
        });
    }

    private void completeOnboarding() {
        // SharedPreferences'a tamamlandı bayrağı yaz
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, true).apply();

        // Giriş/Kayıt ekranına yönlendir
        Intent intent = new Intent(OnboardingActivity.this, AuthActivity.class);
        startActivity(intent);
        finish();
    }

    // Onboarding Model Class
    private static class OnboardingPage {
        String title;
        String desc;
        int imageResId;

        OnboardingPage(String title, String desc, int imageResId) {
            this.title = title;
            this.desc = desc;
            this.imageResId = imageResId;
        }
    }

    // ViewPager2 Adapter Class
    private class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.ViewHolder> {
        private final List<OnboardingPage> pages;

        OnboardingAdapter(List<OnboardingPage> pages) {
            this.pages = pages;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_onboarding_page, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            OnboardingPage page = pages.get(position);
            holder.tvTitle.setText(page.title);
            holder.tvDesc.setText(page.desc);
            holder.ivImage.setImageResource(page.imageResId);
        }

        @Override
        public int getItemCount() {
            return pages.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivImage;
            TextView tvTitle, tvDesc;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                ivImage = itemView.findViewById(R.id.ivOnboardingImage);
                tvTitle = itemView.findViewById(R.id.tvOnboardingTitle);
                tvDesc = itemView.findViewById(R.id.tvOnboardingDesc);
            }
        }
    }
}
