package com.psikolojiagi.asistan;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Ana Ekran — 4 Tablı Bottom Navigation Barındırıcısı
 */
public class MoodDashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_dashboard);

        // JWT Token'ı SharedPreferences'tan yükle
        String token = getSharedPreferences("PsikolojiAgiPrefs", MODE_PRIVATE)
                .getString("jwtToken", null);
        if (token != null && !token.isEmpty()) {
            com.psikolojiagi.asistan.api.ApiClient.setToken(token);
        }

        bottomNav = findViewById(R.id.bottomNav);

        // İlk yükleme: HomeFragment
        if (savedInstanceState == null) {
            activeFragment = new HomeFragment();
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, activeFragment, "home")
                    .commit();
        }

        // Bottom Navigation seçim dinleyicisi
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment target;
            String tag;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                tag = "home";
                target = getSupportFragmentManager().findFragmentByTag(tag);
                if (target == null) target = new HomeFragment();
            } else if (itemId == R.id.nav_insights) {
                tag = "insights";
                target = getSupportFragmentManager().findFragmentByTag(tag);
                if (target == null) target = new InsightsFragment();
            } else if (itemId == R.id.nav_explore) {
                tag = "explore";
                target = getSupportFragmentManager().findFragmentByTag(tag);
                if (target == null) target = new ExploreFragment();
            } else if (itemId == R.id.nav_match) {
                tag = "match";
                target = getSupportFragmentManager().findFragmentByTag(tag);
                if (target == null) target = new MatchFragment();
            } else {
                return false;
            }

            // Fragment'i değiştir
            getSupportFragmentManager()
                    .beginTransaction()
                    .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                    .replace(R.id.fragmentContainer, target, tag)
                    .commit();

            activeFragment = target;
            return true;
        });

        // Varsayılan olarak ilk sekmeyi seç
        bottomNav.setSelectedItemId(R.id.nav_home);
    }
}

