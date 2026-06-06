package com.psikolojiagi.asistan;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.models.ClientMoodResponse;
import com.psikolojiagi.asistan.api.models.MoodEntryResponse.MoodEntryData;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClientDetailActivity extends AppCompatActivity {

    private String clientId;
    private String clientName;

    private ImageButton btnBack;
    private TextView tvTitle, tvAvgMood, tvTotalEntries, tvNoLogs;
    private ProgressBar pbChartLoading;
    private LineChart lineChart;
    private RecyclerView rvMoodLogs;
    private ClientMoodAdapter adapter;

    private final List<String> chartLabels = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_detail);

        clientId = getIntent().getStringExtra("clientId");
        clientName = getIntent().getStringExtra("clientName");

        if (clientId == null) {
            Toast.makeText(this, "Hata: Geçersiz danışan.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnBack = findViewById(R.id.btnClientBack);
        tvTitle = findViewById(R.id.tvClientDetailTitle);
        tvAvgMood = findViewById(R.id.tvClientAvgMood);
        tvTotalEntries = findViewById(R.id.tvClientTotalEntries);
        tvNoLogs = findViewById(R.id.tvClientNoLogs);
        pbChartLoading = findViewById(R.id.pbClientChartLoading);
        lineChart = findViewById(R.id.clientLineChart);
        rvMoodLogs = findViewById(R.id.rvClientMoodLogs);

        if (clientName != null) {
            tvTitle.setText(clientName);
        }

        btnBack.setOnClickListener(v -> finish());

        rvMoodLogs.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ClientMoodAdapter(this);
        rvMoodLogs.setAdapter(adapter);

        setupChart();
        loadMoodHistory();
    }

    private void setupChart() {
        lineChart.getDescription().setEnabled(false);
        lineChart.setTouchEnabled(true);
        lineChart.setDragEnabled(true);
        lineChart.setScaleEnabled(true);
        lineChart.setPinchZoom(true);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.parseColor("#64748B"));
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int idx = (int) value;
                if (idx >= 0 && idx < chartLabels.size()) {
                    return chartLabels.get(idx);
                }
                return "";
            }
        });

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setAxisMaximum(10f);
        leftAxis.setAxisMinimum(1f);
        leftAxis.setLabelCount(5, true);
        leftAxis.setGridColor(Color.parseColor("#E0F4F4"));
        leftAxis.setTextColor(Color.parseColor("#64748B"));

        lineChart.getAxisRight().setEnabled(false);
    }

    private void loadMoodHistory() {
        pbChartLoading.setVisibility(View.VISIBLE);
        lineChart.setVisibility(View.GONE);

        ApiClient.getApiInterface().getClientMoodHistory(clientId, 30).enqueue(new Callback<ClientMoodResponse>() {
            @Override
            public void onResponse(Call<ClientMoodResponse> call, Response<ClientMoodResponse> response) {
                pbChartLoading.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    ClientMoodResponse.ClientMoodData data = response.body().data;
                    displayMoodData(data);
                } else {
                    Toast.makeText(ClientDetailActivity.this, "Veriler çekilemedi.", Toast.LENGTH_SHORT).show();
                    tvNoLogs.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<ClientMoodResponse> call, Throwable t) {
                pbChartLoading.setVisibility(View.GONE);
                tvNoLogs.setVisibility(View.VISIBLE);
                Toast.makeText(ClientDetailActivity.this, "Bağlantı Hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayMoodData(ClientMoodResponse.ClientMoodData data) {
        List<MoodEntryData> entries = data.entries;

        // Stats summary
        if (data.summary != null) {
            tvTotalEntries.setText(String.valueOf(data.summary.totalEntries));
            if (data.summary.averageMood != null) {
                tvAvgMood.setText(String.format(Locale.getDefault(), "%.1f / 10", data.summary.averageMood));
            } else {
                tvAvgMood.setText("-");
            }
        } else {
            tvTotalEntries.setText("0");
            tvAvgMood.setText("-");
        }

        if (entries == null || entries.isEmpty()) {
            tvNoLogs.setVisibility(View.VISIBLE);
            rvMoodLogs.setVisibility(View.GONE);
            lineChart.setVisibility(View.GONE);
            return;
        }

        tvNoLogs.setVisibility(View.GONE);
        rvMoodLogs.setVisibility(View.VISIBLE);

        // Populate logs adapter
        adapter.setItems(entries);

        // Render line chart (requires sorted chronologically - database query returns sort -1, so let's reverse it for chart)
        List<MoodEntryData> chartEntries = new ArrayList<>(entries);
        Collections.reverse(chartEntries);

        chartLabels.clear();
        List<Entry> points = new ArrayList<>();
        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat formatter = new SimpleDateFormat("dd MMM", new Locale("tr"));

        for (int i = 0; i < chartEntries.size(); i++) {
            MoodEntryData entry = chartEntries.get(i);
            String label = entry.date;
            try {
                if (label.contains("T")) {
                    label = label.split("T")[0];
                }
                Date date = parser.parse(label);
                label = formatter.format(date);
            } catch (Exception e) {
                // Ignore fallback
            }
            chartLabels.add(label);
            points.add(new Entry(i, entry.mood));
        }

        LineDataSet dataSet = new LineDataSet(points, "Mod Skoru");
        dataSet.setColor(Color.parseColor("#008C8C"));
        dataSet.setLineWidth(3f);
        dataSet.setCircleColor(Color.parseColor("#008C8C"));
        dataSet.setCircleRadius(4f);
        dataSet.setDrawValues(false);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#E0F4F4"));
        dataSet.setFillAlpha(100);

        List<ILineDataSet> dataSets = new ArrayList<>();
        dataSets.add(dataSet);

        LineData lineData = new LineData(dataSets);
        lineChart.setData(lineData);
        lineChart.setVisibility(View.VISIBLE);
        lineChart.invalidate();
    }
}
