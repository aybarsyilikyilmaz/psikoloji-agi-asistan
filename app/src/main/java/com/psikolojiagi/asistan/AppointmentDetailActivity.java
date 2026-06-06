package com.psikolojiagi.asistan;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.models.AppointmentActionRequest;
import com.psikolojiagi.asistan.api.models.AppointmentActionResponse;
import com.psikolojiagi.asistan.api.models.AppointmentDetailResponse;
import com.psikolojiagi.asistan.api.models.AppointmentListResponse.AppointmentItem;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AppointmentDetailActivity extends AppCompatActivity {

    private String appointmentId;
    private AppointmentItem appointment;

    private ImageButton btnBack;
    private TextView tvDetailName, tvDetailAge, tvDetailEmail, tvDetailPhone;
    private TextView tvDetailType, tvDetailCategory, tvDetailStatus, tvFinalDate;
    private CardView cvDateSelection, cvFinalizedDate;
    private RadioGroup rgDates;
    private LinearLayout llActionPanel, llSessionPanel;
    private MaterialButton btnReject, btnApprove, btnTranscript;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_detail);

        appointmentId = getIntent().getStringExtra("appointmentId");
        if (appointmentId == null) {
            Toast.makeText(this, "Hata: Geçersiz randevu.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Bind views
        btnBack = findViewById(R.id.btnBack);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailAge = findViewById(R.id.tvDetailAge);
        tvDetailEmail = findViewById(R.id.tvDetailEmail);
        tvDetailPhone = findViewById(R.id.tvDetailPhone);
        tvDetailType = findViewById(R.id.tvDetailType);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailStatus = findViewById(R.id.tvDetailStatus);
        tvFinalDate = findViewById(R.id.tvFinalDate);
        cvDateSelection = findViewById(R.id.cvDateSelection);
        cvFinalizedDate = findViewById(R.id.cvFinalizedDate);
        rgDates = findViewById(R.id.rgDates);
        llActionPanel = findViewById(R.id.llActionPanel);
        llSessionPanel = findViewById(R.id.llSessionPanel);
        btnReject = findViewById(R.id.btnReject);
        btnApprove = findViewById(R.id.btnApprove);
        btnTranscript = findViewById(R.id.btnTranscript);

        btnBack.setOnClickListener(v -> finish());
        btnApprove.setOnClickListener(v -> approveAppointment());
        btnReject.setOnClickListener(v -> showRejectDialog());
        btnTranscript.setOnClickListener(v -> startTranscriptScreen());

        loadDetails();
    }

    private void loadDetails() {
        ApiClient.getApiInterface().getAppointmentDetail(appointmentId).enqueue(new Callback<AppointmentDetailResponse>() {
            @Override
            public void onResponse(Call<AppointmentDetailResponse> call, Response<AppointmentDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    appointment = response.body().data;
                    displayDetails();
                } else {
                    Toast.makeText(AppointmentDetailActivity.this, "Randevu detayları yüklenemedi.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AppointmentDetailResponse> call, Throwable t) {
                Toast.makeText(AppointmentDetailActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayDetails() {
        // Patient Info
        if (appointment.patientInfo != null) {
            tvDetailName.setText("Ad Soyad: " + appointment.patientInfo.firstName + " " + appointment.patientInfo.lastName);
            tvDetailAge.setText("Yaş: " + (appointment.patientInfo.age > 0 ? appointment.patientInfo.age : "-"));
            tvDetailEmail.setText("E-posta: " + appointment.patientInfo.email);
            tvDetailPhone.setText("Telefon: " + appointment.patientInfo.phone);
        }

        // Session Preferences
        if (appointment.sessionPreferences != null) {
            tvDetailType.setText("Tür: " + appointment.sessionPreferences.sessionType);
            tvDetailCategory.setText("Kategori: " + appointment.sessionPreferences.consultationType);
        }

        // Status badge
        String status = appointment.status;
        tvDetailStatus.setText(getStatusText(status));
        tvDetailStatus.setBackgroundResource(getStatusBg(status));
        tvDetailStatus.setTextColor(getStatusColor(status));

        // State machine UI display
        if ("pending".equals(status) || "pending_expert_approval".equals(status)) {
            cvDateSelection.setVisibility(View.VISIBLE);
            llActionPanel.setVisibility(View.VISIBLE);
            cvFinalizedDate.setVisibility(View.GONE);
            llSessionPanel.setVisibility(View.GONE);

            // Populate Radio Buttons
            rgDates.removeAllViews();
            if (appointment.timeManagement != null && appointment.timeManagement.requestedDates != null) {
                for (String isoDate : appointment.timeManagement.requestedDates) {
                    RadioButton rb = new RadioButton(this);
                    rb.setText(formatIsoDate(isoDate));
                    rb.setTag(isoDate); // Store original ISO string
                    rb.setPadding(12, 12, 12, 12);
                    rgDates.addView(rb);
                }
                // Check first one by default if items exist
                if (rgDates.getChildCount() > 0) {
                    ((RadioButton) rgDates.getChildAt(0)).setChecked(true);
                }
            }
        } else if ("confirmed".equals(status)) {
            cvDateSelection.setVisibility(View.GONE);
            llActionPanel.setVisibility(View.GONE);
            cvFinalizedDate.setVisibility(View.VISIBLE);
            llSessionPanel.setVisibility(View.VISIBLE);
            btnTranscript.setText("Seans Notu Ekle & Transkribe Et");

            if (appointment.timeManagement != null && appointment.timeManagement.scheduledDate != null) {
                tvFinalDate.setText(formatIsoDate(appointment.timeManagement.scheduledDate));
            }
        } else if ("completed".equals(status)) {
            cvDateSelection.setVisibility(View.GONE);
            llActionPanel.setVisibility(View.GONE);
            cvFinalizedDate.setVisibility(View.VISIBLE);
            llSessionPanel.setVisibility(View.VISIBLE);
            btnTranscript.setText("Seans Notunu & AI Analizini Gör");

            if (appointment.timeManagement != null && appointment.timeManagement.scheduledDate != null) {
                tvFinalDate.setText(formatIsoDate(appointment.timeManagement.scheduledDate));
            }
        } else { // Rejected or other
            cvDateSelection.setVisibility(View.GONE);
            llActionPanel.setVisibility(View.GONE);
            cvFinalizedDate.setVisibility(View.GONE);
            llSessionPanel.setVisibility(View.GONE);
        }
    }

    private void approveAppointment() {
        int checkedId = rgDates.getCheckedRadioButtonId();
        if (checkedId == -1) {
            Toast.makeText(this, "Lütfen onaylamak için bir tarih seçin.", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton rb = findViewById(checkedId);
        String selectedDate = (String) rb.getTag();

        AppointmentActionRequest request = new AppointmentActionRequest();
        request.action = "approve";
        request.selectedDate = selectedDate;

        btnApprove.setEnabled(false);
        ApiClient.getApiInterface().respondToAppointment(appointmentId, request).enqueue(new Callback<AppointmentActionResponse>() {
            @Override
            public void onResponse(Call<AppointmentActionResponse> call, Response<AppointmentActionResponse> response) {
                btnApprove.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(AppointmentDetailActivity.this, "Randevu onaylandı!", Toast.LENGTH_SHORT).show();
                    loadDetails(); // reload
                } else {
                    Toast.makeText(AppointmentDetailActivity.this, "İşlem başarısız oldu.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AppointmentActionResponse> call, Throwable t) {
                btnApprove.setEnabled(true);
                Toast.makeText(AppointmentDetailActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showRejectDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Randevuyu Reddet");

        final TextInputEditText input = new TextInputEditText(this);
        input.setHint("Reddetme sebebiniz");
        builder.setView(input);

        builder.setPositiveButton("Reddet", (dialog, which) -> {
            String reason = input.getText().toString().trim();
            if (reason.isEmpty()) {
                Toast.makeText(AppointmentDetailActivity.this, "Sebep girmelisiniz.", Toast.LENGTH_SHORT).show();
                return;
            }

            AppointmentActionRequest request = new AppointmentActionRequest();
            request.action = "reject";
            request.reason = reason;

            btnReject.setEnabled(false);
            ApiClient.getApiInterface().respondToAppointment(appointmentId, request).enqueue(new Callback<AppointmentActionResponse>() {
                @Override
                public void onResponse(Call<AppointmentActionResponse> call, Response<AppointmentActionResponse> response) {
                    btnReject.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(AppointmentDetailActivity.this, "Randevu reddedildi.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(AppointmentDetailActivity.this, "İşlem başarısız oldu.", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<AppointmentActionResponse> call, Throwable t) {
                    btnReject.setEnabled(true);
                    Toast.makeText(AppointmentDetailActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        builder.setNegativeButton("İptal", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void startTranscriptScreen() {
        Intent intent = new Intent(this, SessionTranscriptActivity.class);
        intent.putExtra("appointmentId", appointmentId);
        String name = appointment.patientInfo != null ? appointment.patientInfo.firstName + " " + appointment.patientInfo.lastName : "Danışan";
        intent.putExtra("clientName", name);
        startActivity(intent);
    }

    private String getStatusText(String status) {
        if ("pending".equals(status) || "pending_expert_approval".equals(status)) return "Onay Bekliyor";
        if ("confirmed".equals(status)) return "Onaylandı";
        if ("rejected".equals(status)) return "Reddedildi";
        if ("completed".equals(status)) return "Tamamlandı";
        return status;
    }

    private int getStatusBg(String status) {
        if ("pending".equals(status) || "pending_expert_approval".equals(status)) return R.drawable.bg_status_pending;
        if ("confirmed".equals(status)) return R.drawable.bg_status_confirmed;
        if ("rejected".equals(status)) return R.drawable.bg_status_rejected;
        return R.drawable.bg_status_completed;
    }

    private int getStatusColor(String status) {
        if ("pending".equals(status) || "pending_expert_approval".equals(status)) return Color.parseColor("#FB8C00");
        if ("confirmed".equals(status)) return Color.parseColor("#1B8A5A");
        if ("rejected".equals(status)) return Color.parseColor("#D32F2F");
        return Color.parseColor("#008C8C");
    }

    private String formatIsoDate(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "-";
        try {
            String clean = isoDate.replace("Z", "+0000");
            java.text.SimpleDateFormat parser;
            if (clean.contains(".")) {
                parser = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", java.util.Locale.US);
            } else {
                parser = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", java.util.Locale.US);
            }
            java.util.Date date = parser.parse(clean);
            java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat("d MMMM yyyy - EEEE HH:mm", new java.util.Locale("tr"));
            return formatter.format(date);
        } catch (Exception e) {
            return isoDate;
        }
    }
}
