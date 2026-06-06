package com.psikolojiagi.asistan.api.models;

import com.google.gson.annotations.SerializedName;

/**
 * Eşleşen Psikolog Puanlama ve Detay Modeli
 */
public class MatchedPsychologist {

    @SerializedName("score")
    private double score;

    @SerializedName("psychologistId")
    private Psychologist psychologist; // populated psychologist details

    public MatchedPsychologist() {}

    public MatchedPsychologist(double score, Psychologist psychologist) {
        this.score = score;
        this.psychologist = psychologist;
    }

    public double getScore() {
        return score;
    }

    public Psychologist getPsychologist() {
        return psychologist;
    }
}
