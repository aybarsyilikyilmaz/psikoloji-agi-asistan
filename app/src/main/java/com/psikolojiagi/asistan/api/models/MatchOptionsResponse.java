package com.psikolojiagi.asistan.api.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Eşleştirme Testi Dinamik Seçenekler Yanıt Modeli (From /api/match/options)
 * Sunucu formatı: { code: 200, data: { expertises, cities, priceRanges, ... } }
 */
public class MatchOptionsResponse {

    // Sunucu Response.successResponse() { code, data } döndürür
    @SerializedName("code")
    private int code;

    @SerializedName("data")
    private OptionsData data;

    public boolean isSuccess() {
        return code == 200 && data != null;
    }

    // Hata mesajı için yardımcı
    public String getMessage() {
        return "HTTP " + code;
    }

    public OptionsData getData() {
        return data;
    }

    public static class OptionsData {
        @SerializedName("groupedExpertises")
        private List<GroupedExpertise> groupedExpertises;

        @SerializedName("therapyMethods")
        private List<String> therapyMethods;

        @SerializedName("cities")
        private List<String> cities;

        @SerializedName("priceRanges")
        private List<String> priceRanges;

        public OptionsData() {}

        public OptionsData(List<GroupedExpertise> groupedExpertises, List<String> therapyMethods, List<String> cities, List<String> priceRanges) {
            this.groupedExpertises = groupedExpertises;
            this.therapyMethods = therapyMethods;
            this.cities = cities;
            this.priceRanges = priceRanges;
        }

        public List<GroupedExpertise> getGroupedExpertises() {
            return groupedExpertises;
        }

        public List<String> getTherapyMethods() {
            return therapyMethods;
        }

        public List<String> getCities() {
            return cities;
        }

        public List<String> getPriceRanges() {
            return priceRanges;
        }
    }

    public static class GroupedExpertise {
        @SerializedName("sessionType")
        private String sessionType;

        @SerializedName("expertises")
        private List<ExpertiseItem> expertises;

        public GroupedExpertise() {}

        public GroupedExpertise(String sessionType, List<ExpertiseItem> expertises) {
            this.sessionType = sessionType;
            this.expertises = expertises;
        }

        public String getSessionType() {
            return sessionType;
        }

        public List<ExpertiseItem> getExpertises() {
            return expertises;
        }
    }

    public static class ExpertiseItem {
        @SerializedName("name")
        private String name;

        @SerializedName("description")
        private String description;

        public ExpertiseItem() {}

        public ExpertiseItem(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }
    }
}
