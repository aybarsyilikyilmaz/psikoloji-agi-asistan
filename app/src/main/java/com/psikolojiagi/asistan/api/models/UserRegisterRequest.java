package com.psikolojiagi.asistan.api.models;

/**
 * Kayıt İsteği Gövdesi
 */
public class UserRegisterRequest {
    public String fname;
    public String lname;
    public String email;
    public String phone;
    public String password;
    public String role;

    public UserRegisterRequest(String fname, String lname, String email, String phone, String password, String role) {
        this.fname = fname;
        this.lname = lname;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = role;
    }
}

