package com.psikolojiagi.asistan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.ApiInterface;
import com.psikolojiagi.asistan.api.models.AuthResponse;
import com.psikolojiagi.asistan.api.models.OtpVerifyRequest;
import com.psikolojiagi.asistan.api.models.UserLoginRequest;
import com.psikolojiagi.asistan.api.models.UserRegisterRequest;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Yemeksepeti Tarzında Giriş & Kayıt Ekranı
 * Segmented butonlar ile formları değiştirir, OTP doğrulama diyaloğu açar.
 */
public class AuthActivity extends AppCompatActivity {

    private Button btnTabLogin, btnTabRegister;
    private LinearLayout llLoginContainer, llRegisterContainer;
    
    // Login Views
    private EditText etLoginEmail, etLoginPassword;
    private Button btnLoginSubmit;
    
    // Register Views
    private EditText etRegisterFname, etRegisterLname, etRegisterEmail, etRegisterPhone, etRegisterPassword;
    private android.widget.CheckBox cbIsPsychologist;
    private Button btnRegisterSubmit;
    
    private ProgressBar pbAuthLoading;

    private ApiInterface apiService;
    private String deviceId;

    private static final String PREFS_NAME = "PsikolojiAgiPrefs";
    private static final String KEY_JWT_TOKEN = "jwtToken";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_PHONE = "userPhone";
    private static final String KEY_USER_ROLE = "userRole";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        apiService = ApiClient.getApiInterface();
        
        // Cihaz kimliği (deviceId) alma
        deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        if (deviceId == null) {
            deviceId = "android-emulator-dev";
        }

        // Bind Switcher Tabs
        btnTabLogin = findViewById(R.id.btnTabLogin);
        btnTabRegister = findViewById(R.id.btnTabRegister);
        llLoginContainer = findViewById(R.id.llLoginContainer);
        llRegisterContainer = findViewById(R.id.llRegisterContainer);
        
        // Bind Login fields
        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLoginSubmit = findViewById(R.id.btnLoginSubmit);
        
