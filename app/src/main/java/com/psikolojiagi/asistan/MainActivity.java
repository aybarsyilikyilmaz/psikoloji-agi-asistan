package com.psikolojiagi.asistan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.psikolojiagi.asistan.api.ApiClient;

/**
 * Başlangıç (Splash & Router) Ekranı
 * Onboarding durumunu ve kullanıcı oturumunu (JWT) kontrol ederek uygun ekrana yönlendirir.
 */
public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "PsikolojiAgiPrefs";
    private static final String KEY_ONBOARDING_COMPLETED = "onboardingCompleted";
    private static final String KEY_JWT_TOKEN = "jwtToken";
    private static final String KEY_USER_ROLE = "userRole";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Splash ekranını 1.5 saniye gösterip yönlendirme yapalım
        new Handler().postDelayed(this::routeUser, 1500);
    }

    private void routeUser() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String jwtToken = prefs.getString(KEY_JWT_TOKEN, "");
        String userRole = prefs.getString(KEY_USER_ROLE, "");

        if (jwtToken != null && !jwtToken.trim().isEmpty()) {
            // Giriş yapılmışsa, dinamik token'ı setle ve Dashboard'a yönlendir
            ApiClient.setToken(jwtToken);
            
            Intent intent;
            if ("psychologist".equals(userRole)) {
                intent = new Intent(MainActivity.this, PsychologistDashboardActivity.class);
            } else {
                intent = new Intent(MainActivity.this, MoodDashboardActivity.class);
            }
            startActivity(intent);
        } else {
            // Giriş yoksa her zaman tanıtım ekranına (Onboarding) yönlendir
            Intent intent = new Intent(MainActivity.this, OnboardingActivity.class);
            startActivity(intent);
        }
        finish();
    }
}
