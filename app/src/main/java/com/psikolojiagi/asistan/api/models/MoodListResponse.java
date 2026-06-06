package com.psikolojiagi.asistan.api.models;

import java.util.List;

/**
 * Mood API — Mod Listesi Yanıtı (Pagination ile)
 * GET /api/mood
 */
public class MoodListResponse {
    public int code;
    public MoodListData data;

    public static class MoodListData {
        public List<MoodEntryResponse.MoodEntryData> entries;
        public Pagination pagination;
    }

    public static class Pagination {
        public int page;
        public int limit;
        public int total;
        public int totalPages;
    }
}
