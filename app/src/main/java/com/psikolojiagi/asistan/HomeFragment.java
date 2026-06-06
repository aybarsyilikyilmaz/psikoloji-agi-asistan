package com.psikolojiagi.asistan;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.ApiInterface;
import com.psikolojiagi.asistan.api.models.MoodChartResponse;
import com.psikolojiagi.asistan.api.models.MoodEntryResponse;
import com.psikolojiagi.asistan.api.models.MoodStatsResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Ana Sayfa Fragment'ı
 * Haftalık takvim şeridi, istatistikler, bugünün mod kaydı ve günlük ipucu gösterir.
 */
public class HomeFragment extends Fragment {

    private TextView tvGreeting, tvDate;
    private TextView tvAvgMood, tvAvgMoodLabel, tvStreak;
    private CardView todayCard, todayMoodColorCircle;
    private LinearLayout layoutNoEntry, layoutHasEntry;
    private Button btnAddEntry, btnEditEntry;
    private TextView tvTodayMoodScore, tvTodayMoodText, tvTodayTime, tvTodayDetails;
    private ImageView btnLogout;

    // Weekly calendar views
    private TextView[] tvDayNames = new TextView[7];
    private TextView[] tvDayNums = new TextView[7];
    private FrameLayout[] dayFrames = new FrameLayout[7];
    private ImageView[] ivDayChecks = new ImageView[7];
    private LinearLayout[] dayContainers = new LinearLayout[7];

    private ApiInterface apiService;
    private String todayEntryId = null;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Bind top bar
        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvDate = view.findViewById(R.id.tvDate);
        btnLogout = view.findViewById(R.id.btnLogout);

        // Bind stats
        tvAvgMood = view.findViewById(R.id.tvAvgMood);
        tvAvgMoodLabel = view.findViewById(R.id.tvAvgMoodLabel);
        tvStreak = view.findViewById(R.id.tvStreak);

        // Bind today card
        todayCard = view.findViewById(R.id.todayCard);
        layoutNoEntry = view.findViewById(R.id.layoutNoEntry);
        layoutHasEntry = view.findViewById(R.id.layoutHasEntry);
        btnAddEntry = view.findViewById(R.id.btnAddEntry);
        btnEditEntry = view.findViewById(R.id.btnEditEntry);
        todayMoodColorCircle = view.findViewById(R.id.todayMoodColorCircle);
        tvTodayMoodScore = view.findViewById(R.id.tvTodayMoodScore);
        tvTodayMoodText = view.findViewById(R.id.tvTodayMoodText);
        tvTodayTime = view.findViewById(R.id.tvTodayTime);
        tvTodayDetails = view.findViewById(R.id.tvTodayDetails);

        // Bind weekly calendar strip
        int[] dayContainerIds = {R.id.dayContainer0, R.id.dayContainer1, R.id.dayContainer2,
                R.id.dayContainer3, R.id.dayContainer4, R.id.dayContainer5, R.id.dayContainer6};
        int[] dayNameIds = {R.id.tvDayName0, R.id.tvDayName1, R.id.tvDayName2,
                R.id.tvDayName3, R.id.tvDayName4, R.id.tvDayName5, R.id.tvDayName6};
        int[] dayNumIds = {R.id.tvDayNum0, R.id.tvDayNum1, R.id.tvDayNum2,
                R.id.tvDayNum3, R.id.tvDayNum4, R.id.tvDayNum5, R.id.tvDayNum6};
        int[] dayCheckIds = {R.id.ivDayCheck0, R.id.ivDayCheck1, R.id.ivDayCheck2,
                R.id.ivDayCheck3, R.id.ivDayCheck4, R.id.ivDayCheck5, R.id.ivDayCheck6};

        for (int i = 0; i < 7; i++) {
            dayContainers[i] = view.findViewById(dayContainerIds[i]);
            tvDayNames[i] = view.findViewById(dayNameIds[i]);
            tvDayNums[i] = view.findViewById(dayNumIds[i]);
            ivDayChecks[i] = view.findViewById(dayCheckIds[i]);
            // The FrameLayout wrapping the day number
            dayFrames[i] = (FrameLayout) tvDayNums[i].getParent();
        }

        apiService = ApiClient.getApiInterface();

