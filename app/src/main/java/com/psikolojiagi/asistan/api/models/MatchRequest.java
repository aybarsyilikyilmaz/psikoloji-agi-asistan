package com.psikolojiagi.asistan.api.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Eşleştirme Testi Gönderim Gövdesi Modeli (Request Body for /api/match/submit)
 * Node.js backend'deki validation şemalarıyla birebir eşleşir.
 */
public class MatchRequest {

    @SerializedName("fullName")
    private String fullName;

    @SerializedName("phone")
    private String phone;

    @SerializedName("applicationFor")
    private String applicationFor; // "Kendim", "Çocuğum" vb.

    @SerializedName("clientAge")
    private int clientAge;

    @SerializedName("serviceType")
    private List<String> serviceType; // ["Bireysel Yetişkin", vb.]

    @SerializedName("supportTopics")
    private List<String> supportTopics; // Seçilen Konular/Uzmanlıklar

    @SerializedName("consultationType")
    private String consultationType; // "Yüz Yüze", "Online" veya "Hibrit"

    @SerializedName("city")
    private String city;

    @SerializedName("priceRange")
    private String priceRange;

    @SerializedName("expectations")
    private List<String> expectations; // Beklentiler

    @SerializedName("therapyMethodPreference")
    private List<String> therapyMethodPreference; // Terapi Yöntemleri

    @SerializedName("topicDetails")
    private String topicDetails; // Serbest metin açıklaması (AI Analizi için)

    public MatchRequest() {}

    public MatchRequest(String fullName, String phone, String applicationFor, int clientAge,
                        List<String> serviceType, List<String> supportTopics, String consultationType,
                        String city, String priceRange, List<String> expectations, List<String> therapyMethodPreference, String topicDetails) {
        this.fullName = fullName;
        this.phone = phone;
        this.applicationFor = applicationFor;
        this.clientAge = clientAge;
        this.serviceType = serviceType;
        this.supportTopics = supportTopics;
        this.consultationType = consultationType;
        this.city = city;
        this.priceRange = priceRange;
        this.expectations = expectations;
        this.therapyMethodPreference = therapyMethodPreference;
        this.topicDetails = topicDetails;
    }

    // Getters & Setters
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getApplicationFor() { return applicationFor; }
    public void setApplicationFor(String applicationFor) { this.applicationFor = applicationFor; }

    public int getClientAge() { return clientAge; }
    public void setClientAge(int clientAge) { this.clientAge = clientAge; }

    public List<String> getServiceType() { return serviceType; }
    public void setServiceType(List<String> serviceType) { this.serviceType = serviceType; }

    public List<String> getSupportTopics() { return supportTopics; }
    public void setSupportTopics(List<String> supportTopics) { this.supportTopics = supportTopics; }

    public String getConsultationType() { return consultationType; }
    public void setConsultationType(String consultationType) { this.consultationType = consultationType; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPriceRange() { return priceRange; }
    public void setPriceRange(String priceRange) { this.priceRange = priceRange; }

    public List<String> getExpectations() { return expectations; }
    public void setExpectations(List<String> expectations) { this.expectations = expectations; }

    public List<String> getTherapyMethodPreference() { return therapyMethodPreference; }
    public void setTherapyMethodPreference(List<String> therapyMethodPreference) { this.therapyMethodPreference = therapyMethodPreference; }

    public String getTopicDetails() { return topicDetails; }
    public void setTopicDetails(String topicDetails) { this.topicDetails = topicDetails; }
}
