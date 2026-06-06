package com.psikolojiagi.asistan.api.models;

import com.google.gson.annotations.SerializedName;

/**
 * Uzman Psikolog Bilgi Modeli
 */
public class Psychologist {

    @SerializedName("_id")
    private String id;

    @SerializedName("fname")
    private String firstName;

    @SerializedName("lname")
    private String lastName;

    @SerializedName("slug")
    private String slug;

    @SerializedName("image")
    private String image;

    @SerializedName("details")
    private PsychologistDetails details;

    @SerializedName("expertise")
    private java.util.List<String> expertiseList;

    public static class PsychologistDetails {
        @SerializedName("image")
        public String image;
        @SerializedName("profession")
        public String title;
        @SerializedName("aboutMe")
        public String aboutMe;
        @SerializedName("expertise")
        public java.util.List<String> expertiseList;
    }





    @SerializedName("profession")
    private String title;

    @SerializedName("location")
    private java.util.List<Location> locationList;

    @SerializedName("aboutMe")
    private String aboutMe;

    @SerializedName("education")
    private java.util.List<Education> educationList;

    @SerializedName("hourlyWage")
    private HourlyWage hourlyWage;

    public static class Location {
        @SerializedName("city")
        private String city;
        public String getCity() { return city; }
    }

    public static class Education {
        @SerializedName("degree")
        private String degree;
        @SerializedName("department")
        private String department;
        @SerializedName("university")
        private String university;

        public String getDegree() { return degree; }
        public String getDepartment() { return department; }
        public String getUniversity() { return university; }
    }

    public static class HourlyWage {
        @SerializedName("price")
        private String price;

        public String getPrice() { return price; }
    }

    public Psychologist() {}

    public Psychologist(String id, String firstName, String lastName, String slug, String image) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.slug = slug;
        this.image = image;
    }

    public String getId()        { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }

    public String getFullName() {
        String fn = firstName != null ? firstName : "";
        String ln = lastName  != null ? lastName  : "";
        return (fn + " " + ln).trim();
    }

    public String getSlug()      { return slug; }
    public String getImage() { 
        if (image != null) return image;
        if (details != null && details.image != null) return details.image;
        return null; 
    }
    
    public String getExpertise() { 
        java.util.List<String> list = expertiseList != null ? expertiseList : (details != null ? details.expertiseList : null);
        if (list == null || list.isEmpty()) return "";
        return android.text.TextUtils.join(", ", list);
    }
    
    public String getTitle() { 
        if (title != null) return title;
        if (details != null && details.title != null) return details.title;
        return null; 
    }
    
    public String getCity() { 
        java.util.List<Location> list = locationList;
        if (list == null || list.isEmpty()) return "";
        return list.get(0).getCity();
    }
    
    public String getAboutMe() { 
        if (aboutMe != null) return aboutMe;
        if (details != null && details.aboutMe != null) return details.aboutMe;
        return null; 
    }
    
    public String getEducation() { 
        java.util.List<Education> list = educationList;
        if (list == null || list.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Education edu : list) {
            String degree = edu.getDegree() != null ? edu.getDegree() : "";
            String dept = edu.getDepartment() != null ? edu.getDepartment() : "";
            String uni = edu.getUniversity() != null ? edu.getUniversity() : "";
            
            if (!degree.isEmpty() && degree.equals("Lise")) {
                sb.append(degree).append(" - ").append(uni).append("\n");
            } else {
                sb.append(degree).append(" - ").append(dept).append("\n").append(uni).append("\n");
            }
        }
        return sb.toString().trim();
    }
    
    public HourlyWage getHourlyWage() { 
        return hourlyWage;
    }
}
