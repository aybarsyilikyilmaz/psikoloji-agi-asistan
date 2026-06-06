package com.psikolojiagi.asistan;

import android.graphics.Color;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.ApiInterface;
import com.psikolojiagi.asistan.api.models.MoodChartResponse;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.psikolojiagi.asistan.api.models.MoodStatsResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Mod İstatistikleri ve Trend Grafikleri Ekranı
 * MPAndroidChart kullanarak line chart çizer, son 7/30 gün bazında filtreler.
 */
public class MoodChartActivity extends AppCompatActivity {

    private Button btnFilter7Days, btnFilter30Days;
    private LineChart lineChartMood;
    private TextView tvMaxMood, tvMinMood, tvAvgSleep, tvAvgSleepQuality;
    private TextView tvTopEmotions, tvTopActivities, tvTopTriggers;
    private ProgressBar pbChartLoading;

    private ApiInterface apiService;
    private int selectedDaysFilter = 7;
    private final List<String> chartDateLabels = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_chart);

        apiService = ApiClient.getApiInterface();

        // Bind Views
        btnFilter7Days = findViewById(R.id.btnFilter7Days);
        btnFilter30Days = findViewById(R.id.btnFilter30Days);
        lineChartMood = findViewById(R.id.lineChartMood);
        
        tvMaxMood = findViewById(R.id.tvMaxMood);
        tvMinMood = findViewById(R.id.tvMinMood);
        tvAvgSleep = findViewById(R.id.tvAvgSleep);
        tvAvgSleepQuality = findViewById(R.id.tvAvgSleepQuality);
        
        tvTopEmotions = findViewById(R.id.tvTopEmotions);
        tvTopActivities = findViewById(R.id.tvTopActivities);
        tvTopTriggers = findViewById(R.id.tvTopTriggers);
        
        pbChartLoading = findViewById(R.id.pbChartLoading);

        // Chart Init Settings
        setupChart();

        // Listeners
        btnFilter7Days.setOnClickListener(v -> updateFilter(7));
        btnFilter30Days.setOnClickListener(v -> updateFilter(30));

        loadChartData();
    }

    private void setupChart() {
        lineChartMood.getDescription().setEnabled(false);
        lineChartMood.setTouchEnabled(true);
        lineChartMood.setDragEnabled(true);
        lineChartMood.setScaleEnabled(true);
        lineChartMood.setDrawGridBackground(false);
        lineChartMood.setPinchZoom(true);
        lineChartMood.setExtraBottomOffset(10f);

        // X Axis
        XAxis xAxis = lineChartMood.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.parseColor("#4A7070")); // text_sub color
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int idx = (int) value;
                if (idx >= 0 && idx < chartDateLabels.size()) {
                    return chartDateLabels.get(idx);
                }
                return "";
            }
        });

        // Y Axis (Left)
        YAxis leftAxis = lineChartMood.getAxisLeft();
        leftAxis.setAxisMaximum(10f);
        leftAxis.setAxisMinimum(1f);
        leftAxis.setLabelCount(5, true);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#E0F4F4")); // divider light color
        leftAxis.setTextColor(Color.parseColor("#4A7070"));

        // Y Axis (Right)
        lineChartMood.getAxisRight().setEnabled(false);
    }

    private void updateFilter(int days) {
        if (selectedDaysFilter == days) return;
        selectedDaysFilter = days;

        if (days == 7) {
            btnFilter7Days.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#008C8C")));
            btnFilter7Days.setTextColor(Color.WHITE);
            btnFilter30Days.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
            btnFilter30Days.setTextColor(Color.parseColor("#008C8C"));
        } else {
            btnFilter30Days.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#008C8C")));
            btnFilter30Days.setTextColor(Color.WHITE);
            btnFilter7Days.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
            btnFilter7Days.setTextColor(Color.parseColor("#008C8C"));
        }

        loadChartData();
    }

    private void loadChartData() {
        pbChartLoading.setVisibility(View.VISIBLE);
        lineChartMood.setVisibility(View.INVISIBLE);

        // 1. Fetch Chart time series
        apiService.getMoodChart(selectedDaysFilter).enqueue(new Callback<MoodChartResponse>() {
            @Override
            public void onResponse(Call<MoodChartResponse> call, Response<MoodChartResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    renderChart(response.body().data);
                } else {
                    Toast.makeText(MoodChartActivity.this, "Grafik verileri çekilemedi.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MoodChartResponse> call, Throwable t) {
                Toast.makeText(MoodChartActivity.this, "Bağlantı Hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // 2. Fetch Stats summary
        apiService.getMoodStats(selectedDaysFilter).enqueue(new Callback<MoodStatsResponse>() {
            @Override
            public void onResponse(Call<MoodStatsResponse> call, Response<MoodStatsResponse> response) {
                pbChartLoading.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    renderStats(response.body().data);
                }
            }

            @Override
            public void onFailure(Call<MoodStatsResponse> call, Throwable t) {
                pbChartLoading.setVisibility(View.GONE);
            }
        });
    }

    private void renderChart(List<MoodChartResponse.ChartPoint> points) {
        chartDateLabels.clear();
        List<Entry> entries = new ArrayList<>();

        if (points == null || points.isEmpty()) {
            lineChartMood.clear();
            lineChartMood.setNoDataText("Grafik oluşturmak için yeterli veri bulunmamaktadır.");
            return;
        }

        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat formatter = new SimpleDateFormat("dd MMM", new Locale("tr"));

        for (int i = 0; i < points.size(); i++) {
            MoodChartResponse.ChartPoint pt = points.get(i);
            
            // Format date for label
            String label = pt.date;
            try {
                if (label.contains("T")) {
                    label = label.split("T")[0];
                }
                Date date = parser.parse(label);
                label = formatter.format(date);
            } catch (Exception e) {
                // fallback to original string
            }
            
            chartDateLabels.add(label);
            entries.add(new Entry(i, pt.mood));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Günlük Mod Skoru");
        dataSet.setColor(Color.parseColor("#008C8C")); // Primary brand color
        dataSet.setLineWidth(3f);
        dataSet.setCircleColor(Color.parseColor("#008C8C"));
        dataSet.setCircleRadius(5f);
        dataSet.setDrawCircleHole(true);
        dataSet.setCircleHoleColor(Color.WHITE);
        dataSet.setCircleHoleRadius(2.5f);
        dataSet.setDrawValues(true);
        dataSet.setValueTextSize(10f);
        dataSet.setValueTextColor(Color.parseColor("#0D2D2D"));
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#E0F4F4")); // Light primary bg
        dataSet.setFillAlpha(100);

        List<ILineDataSet> dataSets = new ArrayList<>();
        dataSets.add(dataSet);

        LineData lineData = new LineData(dataSets);
        lineChartMood.setData(lineData);
        lineChartMood.setVisibility(View.VISIBLE);
        lineChartMood.invalidate(); // refresh
    }

    private void renderStats(MoodStatsResponse.MoodStats stats) {
        if (stats == null || stats.totalEntries == 0) {
            tvMaxMood.setText("-");
            tvMinMood.setText("-");
            tvAvgSleep.setText("-");
            tvAvgSleepQuality.setText("-");
            tvTopEmotions.setText("Yeterli veri bulunmuyor.");
            tvTopActivities.setText("Yeterli veri bulunmuyor.");
            tvTopTriggers.setText("Yeterli veri bulunmuyor.");
            return;
        }

        // Ratings
        if (stats.averageSleep != null) {
            tvAvgSleep.setText(String.format(Locale.getDefault(), "%.1f Saat", stats.averageSleep));
        } else {
            tvAvgSleep.setText("-");
        }

        if (stats.averageEnergy != null) {
            // We can reuse averageEnergy or display it elsewhere
        }

        // In stats request we also retrieve min/max mood or compute it from chart.
        // Let's compute min/max mood from stats, or if missing set default fallback.
        // Wait, let's look at what details stats contains:
        // averageMood, totalEntries, topEmotions, topActivities, topTriggers
        // We can search the chart entries to find min and max mood, which is 100% accurate!
        int max = 0;
        int min = 11;
        if (lineChartMood.getData() != null && lineChartMood.getData().getDataSetCount() > 0) {
            LineDataSet ds = (LineDataSet) lineChartMood.getData().getDataSetByIndex(0);
            for (Entry entry : ds.getValues()) {
                int val = (int) entry.getY();
                if (val > max) max = val;
                if (val < min) min = val;
            }
        }

        tvMaxMood.setText(max > 0 ? String.valueOf(max) : "-");
        tvMinMood.setText(min < 11 ? String.valueOf(min) : "-");
        tvAvgSleepQuality.setText(stats.averageEnergy != null ? String.format(Locale.getDefault(), "%.1f / 5", stats.averageEnergy) : "-"); // using energy level as metric

        // Frequency lists
        tvTopEmotions.setText(formatFrequencyList(stats.topEmotions));
        tvTopActivities.setText(formatFrequencyList(stats.topActivities));
        tvTopTriggers.setText(formatFrequencyList(stats.topTriggers));
    }

    private String formatFrequencyList(List<MoodStatsResponse.TopItem> list) {
        if (list == null || list.isEmpty()) return "Veri bulunamadı.";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            MoodStatsResponse.TopItem item = list.get(i);
            sb.append(capitalize(item.name)).append(" (").append(item.count).append(")");
            if (i < list.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return "";
        return str.substring(0, 1).toUpperCase(new Locale("tr")) + str.substring(1);
    }
}
