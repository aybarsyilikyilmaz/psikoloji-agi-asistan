package com.psikolojiagi.asistan.api.models;

import java.util.List;

/**
 * Mood API — Yeni Kayıt Oluşturma / Güncelleme Gövdesi
 * POST /api/mood, PUT /api/mood/:id
 */
public class MoodCreateRequest {
    public int mood;
    public List<String> emotions;
    public Integer energyLevel;
    public Integer sleepQuality;
    public Double sleepHours;
    public String note;
    public List<String> activities;
    public List<String> triggers;
    public Boolean isSharedWithTherapist;
}
