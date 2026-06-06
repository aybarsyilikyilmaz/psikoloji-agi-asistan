package com.psikolojiagi.asistan.api.models;

public class AppointmentActionResponse {
    public int code;
    public ActionData data;

    public static class ActionData {
        public boolean success;
        public String message;
    }
}