        // Bind Register fields
        etRegisterFname = findViewById(R.id.etRegisterFname);
        etRegisterLname = findViewById(R.id.etRegisterLname);
        etRegisterEmail = findViewById(R.id.etRegisterEmail);
        etRegisterPhone = findViewById(R.id.etRegisterPhone);
        etRegisterPassword = findViewById(R.id.etRegisterPassword);
        cbIsPsychologist = findViewById(R.id.cbIsPsychologist);
        btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);
        
        pbAuthLoading = findViewById(R.id.pbAuthLoading);

        // Tab Switchers Listeners
        btnTabLogin.setOnClickListener(v -> switchTab(true));
        btnTabRegister.setOnClickListener(v -> switchTab(false));

        // Submit Listeners
        btnLoginSubmit.setOnClickListener(v -> performLogin());
        btnRegisterSubmit.setOnClickListener(v -> performRegister());
        
        // Initial state
        switchTab(true);
    }

    private void switchTab(boolean showLogin) {
        if (showLogin) {
            // Login Active
            btnTabLogin.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
            btnTabLogin.setTextColor(Color.parseColor("#008C8C"));
            btnTabRegister.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F1F5F9")));
            btnTabRegister.setTextColor(Color.parseColor("#64748B"));
            
            // Containers Visibility
            llLoginContainer.setVisibility(View.VISIBLE);
            llRegisterContainer.setVisibility(View.GONE);
        } else {
            // Register Active
            btnTabRegister.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
            btnTabRegister.setTextColor(Color.parseColor("#008C8C"));
            btnTabLogin.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F1F5F9")));
            btnTabLogin.setTextColor(Color.parseColor("#64748B"));
            
            // Containers Visibility
            llRegisterContainer.setVisibility(View.VISIBLE);
            llLoginContainer.setVisibility(View.GONE);
        }
    }

    private void performLogin() {
        String email = etLoginEmail.getText().toString().trim();
        String password = etLoginPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Lütfen tüm alanları doldurun.", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        UserLoginRequest request = new UserLoginRequest(email, password, deviceId);
        apiService.login(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authRes = response.body();
                    if (authRes.data != null && authRes.data.requireOtp) {
                        // OTP doğrulama diyaloğunu göster
                        showOtpDialog(email);
                    } else {
                        Toast.makeText(AuthActivity.this, "Giriş başarısız.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    showError(response);
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                setLoading(false);
                Toast.makeText(AuthActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performRegister() {
        String fname = etRegisterFname.getText().toString().trim();
        String lname = etRegisterLname.getText().toString().trim();
        String email = etRegisterEmail.getText().toString().trim();
        String phone = etRegisterPhone.getText().toString().trim();
        String password = etRegisterPassword.getText().toString().trim();

        if (fname.isEmpty() || lname.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Lütfen tüm alanları doldurun.", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        String role = cbIsPsychologist.isChecked() ? "psychologist" : "user";
        UserRegisterRequest request = new UserRegisterRequest(fname, lname, email, phone, password, role);
        apiService.register(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authRes = response.body();
                    if (authRes.data != null && authRes.data.requireOtp) {
                        // OTP diyaloğunu göster
                        showOtpDialog(email);
                    } else {
                        Toast.makeText(AuthActivity.this, "Kayıt oluşturulamadı.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    showError(response);
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                setLoading(false);
                Toast.makeText(AuthActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showOtpDialog(final String email) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_otp_verification, null);
        builder.setView(dialogView);
        builder.setCancelable(false);

        final AlertDialog dialog = builder.create();
        dialog.show();

        final EditText etOtpCode = dialogView.findViewById(R.id.etOtpCode);
        Button btnOtpCancel = dialogView.findViewById(R.id.btnOtpCancel);
        Button btnOtpVerify = dialogView.findViewById(R.id.btnOtpVerify);

        btnOtpCancel.setOnClickListener(v -> dialog.dismiss());

        btnOtpVerify.setOnClickListener(v -> {
            String otp = etOtpCode.getText().toString().trim();
            if (otp.length() < 6) {
                Toast.makeText(AuthActivity.this, "Lütfen 6 haneli kodu giriniz.", Toast.LENGTH_SHORT).show();
                return;
            }

            etOtpCode.setEnabled(false);
            btnOtpVerify.setEnabled(false);

            OtpVerifyRequest verifyReq = new OtpVerifyRequest(email, otp, deviceId);
            apiService.verifyOtp(verifyReq).enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                        AuthResponse.AuthData data = response.body().data;
                        
                        // Token'ı kaydet ve setle
                        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putString(KEY_JWT_TOKEN, data.token);
                        
                        if (data.user != null) {
                            editor.putString(KEY_USER_NAME, data.user.fname + " " + data.user.lname);
                            editor.putString(KEY_USER_PHONE, phoneFormatPlaceholder()); // standard fallback
                            editor.putString(KEY_USER_ROLE, data.user.role);
                        }
                        editor.apply();

                        ApiClient.setToken(data.token);
                        dialog.dismiss();
                        
                        Toast.makeText(AuthActivity.this, "Giriş başarılı!", Toast.LENGTH_SHORT).show();
                        
                        // Dashboard'a yönlendir
                        Intent intent;
                        if (data.user != null && "psychologist".equals(data.user.role)) {
                            intent = new Intent(AuthActivity.this, PsychologistDashboardActivity.class);
                        } else {
                            intent = new Intent(AuthActivity.this, MoodDashboardActivity.class);
                        }
                        startActivity(intent);
                        finish();
                    } else {
                        etOtpCode.setEnabled(true);
                        btnOtpVerify.setEnabled(true);
                        try {
                            JSONObject errorObj = new JSONObject(response.errorBody().string());
                            String msg = errorObj.getJSONObject("error").getString("message");
                            Toast.makeText(AuthActivity.this, "Onay Hatası: " + msg, Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            Toast.makeText(AuthActivity.this, "Doğrulama kodu hatalı veya süresi dolmuş.", Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    etOtpCode.setEnabled(true);
                    btnOtpVerify.setEnabled(true);
                    Toast.makeText(AuthActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            pbAuthLoading.setVisibility(View.VISIBLE);
            btnLoginSubmit.setEnabled(false);
            btnRegisterSubmit.setEnabled(false);
        } else {
            pbAuthLoading.setVisibility(View.GONE);
            btnLoginSubmit.setEnabled(true);
            btnRegisterSubmit.setEnabled(true);
        }
    }

    private void showError(Response<com.psikolojiagi.asistan.api.models.AuthResponse> response) {
        try {
            JSONObject errorObj = new JSONObject(response.errorBody().string());
            JSONObject errorDetails = errorObj.getJSONObject("error");
            String title = errorDetails.has("message") ? errorDetails.getString("message") : "Hata";
            String description = errorDetails.has("description") ? errorDetails.getString("description") : "Bir hata oluştu.";
            
            // Eğer başlık ve detay varsa ikisini de gösterelim
            String fullMessage = title + ": " + description;
            if (title.equals(description)) {
                fullMessage = title;
            }
            
            Toast.makeText(this, fullMessage, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Hata oluştu. Lütfen bilgilerinizi kontrol edin.", Toast.LENGTH_SHORT).show();
        }
    }

    private String phoneFormatPlaceholder() {
        return "+905555555555";
    }
}
