package com.psikolojiagi.asistan.api.models;

import java.util.List;

public class TranscriptResponse {
    public int code;
    public TranscriptData data;

    public static class TranscriptData {
        public TranscriptDetails transcript;
        public String status;
    }

    public static class TranscriptDetails {
        public String text;
        public String summary;
        public List<String> keyTopics;
        public String createdAt;
    }
}
