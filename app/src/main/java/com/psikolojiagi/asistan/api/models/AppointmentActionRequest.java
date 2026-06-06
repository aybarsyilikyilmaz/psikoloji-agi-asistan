package com.psikolojiagi.asistan.api.models;

import java.util.List;

public class AppointmentActionRequest {
    public String action;
    public String selectedDate;
    public List<String> proposedDates;
    public String reason;
}
