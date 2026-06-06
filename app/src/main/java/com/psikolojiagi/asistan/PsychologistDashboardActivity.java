package com.psikolojiagi.asistan;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class PsychologistDashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_psychologist_dashboard);

        // Ensure token is set
        String token = getSharedPreferences("PsikolojiAgiPrefs", MODE_PRIVATE)
                .getString("jwtToken", null);
        if (token != null && !token.isEmpty()) {
            com.psikolojiagi.asistan.api.ApiClient.setToken(token);
        }

        bottomNav = findViewById(R.id.psyBottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment target;
            String tag;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_psy_appointments) {
                tag = "appointments";
                target = getSupportFragmentManager().findFragmentByTag(tag);
                if (target == null) target = new PsyAppointmentsFragment();
            } else if (itemId == R.id.nav_psy_clients) {
                tag = "clients";
                target = getSupportFragmentManager().findFragmentByTag(tag);
                if (target == null) target = new PsyClientsFragment();
            } else if (itemId == R.id.nav_psy_calendar) {
                tag = "calendar";
                target = getSupportFragmentManager().findFragmentByTag(tag);
                if (target == null) target = new PsyCalendarFragment();
            } else if (itemId == R.id.nav_psy_profile) {
                tag = "profile";
                target = getSupportFragmentManager().findFragmentByTag(tag);
                if (target == null) target = new PsyProfileFragment();
            } else {
                return false;
            }

            getSupportFragmentManager()
                    .beginTransaction()
                    .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                    .replace(R.id.psyFragmentContainer, target, tag)
                    .commit();

            activeFragment = target;
            return true;
        });

        // Initial tab: Appointments
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_psy_appointments);
        }
    }
}
