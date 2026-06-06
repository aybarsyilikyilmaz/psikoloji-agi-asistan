package com.psikolojiagi.asistan;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.models.AppointmentDetailResponse;
import com.psikolojiagi.asistan.api.models.AppointmentListResponse.AppointmentItem;
import com.psikolojiagi.asistan.api.models.TranscriptRequest;
import com.psikolojiagi.asistan.api.models.TranscriptResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SessionTranscriptActivity extends AppCompatActivity {

    private String appointmentId;
    private String clientName;

    private ImageButton btnBack;
    private TextView tvSubtitle, tvSummary, tvTopics, tvOriginal;
    private CardView cvInputForm, cvAnalysisResult;
    private LinearLayout llLoading;
    private TextInputEditText etNotes;
    private MaterialButton btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_transcript);

        appointmentId = getIntent().getStringExtra("appointmentId");
        clientName = getIntent().getStringExtra("clientName");

        if (appointmentId == null) {
            Toast.makeText(this, "Hata: Geçersiz seans.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnBack = findViewById(R.id.btnTranscriptBack);
        tvSubtitle = findViewById(R.id.tvTranscriptSubtitle);
        tvSummary = findViewById(R.id.tvAnalysisSummary);
        tvTopics = findViewById(R.id.tvAnalysisTopics);
        tvOriginal = findViewById(R.id.tvOriginalNote);
        cvInputForm = findViewById(R.id.cvInputForm);
        cvAnalysisResult = findViewById(R.id.cvAnalysisResult);
        llLoading = findViewById(R.id.llTranscriptLoading);
        etNotes = findViewById(R.id.etTranscriptText);
        btnSubmit = findViewById(R.id.btnSubmitTranscript);

        tvSubtitle.setText(clientName != null ? clientName : "Danışan");
        btnBack.setOnClickListener(v -> finish());
        btnSubmit.setOnClickListener(v -> submitNotes());

        loadDetails();
    }

    private void loadDetails() {
        ApiClient.getApiInterface().getAppointmentDetail(appointmentId).enqueue(new Callback<AppointmentDetailResponse>() {
            @Override
            public void onResponse(Call<AppointmentDetailResponse> call, Response<AppointmentDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    AppointmentItem appointment = response.body().data;
                    if ("completed".equals(appointment.status) && appointment.transcript != null) {
                        displayAnalysis(appointment.transcript.text, appointment.transcript.summary, appointment.transcript.keyTopics);
                    } else {
                        cvInputForm.setVisibility(View.VISIBLE);
                        cvAnalysisResult.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onFailure(Call<AppointmentDetailResponse> call, Throwable t) {
                // Ignore silent loader error
            }
        });
    }

    private void submitNotes() {
        String text = etNotes.getText().toString().trim();
        if (text.length() < 10) {
            Toast.makeText(this, "Lütfen en az 10 karakterlik bir seans notu yazın.", Toast.LENGTH_SHORT).show();
            return;
        }

        cvInputForm.setVisibility(View.GONE);
        llLoading.setVisibility(View.VISIBLE);

        TranscriptRequest request = new TranscriptRequest(text);
        ApiClient.getApiInterface().transcribeSession(appointmentId, request).enqueue(new Callback<TranscriptResponse>() {
            @Override
            public void onResponse(Call<TranscriptResponse> call, Response<TranscriptResponse> response) {
                llLoading.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    TranscriptResponse.TranscriptDetails transcript = response.body().data.transcript;
                    if (transcript != null) {
                        displayAnalysis(transcript.text, transcript.summary, transcript.keyTopics);
                        Toast.makeText(SessionTranscriptActivity.this, "Seans notu kaydedildi!", Toast.LENGTH_SHORT).show();
                    } else {
                        cvInputForm.setVisibility(View.VISIBLE);
                        Toast.makeText(SessionTranscriptActivity.this, "Transkript verisi boş döndü.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    cvInputForm.setVisibility(View.VISIBLE);
                    Toast.makeText(SessionTranscriptActivity.this, "Sunucu hatası. Lütfen tekrar deneyin.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TranscriptResponse> call, Throwable t) {
                llLoading.setVisibility(View.GONE);
                cvInputForm.setVisibility(View.VISIBLE);
                Toast.makeText(SessionTranscriptActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayAnalysis(String originalText, String summary, java.util.List<String> keyTopics) {
        cvInputForm.setVisibility(View.GONE);
        llLoading.setVisibility(View.GONE);
        cvAnalysisResult.setVisibility(View.VISIBLE);

        tvSummary.setText(summary != null && !summary.isEmpty() ? summary : "Özet bulunamadı.");
        tvOriginal.setText(originalText);

        if (keyTopics != null && !keyTopics.isEmpty()) {
            StringBuilder topicsStr = new StringBuilder();
            for (int i = 0; i < keyTopics.size(); i++) {
                topicsStr.append("• ").append(keyTopics.get(i));
                if (i < keyTopics.size() - 1) {
                    topicsStr.append("\n");
                }
            }
            tvTopics.setText(topicsStr.toString());
        } else {
            tvTopics.setText("Bulunamadı.");
        }
    }
}
