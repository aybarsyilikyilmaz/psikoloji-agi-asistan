package com.psikolojiagi.asistan.api.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ProfileUpdateRequest {
    @SerializedName("profession")
    public String profession;

    @SerializedName("aboutMe")
    public String aboutMe;

    @SerializedName("expertise")
    public List<String> expertise;

    public ProfileUpdateRequest(String profession, String aboutMe, List<String> expertise) {
        this.profession = profession;
        this.aboutMe = aboutMe;
        this.expertise = expertise;
    }
}
