package com.psikolojiagi.asistan.api.models;

/**
 * Giriş, Kayıt ve OTP API Ortak Yanıt Sınıfı
 */
public class AuthResponse {
    public int code;
    public AuthData data;
    public ErrorDetail error;

    public static class AuthData {
        public boolean success;
        public boolean requireOtp;
        public String email;
        public String resendToken;
        public String token;
        public UserData user;
    }

    public static class UserData {
        public String id;
        public String fname;
        public String lname;
        public String email;
        public String role;
    }

    public static class ErrorDetail {
        public String message;
        public String description;
    }
}
