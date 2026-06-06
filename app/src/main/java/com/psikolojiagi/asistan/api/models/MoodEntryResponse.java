package com.psikolojiagi.asistan.api.models;

import java.util.List;

/**
 * Mood API — Tek Mod Kaydı Yanıtı
 * GET /api/mood/today, POST /api/mood, PUT /api/mood/:id
 */
public class MoodEntryResponse {
    public int code;
    public MoodEntryData data;

    public static class MoodEntryData {
        public String _id;
        public String userId;
        public String date;
        public int mood;
        public List<String> emotions;
        public Integer energyLevel;
        public Integer sleepQuality;
        public Double sleepHours;
        public String note;
        public List<String> activities;
        public List<String> triggers;
        public boolean isSharedWithTherapist;
        public String createdAt;
        public String updatedAt;
    }
}
