package com.psikolojiagi.asistan.api.models;

import com.google.gson.annotations.SerializedName;

/**
 * Test Gönderim Yanıt Modeli (From POST /api/match/submit)
 * Sunucu formatı: { code: 200, data: { success: true, message: "...", recordId: "..." } }
 */
public class MatchResponse {

    // Sunucu Response.successResponse() { code, data } döndürür
    @SerializedName("code")
    private int code;

    @SerializedName("data")
    private SubmitData data;

    public boolean isSuccess() {
        return code == 200 && data != null;
    }

    public SubmitData getData() {
        return data;
    }

    public static class SubmitData {
        @SerializedName("success")
        private boolean success;

        @SerializedName("message")
        private String message;

        @SerializedName("recordId")
        private String recordId;

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getRecordId() {
            return recordId;
        }
    }
}
