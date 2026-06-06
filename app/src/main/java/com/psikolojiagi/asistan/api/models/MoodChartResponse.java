package com.psikolojiagi.asistan.api.models;

import java.util.List;

/**
 * Mood API — Grafik Verisi Yanıtı
 * GET /api/mood/chart
 */
public class MoodChartResponse {
    public int code;
    public List<ChartPoint> data;

    public static class ChartPoint {
        public String date;
        public int mood;
        public Integer energy;
        public Integer sleepQuality;
        public Double sleepHours;
    }
}
