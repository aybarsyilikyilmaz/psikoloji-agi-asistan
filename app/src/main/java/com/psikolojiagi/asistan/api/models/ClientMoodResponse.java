package com.psikolojiagi.asistan.api.models;

import java.util.List;

public class ClientMoodResponse {
    public int code;
    public ClientMoodData data;

    public static class ClientMoodData {
        public List<MoodEntryResponse.MoodEntryData> entries;
        public MoodSummary summary;
    }

    public static class MoodSummary {
        public int totalEntries;
        public Double averageMood;
        public String period;
    }
}
