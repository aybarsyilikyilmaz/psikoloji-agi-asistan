package com.psikolojiagi.asistan.api.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Eşleşme Sonuç Yanıt Modeli (From GET /api/match/result/:id)
 * Sunucu formatı: { code: 200, data: { record: { matchedPsychologists: [...] } } }
 */
public class MatchResultResponse {

    // Sunucu Response.successResponse() { code, data } döndürür
    @SerializedName("code")
    private int code;

    @SerializedName("data")
    private ResultData data;

    public boolean isSuccess() {
        return code == 200 && data != null;
    }

    public ResultData getData() {
        return data;
    }

    public static class ResultData {
        @SerializedName("record")
        private MatchRecord record;

        public MatchRecord getRecord() {
            return record;
        }
    }

    public static class MatchRecord {
        @SerializedName("_id")
        private String id;

        @SerializedName("fullName")
        private String fullName;

        @SerializedName("matchedPsychologists")
        private List<MatchedPsychologist> matchedPsychologists;

        public String getId() {
            return id;
        }

        public String getFullName() {
            return fullName;
        }

        public List<MatchedPsychologist> getMatchedPsychologists() {
            return matchedPsychologists;
        }
    }
}
