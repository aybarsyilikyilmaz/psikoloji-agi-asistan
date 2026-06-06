package com.psikolojiagi.asistan.api.models;

/**
 * Giriş İsteği Gövdesi
 */
public class UserLoginRequest {
    public String email;
    public String password;
    public String deviceId;

    public UserLoginRequest(String email, String password, String deviceId) {
        this.email = email;
        this.password = password;
        this.deviceId = deviceId;
    }
}