        // Listeners
        btnAddEntry.setOnClickListener(v -> launchEntryActivity(false));
        btnEditEntry.setOnClickListener(v -> launchEntryActivity(true));
        btnLogout.setOnClickListener(v -> logoutUser());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isHidden()) {
            loadDashboardData();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && isAdded()) {
            loadDashboardData();
        }
    }


    // ═══════════════════════════════════════════════
    // ███  DATA LOADING  ███
    // ═══════════════════════════════════════════════

    private void loadDashboardData() {
        if (getContext() == null) return;

        // a) Selamlama
        SharedPreferences prefs = requireContext().getSharedPreferences("PsikolojiAgiPrefs", Context.MODE_PRIVATE);
        String userName = prefs.getString("userName", "");
        if (userName != null && !userName.isEmpty()) {
            tvGreeting.setText("Merhaba, " + userName + " 👋");
        } else {
            tvGreeting.setText("Merhaba 👋");
        }

        // b) Türkçe tarih
        Locale turkishLocale = new Locale("tr", "TR");
        SimpleDateFormat dateFormat = new SimpleDateFormat("d MMMM yyyy, EEEE", turkishLocale);
        tvDate.setText(dateFormat.format(new Date()));

        // c) Haftalık takvim şeridini doldur
        populateWeeklyCalendar();

        // d) İstatistikleri yükle (Son 30 Gün)
        apiService.getMoodStats(30).enqueue(new Callback<MoodStatsResponse>() {
            @Override
            public void onResponse(Call<MoodStatsResponse> call, Response<MoodStatsResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    MoodStatsResponse.MoodStats stats = response.body().data;

                    if (stats.averageMood != null) {
                        tvAvgMood.setText(String.format(Locale.getDefault(), "%.1f", stats.averageMood));
                        tvAvgMoodLabel.setText(getMoodText((int) Math.round(stats.averageMood)));
                    } else {
                        tvAvgMood.setText("-");
                        tvAvgMoodLabel.setText("Kayıt yok");
                    }

                    tvStreak.setText(String.valueOf(stats.streak));
                }
            }

            @Override
            public void onFailure(Call<MoodStatsResponse> call, Throwable t) {
                // Sessizce geç
            }
        });

        // e) Bugünün kaydını yükle
        apiService.getMoodToday().enqueue(new Callback<MoodEntryResponse>() {
            @Override
            public void onResponse(Call<MoodEntryResponse> call, Response<MoodEntryResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    MoodEntryResponse.MoodEntryData todayEntry = response.body().data;
                    todayEntryId = todayEntry._id;
                    showHasEntry(todayEntry);
                } else {
                    todayEntryId = null;
                    showNoEntry();
                }
            }

            @Override
            public void onFailure(Call<MoodEntryResponse> call, Throwable t) {
                if (!isAdded()) return;
                todayEntryId = null;
                showNoEntry();
            }
        });

        // f) Haftalık kayıtları yükle (takvim tiklerini doldurmak için)
        loadWeeklyEntries();
    }

    // ═══════════════════════════════════════════════
    // ███  WEEKLY CALENDAR  ███
    // ═══════════════════════════════════════════════

    private void populateWeeklyCalendar() {
        Locale turkishLocale = new Locale("tr", "TR");
        Calendar cal = Calendar.getInstance(turkishLocale);

        // Haftanın başına git (Pazartesi)
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        int todayDayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        int todayYear = Calendar.getInstance().get(Calendar.YEAR);

        String[] shortDayNames = {"Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"};

        for (int i = 0; i < 7; i++) {
            tvDayNames[i].setText(shortDayNames[i]);
            tvDayNums[i].setText(String.valueOf(cal.get(Calendar.DAY_OF_MONTH)));

            boolean isToday = (cal.get(Calendar.DAY_OF_YEAR) == todayDayOfYear
                    && cal.get(Calendar.YEAR) == todayYear);

            if (isToday) {
                // Bugün — teal daire arka plan, beyaz metin
                dayFrames[i].setBackgroundResource(R.drawable.bg_today_circle);
                tvDayNums[i].setTextColor(Color.WHITE);
                tvDayNames[i].setTextColor(Color.parseColor("#008C8C"));
            } else {
                dayFrames[i].setBackground(null);
                tvDayNums[i].setTextColor(Color.parseColor("#101010"));
                tvDayNames[i].setTextColor(Color.parseColor("#8AABAB"));
            }

            // Tüm tikleri başta gizle
            ivDayChecks[i].setVisibility(View.INVISIBLE);

            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void loadWeeklyEntries() {
        // Son 7 günün chart verisini çek — hangi günlerde kayıt var görmek için
        apiService.getMoodChart(7).enqueue(new Callback<MoodChartResponse>() {
            @Override
            public void onResponse(Call<MoodChartResponse> call, Response<MoodChartResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    markCompletedDays(response.body().data);
                }
            }

            @Override
            public void onFailure(Call<MoodChartResponse> call, Throwable t) {
                // Sessizce geç
            }
        });
    }

    private void markCompletedDays(List<MoodChartResponse.ChartPoint> entries) {
        // Kayıt olan tarihleri Set'e topla
        Set<String> entryDates = new HashSet<>();
        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        for (MoodChartResponse.ChartPoint point : entries) {
            if (point.date != null) {
                // Sadece tarih kısmını al (yyyy-MM-dd)
                String dateKey = point.date.length() >= 10 ? point.date.substring(0, 10) : point.date;
                entryDates.add(dateKey);
            }
        }

        // Haftanın günlerini kontrol et
        Locale turkishLocale = new Locale("tr", "TR");
        Calendar cal = Calendar.getInstance(turkishLocale);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        for (int i = 0; i < 7; i++) {
            String dayStr = isoFormat.format(cal.getTime());
            if (entryDates.contains(dayStr)) {
                ivDayChecks[i].setVisibility(View.VISIBLE);
            }
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    // ═══════════════════════════════════════════════
    // ███  TODAY CARD STATE  ███
    // ═══════════════════════════════════════════════

    private void showNoEntry() {
        layoutNoEntry.setVisibility(View.VISIBLE);
        layoutHasEntry.setVisibility(View.GONE);
    }

    private void showHasEntry(MoodEntryResponse.MoodEntryData entry) {
        layoutNoEntry.setVisibility(View.GONE);
        layoutHasEntry.setVisibility(View.VISIBLE);

        tvTodayMoodScore.setText(String.valueOf(entry.mood));
        todayMoodColorCircle.setCardBackgroundColor(Color.parseColor(getMoodHexColor(entry.mood)));
        tvTodayMoodText.setText("Bugün: " + getMoodText(entry.mood));

        // Format date/time
        try {
            String isoDate = entry.updatedAt != null ? entry.updatedAt : entry.createdAt;
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            Date date = parser.parse(isoDate);
            SimpleDateFormat formatter = new SimpleDateFormat("HH:mm", Locale.getDefault());
            tvTodayTime.setText("Güncelleme: " + formatter.format(date));
        } catch (Exception e) {
            tvTodayTime.setText("Güncellendi");
        }

        // Details string
        StringBuilder details = new StringBuilder();
        if (entry.emotions != null && !entry.emotions.isEmpty()) {
            details.append("Duygular: ");
            for (int i = 0; i < entry.emotions.size(); i++) {
                details.append(capitalize(entry.emotions.get(i)));
                if (i < entry.emotions.size() - 1) details.append(", ");
            }
            details.append("\n");
        }

        if (entry.activities != null && !entry.activities.isEmpty()) {
            details.append("Aktiviteler: ");
            for (int i = 0; i < entry.activities.size(); i++) {
                details.append(capitalize(entry.activities.get(i)));
                if (i < entry.activities.size() - 1) details.append(", ");
            }
        }

        if (details.length() == 0) {
            details.append("Ek detay girilmemiş.");
        }

        tvTodayDetails.setText(details.toString());
    }

    // ═══════════════════════════════════════════════
    // ███  NAVIGATION  ███
    // ═══════════════════════════════════════════════

    private void launchEntryActivity(boolean isEdit) {
        Intent intent = new Intent(requireContext(), MoodEntryActivity.class);
        intent.putExtra("IS_EDIT_MODE", isEdit);
        if (isEdit && todayEntryId != null) {
            intent.putExtra("ENTRY_ID", todayEntryId);
        }
        startActivity(intent);
    }

    private void logoutUser() {
        SharedPreferences prefs = requireContext().getSharedPreferences("PsikolojiAgiPrefs", Context.MODE_PRIVATE);
        prefs.edit().remove("jwtToken").apply();
        ApiClient.setToken(null);

        Intent intent = new Intent(requireContext(), AuthActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    // ═══════════════════════════════════════════════
    // ███  HELPERS  ███
    // ═══════════════════════════════════════════════

    private String getMoodText(int score) {
        if (score <= 2) return "Çok Kötü";
        if (score <= 4) return "Kötü";
        if (score <= 6) return "Nötr";
        if (score <= 8) return "İyi";
        return "Harika";
    }

    private String getMoodHexColor(int score) {
        switch (score) {
            case 1: return "#E57373";
            case 2: return "#FF8A65";
            case 3: return "#FFB74D";
            case 4: return "#FFD54F";
            case 5: return "#FFF176";
            case 6: return "#D4E157";
            case 7: return "#9CCC65";
            case 8: return "#80CBC4";
            case 9: return "#4DB6AC";
            case 10:
            default:
                return "#008C8C";
        }
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return "";
        return str.substring(0, 1).toUpperCase(new Locale("tr")) + str.substring(1);
    }
}
