package com.psikolojiagi.asistan;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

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
 * Gelişimim (Insights) Fragment'ı
 * Haftalık grafik, istatistik özeti ve navigasyon butonları içerir.
 */
public class InsightsFragment extends Fragment {

    private LineChart weeklyChart;
    private CardView chartCard, insightCard, btnDetailedCharts, btnAllHistory;
    private TextView tvInsightText;
    private LinearLayout layoutNoInsight;
    private TextView tvNoDataMsg;
    private Button btnShareReport;

    private ApiInterface apiService;

    public InsightsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_insights, container, false);

        // Bind Views
        weeklyChart = view.findViewById(R.id.weeklyChart);
        chartCard = view.findViewById(R.id.chartCard);
        insightCard = view.findViewById(R.id.insightCard);
        tvInsightText = view.findViewById(R.id.tvInsightText);
        layoutNoInsight = view.findViewById(R.id.layoutNoInsight);
        tvNoDataMsg = view.findViewById(R.id.tvNoDataMsg);
        btnDetailedCharts = view.findViewById(R.id.btnDetailedCharts);
        btnAllHistory = view.findViewById(R.id.btnAllHistory);
        btnShareReport = view.findViewById(R.id.btnShareReport);

        apiService = ApiClient.getApiInterface();

        // Setup chart defaults
        setupChart();

        // Listeners
        btnDetailedCharts.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), MoodChartActivity.class);
            startActivity(intent);
        });

        btnAllHistory.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), MoodHistoryActivity.class);
            startActivity(intent);
        });

        btnShareReport.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Bu özellik yakında aktif olacak", Toast.LENGTH_SHORT).show()
        );

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isHidden()) {
            loadInsightsData();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && isAdded()) {
            loadInsightsData();
        }
    }


    // ═══════════════════════════════════════════════
    // ███  CHART SETUP  ███
    // ═══════════════════════════════════════════════

    private void setupChart() {
        weeklyChart.setTouchEnabled(true);
        weeklyChart.setDragEnabled(false);
        weeklyChart.setScaleEnabled(false);
        weeklyChart.setPinchZoom(false);
        weeklyChart.setDrawGridBackground(false);
        weeklyChart.getDescription().setEnabled(false);
        weeklyChart.getLegend().setEnabled(false);
        weeklyChart.setExtraBottomOffset(8f);

        // X Axis
        XAxis xAxis = weeklyChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setTextColor(Color.parseColor("#64748B"));
        xAxis.setTextSize(11f);
        xAxis.setGranularity(1f);

        // Y Axis (Left)
        YAxis leftAxis = weeklyChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(10f);
        leftAxis.setDrawGridLines(false);
        leftAxis.setDrawAxisLine(false);
        leftAxis.setTextColor(Color.parseColor("#64748B"));
        leftAxis.setTextSize(10f);
        leftAxis.setGranularity(2f);

        // Y Axis (Right) — disabled
        weeklyChart.getAxisRight().setEnabled(false);
    }

    // ═══════════════════════════════════════════════
    // ███  DATA LOADING  ███
    // ═══════════════════════════════════════════════

    private void loadInsightsData() {
        if (getContext() == null) return;

        // a) Weekly chart data
        apiService.getMoodChart(7).enqueue(new Callback<MoodChartResponse>() {
            @Override
            public void onResponse(Call<MoodChartResponse> call, Response<MoodChartResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && response.body().data != null
                        && !response.body().data.isEmpty()) {
                    populateChart(response.body().data);
                } else {
                    showEmptyChart();
                }
            }

            @Override
            public void onFailure(Call<MoodChartResponse> call, Throwable t) {
                if (!isAdded()) return;
                showEmptyChart();
            }
        });

        // b) Weekly stats for insight text
        apiService.getMoodStats(7).enqueue(new Callback<MoodStatsResponse>() {
            @Override
            public void onResponse(Call<MoodStatsResponse> call, Response<MoodStatsResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    MoodStatsResponse.MoodStats stats = response.body().data;

                    if (stats.totalEntries > 0 && stats.averageMood != null) {
                        tvInsightText.setVisibility(View.VISIBLE);
                        layoutNoInsight.setVisibility(View.GONE);

                        String avgText = String.format(Locale.getDefault(), "%.1f", stats.averageMood);
                        String moodLabel = getMoodText((int) Math.round(stats.averageMood));

                        StringBuilder insight = new StringBuilder();
                        insight.append("Bu hafta ortalama modun ").append(avgText)
                                .append(" (").append(moodLabel).append(").");

                        if (stats.moodTrend != null) {
                            switch (stats.moodTrend) {
                                case "improving":
                                    insight.append("\n📈 Modun yükselişte, harika gidiyorsun!");
                                    break;
                                case "declining":
                                    insight.append("\n📉 Bu hafta biraz düşüş var, kendine nazik ol.");
                                    break;
                                case "stable":
                                    insight.append("\n📊 Modun stabil seyrediyor.");
                                    break;
                            }
                        }

                        if (stats.topEmotions != null && !stats.topEmotions.isEmpty()) {
                            insight.append("\nEn çok hissettiğin duygu: ")
                                    .append(capitalize(stats.topEmotions.get(0).name));
                        }

                        tvInsightText.setText(insight.toString());
                    } else {
                        showNoInsightData();
                    }
                } else {
                    showNoInsightData();
                }
            }

            @Override
            public void onFailure(Call<MoodStatsResponse> call, Throwable t) {
                if (!isAdded()) return;
                showNoInsightData();
            }
        });
    }

    // ═══════════════════════════════════════════════
    // ███  CHART POPULATION  ███
    // ═══════════════════════════════════════════════

    private void populateChart(List<MoodChartResponse.ChartPoint> data) {
        List<Entry> entries = new ArrayList<>();
        final List<String> dayLabels = new ArrayList<>();

        Locale turkishLocale = new Locale("tr", "TR");
        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat dayFormatter = new SimpleDateFormat("EEE", turkishLocale);

        for (int i = 0; i < data.size(); i++) {
            MoodChartResponse.ChartPoint point = data.get(i);
            entries.add(new Entry(i, point.mood));

            // Parse date for day label
            try {
                Date date = parser.parse(point.date);
                String dayName = dayFormatter.format(date);
                dayLabels.add(capitalize(dayName));
            } catch (Exception e) {
                dayLabels.add(String.valueOf(i + 1));
            }
        }

        // Create dataset
        LineDataSet dataSet = new LineDataSet(entries, "Mod");
        dataSet.setColor(Color.parseColor("#008C8C"));
        dataSet.setLineWidth(3f);
        dataSet.setCircleColor(Color.parseColor("#008C8C"));
        dataSet.setCircleRadius(4f);
        dataSet.setDrawCircleHole(true);
        dataSet.setCircleHoleRadius(2f);
        dataSet.setCircleHoleColor(Color.WHITE);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setCubicIntensity(0.2f);

        // Filled area with 20% alpha
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#008C8C"));
        dataSet.setFillAlpha(51); // ~20% of 255

        dataSet.setHighLightColor(Color.parseColor("#00B8B8"));
        dataSet.setHighlightLineWidth(1f);

        // X-Axis labels
        XAxis xAxis = weeklyChart.getXAxis();
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < dayLabels.size()) {
                    return dayLabels.get(index);
                }
                return "";
            }
        });
        xAxis.setLabelCount(dayLabels.size(), false);

        // Set data and animate
        LineData lineData = new LineData(dataSet);
        weeklyChart.setData(lineData);
        weeklyChart.animateX(800);
        weeklyChart.invalidate();
    }

    private void showEmptyChart() {
        weeklyChart.clear();
        weeklyChart.setNoDataText("Henüz grafik verisi yok");
        weeklyChart.setNoDataTextColor(Color.parseColor("#8AABAB"));
        weeklyChart.invalidate();
    }

    private void showNoInsightData() {
        tvInsightText.setVisibility(View.GONE);
        layoutNoInsight.setVisibility(View.VISIBLE);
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

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return "";
        return str.substring(0, 1).toUpperCase(new Locale("tr")) + str.substring(1);
    }
}
