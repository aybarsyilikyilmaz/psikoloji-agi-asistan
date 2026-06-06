package com.psikolojiagi.asistan.api.models;

import java.util.List;

/**
 * Mood API — İstatistik Yanıtı
 * GET /api/mood/stats
 */
public class MoodStatsResponse {
    public int code;
    public MoodStats data;

    public static class MoodStats {
        public int totalEntries;
        public Double averageMood;
        public Double averageEnergy;
        public Double averageSleep;
        public String moodTrend; // "improving", "stable", "declining"
        public List<TopItem> topEmotions;
        public List<TopItem> topTriggers;
        public List<TopItem> topActivities;
        public int streak;
    }

    public static class TopItem {
        public String name;
        public int count;
    }
}
