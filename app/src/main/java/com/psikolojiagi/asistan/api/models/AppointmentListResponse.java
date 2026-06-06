package com.psikolojiagi.asistan.api.models;

import java.util.List;

public class AppointmentListResponse {
    public int code;
    public List<AppointmentItem> data;

    public static class AppointmentItem {
        public String _id;
        public PatientInfo patientInfo;
        public SessionPreferences sessionPreferences;
        public TimeManagement timeManagement;
        public String status;
        public String assignedExpertId;
        public String createdAt;
        public Transcript transcript;
    }

    public static class PatientInfo {
        public String firstName;
        public String lastName;
        public String phone;
        public String email;
        public int age;
    }

    public static class SessionPreferences {
        public String sessionType;
        public String consultationType;
        public String city;
        public List<String> expertises;
    }

    public static class TimeManagement {
        public List<String> requestedDates;
        public List<String> proposedAlternativeDates;
        public String scheduledDate;
    }

    public static class Transcript {
        public String text;
        public String summary;
        public List<String> keyTopics;
        public String createdAt;
    }
}
