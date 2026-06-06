package com.psikolojiagi.asistan.api.models;

/**
 * OTP Doğrulama İsteği Gövdesi
 */
public class OtpVerifyRequest {
    public String email;
    public String otp;
    public String deviceId;

    public OtpVerifyRequest(String email, String otp, String deviceId) {
        this.email = email;
        this.otp = otp;
        this.deviceId = deviceId;
    }
}
