package com.psikolojiagi.asistan.api.models;

import com.google.gson.annotations.SerializedName;

public class PsychologistDetailResponse {
    @SerializedName("code")
    private int code;

    @SerializedName("data")
    private Psychologist data;

    public int getCode() {
        return code;
    }

    public Psychologist getData() {
        return data;
    }
}
