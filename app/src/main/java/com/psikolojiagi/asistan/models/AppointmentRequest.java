package com.psikolojiagi.asistan.models;

import java.util.List;

public class AppointmentRequest {
    private String patientName;
    private String patientPhone;
    private String patientEmail;
    private String psychologistSlug;
    private List<TimeSlot> selectedTimes;

    public AppointmentRequest(String patientName, String patientPhone, String patientEmail, String psychologistSlug, List<TimeSlot> selectedTimes) {
        this.patientName = patientName;
        this.patientPhone = patientPhone;
        this.patientEmail = patientEmail;
        this.psychologistSlug = psychologistSlug;
        this.selectedTimes = selectedTimes;
    }

    public static class TimeSlot {
        private String date;
        private String time;

        public TimeSlot(String date, String time) {
            this.date = date;
            this.time = time;
        }

        public String getDate() { return date; }
        public String getTime() { return time; }
    }

    public String getPatientName() { return patientName; }
    public String getPatientPhone() { return patientPhone; }
    public String getPatientEmail() { return patientEmail; }
    public String getPsychologistSlug() { return psychologistSlug; }
    public List<TimeSlot> getSelectedTimes() { return selectedTimes; }
}
