package com.psikolojiagi.asistan.api.models;

import java.util.List;

/**
 * Mood API — Enum Listesi Yanıtı
 * GET /api/mood/enums
 */
public class MoodEnumsResponse {
    public int code;
    public MoodEnums data;

    public static class MoodEnums {
        public List<String> emotions;
        public List<String> activities;
        public List<String> triggers;
    }
}
