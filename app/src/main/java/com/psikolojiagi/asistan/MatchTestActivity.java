package com.psikolojiagi.asistan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.TextView;
import android.widget.ScrollView;

import androidx.appcompat.app.AppCompatActivity;

import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.ApiInterface;
import com.psikolojiagi.asistan.api.models.MatchOptionsResponse;
import com.psikolojiagi.asistan.api.models.MatchRequest;
import com.psikolojiagi.asistan.api.models.MatchResponse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 2. Ekran: Yapay Zeka Destekli Eşleştirme Testi Formu
 * Dinamik olarak API'den seçenekleri yükler, cevapları doğrular, POST istek atar ve sonuca yönlendirir.
 */
public class MatchTestActivity extends AppCompatActivity {

    private Spinner spSessionType, spConsultationType, spCity, spPriceRange;
    private EditText etClientAge, etTopicDetails;
    private android.widget.LinearLayout llExpertiseContainer, llTherapyMethodsContainer;
    private Button btnSubmitTest, btnBackStep;
    private ProgressBar progressBar;

    private android.widget.LinearLayout llStep1, llStep2, llStep3;
    private ScrollView svFormContainer;
    private View stepBar2, stepBar3;
    private TextView tvStepLabel2, tvStepLabel3;
    private int currentStep = 1;

    private String currentUserName, currentUserPhone;
    private List<MatchOptionsResponse.GroupedExpertise> groupedExpertiseList;
    private List<String> therapyMethodsList;
    private List<String> selectedExpertises = new ArrayList<>();
    private List<String> selectedTherapyMethods = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_test);

        spSessionType = findViewById(R.id.spSessionType);
        spConsultationType = findViewById(R.id.spConsultationType);
        spCity = findViewById(R.id.spCity);
        spPriceRange = findViewById(R.id.spPriceRange);
        etClientAge = findViewById(R.id.etClientAge);
        etTopicDetails = findViewById(R.id.etTopicDetails);
        llExpertiseContainer = findViewById(R.id.llExpertiseContainer);
        llTherapyMethodsContainer = findViewById(R.id.llTherapyMethodsContainer);
        btnSubmitTest = findViewById(R.id.btnSubmitTest);
        progressBar = findViewById(R.id.pbLoadingOptions);

        llStep1 = findViewById(R.id.llStep1);
        llStep2 = findViewById(R.id.llStep2);
        llStep3 = findViewById(R.id.llStep3);
        btnBackStep = findViewById(R.id.btnBackStep);
        svFormContainer = findViewById(R.id.svFormContainer);
        stepBar2 = findViewById(R.id.stepBar2);
        stepBar3 = findViewById(R.id.stepBar3);
        tvStepLabel2 = findViewById(R.id.tvStepLabel2);
        tvStepLabel3 = findViewById(R.id.tvStepLabel3);

        // SharedPreferences Verilerini Al (Giriş yapılmış isim ve telefon)
        SharedPreferences prefs = getSharedPreferences("PsikolojiAgiPrefs", MODE_PRIVATE);
        currentUserName = prefs.getString("userName", "Danışan");
        currentUserPhone = prefs.getString("userPhone", "05555555555");

        // Giriş Animasyonu (Ödev Kriteri: Simple animation or visual improvement)
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(1200);
        findViewById(R.id.tvTestTitle).startAnimation(fadeIn);
        findViewById(R.id.tvTestSub).startAnimation(fadeIn);
        findViewById(R.id.btnSubmitTest).startAnimation(fadeIn);

        // Sabit Seçenekleri Doldur
        setupStaticSpinners();

        // HTTP/GET Özelliği: Backend API'den dinamik seçenekleri (il, fiyat aralıkları) çek
        fetchMatchOptions();

        // Initialize Step UI
        updateStepUI();

        btnSubmitTest.setOnClickListener(v -> {
            if (currentStep == 1) {
                // Validate Step 1
                String ageStr = etClientAge.getText().toString().trim();
                if (ageStr.isEmpty()) {
                    Toast.makeText(this, "Lütfen yaşınızı giriniz.", Toast.LENGTH_SHORT).show();
                    return;
                }
                currentStep = 2;
                updateStepUI();

                AlphaAnimation stepIn = new AlphaAnimation(0.0f, 1.0f);
                stepIn.setDuration(400);
                llStep2.startAnimation(stepIn);

            } else if (currentStep == 2) {
                // Validate Step 2
                if (selectedExpertises.isEmpty()) {
                    Toast.makeText(this, "Lütfen en az bir konu seçiniz.", Toast.LENGTH_SHORT).show();
                    return;
                }
                currentStep = 3;
                updateStepUI();

                AlphaAnimation stepIn = new AlphaAnimation(0.0f, 1.0f);
                stepIn.setDuration(400);
                llStep3.startAnimation(stepIn);

            } else if (currentStep == 3) {
                // Validate Step 3
                String details = etTopicDetails.getText().toString().trim();
                if (details.isEmpty()) {
                    Toast.makeText(this, "Lütfen detay açıklaması alanını doldurunuz.", Toast.LENGTH_SHORT).show();
                    return;
                }

                String ageStr = etClientAge.getText().toString().trim();
                int age = Integer.parseInt(ageStr);

                // Mapped Request DTO
                MatchRequest request = new MatchRequest(
                        currentUserName,
                        currentUserPhone,
                        "Kendim", // Android app defaults to "Kendim" for applicationFor
                        age,
                        Collections.singletonList(spSessionType.getSelectedItem().toString()), // serviceType (Seans Tipi)
                        new ArrayList<>(selectedExpertises), // supportTopics
                        spConsultationType.getSelectedItem().toString(),
                        spCity.getSelectedItem().toString(),
                        spPriceRange.getSelectedItem().toString(),
                        new ArrayList<>(), // expectations
                        new ArrayList<>(selectedTherapyMethods), // therapyMethodPreference
                        details
                );

                // HTTP/POST Özelliği: Testi sunucuya gönder
                submitTestToBackend(request);
            }
        });

        btnBackStep.setOnClickListener(v -> {
            if (currentStep > 1) {
                currentStep--;
                updateStepUI();

                AlphaAnimation stepIn = new AlphaAnimation(0.0f, 1.0f);
                stepIn.setDuration(400);
                if (currentStep == 1) {
                    llStep1.startAnimation(stepIn);
                } else if (currentStep == 2) {
                    llStep2.startAnimation(stepIn);
                }
            }
        });
    }

    private void updateStepUI() {
        // Scroll to top
        svFormContainer.post(() -> svFormContainer.fullScroll(ScrollView.FOCUS_UP));

        // Toggle layout visibility
        if (currentStep == 1) {
            llStep1.setVisibility(View.VISIBLE);
            llStep2.setVisibility(View.GONE);
            llStep3.setVisibility(View.GONE);
            btnBackStep.setVisibility(View.GONE);
            btnSubmitTest.setText("Devam Et");
        } else if (currentStep == 2) {
            llStep1.setVisibility(View.GONE);
            llStep2.setVisibility(View.VISIBLE);
            llStep3.setVisibility(View.GONE);
            btnBackStep.setVisibility(View.VISIBLE);
            btnSubmitTest.setText("Devam Et");
        } else if (currentStep == 3) {
            llStep1.setVisibility(View.GONE);
            llStep2.setVisibility(View.GONE);
            llStep3.setVisibility(View.VISIBLE);
            btnBackStep.setVisibility(View.VISIBLE);
            btnSubmitTest.setText("🔍  Eşleştirme Analizini Başlat");
        }

        // Update step indicator colors
        int activeColor = getResources().getColor(R.color.white);
        int textActiveColor = getResources().getColor(R.color.white);
        int inactiveColor = android.graphics.Color.parseColor("#66FFFFFF");
        int textInactiveColor = android.graphics.Color.parseColor("#99FFFFFF");

        if (currentStep == 1) {
            stepBar2.setBackgroundColor(inactiveColor);
            tvStepLabel2.setTextColor(textInactiveColor);
            stepBar3.setBackgroundColor(inactiveColor);
            tvStepLabel3.setTextColor(textInactiveColor);
        } else if (currentStep == 2) {
            stepBar2.setBackgroundColor(activeColor);
            tvStepLabel2.setTextColor(textActiveColor);
            stepBar3.setBackgroundColor(inactiveColor);
            tvStepLabel3.setTextColor(textInactiveColor);
        } else if (currentStep == 3) {
            stepBar2.setBackgroundColor(activeColor);
            tvStepLabel2.setTextColor(textActiveColor);
            stepBar3.setBackgroundColor(activeColor);
            tvStepLabel3.setTextColor(textActiveColor);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_helpline) {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:08502220222"));
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_website) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://psikolojiagi.com"));
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_clear_data) {
            SharedPreferences sharedPreferences = getSharedPreferences("PsikolojiAgiPrefs", MODE_PRIVATE);
            sharedPreferences.edit().clear().apply();
            Toast.makeText(this, "Giriş bilgileri temizlendi. Ana ekrana dönün.", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupStaticSpinners() {
        // Seans Tipi (Session Type)
        String[] sessionTypeOptions = {"Bireysel Terapi", "Aile Terapisi", "Çift Terapisi", "Çocuk Ve Ergen Terapisi", "Cinsel Terapi"};
        ArrayAdapter<String> adapterSession = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sessionTypeOptions);
        adapterSession.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSessionType.setAdapter(adapterSession);

        // Görüşme Türü
        String[] typeOptions = {"Online", "Yüz Yüze", "Hibrit"};
        ArrayAdapter<String> adapterType = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, typeOptions);
        adapterType.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spConsultationType.setAdapter(adapterType);

        // Listen to Seans Tipi changes
        spSessionType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateExpertiseCheckboxes(sessionTypeOptions[position]);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void fetchMatchOptions() {
        progressBar.setVisibility(View.VISIBLE);
        ApiInterface apiService = ApiClient.getApiInterface();
        Call<MatchOptionsResponse> call = apiService.getMatchOptions();

        call.enqueue(new Callback<MatchOptionsResponse>() {
            @Override
            public void onResponse(Call<MatchOptionsResponse> call, Response<MatchOptionsResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    MatchOptionsResponse.OptionsData data = response.body().getData();
                    populateDynamicOptions(data);
                } else {
                    loadFallbackOptions();
                    String errMsg = "Seçenek hatası";
                    if (response.errorBody() != null) {
                        try {
                            errMsg += " (" + response.code() + "): " + response.errorBody().string();
                        } catch (Exception e) {
                            errMsg += " (" + response.code() + ")";
                        }
                    } else {
                        errMsg += " (Kod: " + response.code() + ")";
                    }
                    Toast.makeText(MatchTestActivity.this, errMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<MatchOptionsResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                loadFallbackOptions();
                Toast.makeText(MatchTestActivity.this, "Bağlantı hatası (Seçenekler): " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void populateDynamicOptions(MatchOptionsResponse.OptionsData data) {
        this.groupedExpertiseList = data.getGroupedExpertises();
        this.therapyMethodsList = data.getTherapyMethods();

        ArrayAdapter<String> adapterCity = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, data.getCities());
        adapterCity.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCity.setAdapter(adapterCity);

        ArrayAdapter<String> adapterPrice = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, data.getPriceRanges());
        adapterPrice.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPriceRange.setAdapter(adapterPrice);

        // Populate Therapy Methods checkboxes
        populateTherapyMethodCheckboxes();

        // Initial populate of expertises based on selected session type
        if (spSessionType.getSelectedItem() != null) {
            updateExpertiseCheckboxes(spSessionType.getSelectedItem().toString());
        }
    }

    private void populateTherapyMethodCheckboxes() {
        llTherapyMethodsContainer.removeAllViews();
        selectedTherapyMethods.clear();
        if (therapyMethodsList == null) return;

        for (String method : therapyMethodsList) {
            android.widget.CheckBox cb = new android.widget.CheckBox(this);
            cb.setText(method);
            cb.setTextColor(getResources().getColor(R.color.text_main));
            cb.setTextSize(14);
            cb.setPadding(8, 8, 8, 8);
            cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    if (selectedTherapyMethods.size() >= 3) {
                        cb.setChecked(false);
                        Toast.makeText(MatchTestActivity.this, "En fazla 3 terapi yöntemi seçebilirsiniz.", Toast.LENGTH_SHORT).show();
                    } else {
                        selectedTherapyMethods.add(method);
                    }
                } else {
                    selectedTherapyMethods.remove(method);
                }
            });
            llTherapyMethodsContainer.addView(cb);
        }
    }

    private void updateExpertiseCheckboxes(String selectedSessionType) {
        llExpertiseContainer.removeAllViews();
        selectedExpertises.clear();
        if (groupedExpertiseList == null) return;

        // Find the group matching the selectedSessionType
        MatchOptionsResponse.GroupedExpertise matchedGroup = null;
        for (MatchOptionsResponse.GroupedExpertise group : groupedExpertiseList) {
            if (group.getSessionType().equalsIgnoreCase(selectedSessionType)) {
                matchedGroup = group;
                break;
            }
        }

        if (matchedGroup == null || matchedGroup.getExpertises() == null || matchedGroup.getExpertises().isEmpty()) {
            android.widget.TextView tvEmpty = new android.widget.TextView(this);
            tvEmpty.setText("Bu oturum türü için konu bulunamadı.");
            tvEmpty.setTextColor(getResources().getColor(R.color.text_sub));
            llExpertiseContainer.addView(tvEmpty);
            return;
        }

        for (MatchOptionsResponse.ExpertiseItem item : matchedGroup.getExpertises()) {
            android.widget.CheckBox cb = new android.widget.CheckBox(this);
            cb.setText(item.getDescription() != null && !item.getDescription().isEmpty() ? item.getDescription() : item.getName());
            cb.setTextColor(getResources().getColor(R.color.text_main));
            cb.setTextSize(14);
            cb.setPadding(8, 8, 8, 8);
            cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    if (selectedExpertises.size() >= 3) {
                        cb.setChecked(false);
                        Toast.makeText(MatchTestActivity.this, "En fazla 3 konu seçebilirsiniz.", Toast.LENGTH_SHORT).show();
                    } else {
                        selectedExpertises.add(item.getName());
                    }
                } else {
                    selectedExpertises.remove(item.getName());
                }
            });
            llExpertiseContainer.addView(cb);
        }
    }

    private void loadFallbackOptions() {
        List<MatchOptionsResponse.GroupedExpertise> mockGrouped = new ArrayList<>();
        
        List<MatchOptionsResponse.ExpertiseItem> mockBireysel = new ArrayList<>();
        mockBireysel.add(new MatchOptionsResponse.ExpertiseItem("Depresyon", "Depresyon hakkında."));
        mockBireysel.add(new MatchOptionsResponse.ExpertiseItem("Anksiyete", "Kaygı Bozuklukları"));
        mockBireysel.add(new MatchOptionsResponse.ExpertiseItem("Panik Atak", "Panik Atak hakkında."));
        mockGrouped.add(new MatchOptionsResponse.GroupedExpertise("Bireysel Terapi", mockBireysel));

        List<MatchOptionsResponse.ExpertiseItem> mockAile = new ArrayList<>();
        mockAile.add(new MatchOptionsResponse.ExpertiseItem("Aile İçi Çatışmalar", "Aile İçi Çatışmalar hakkında."));
        mockAile.add(new MatchOptionsResponse.ExpertiseItem("Ebeveynlik Tutumları", "Ebeveynlik Tutumları hakkında."));
        mockGrouped.add(new MatchOptionsResponse.GroupedExpertise("Aile Terapisi", mockAile));

        List<MatchOptionsResponse.ExpertiseItem> mockCift = new ArrayList<>();
        mockCift.add(new MatchOptionsResponse.ExpertiseItem("İlişki Problemleri", "İlişki Problemleri hakkında."));
        mockCift.add(new MatchOptionsResponse.ExpertiseItem("Aldatma / Aldatılma", "Aldatma / Aldatılma hakkında."));
        mockGrouped.add(new MatchOptionsResponse.GroupedExpertise("Çift Terapisi", mockCift));

        List<String> mockMethods = new ArrayList<>();
        mockMethods.add("Bilişsel Davranışçı Terapi (BDT)");
        mockMethods.add("Şema Terapi");
        mockMethods.add("EMDR Terapi");

        List<String> mockCities = new ArrayList<>();
        mockCities.add("İstanbul");
        mockCities.add("Ankara");
        mockCities.add("İzmir");
        mockCities.add("Bursa");

        List<String> mockPrices = new ArrayList<>();
        mockPrices.add("Düşük Bütçe (0-1000₺)");
        mockPrices.add("Orta Bütçe (1000-2000₺)");
        mockPrices.add("Yüksek Bütçe (2000₺+)");

        MatchOptionsResponse.OptionsData mockData = new MatchOptionsResponse.OptionsData(
                mockGrouped, mockMethods, mockCities, mockPrices
        );

        populateDynamicOptions(mockData);
        Toast.makeText(this, "Bağlantı çevrimdışı: Örnek seçenekler yüklendi.", Toast.LENGTH_SHORT).show();
    }

    private void submitTestToBackend(MatchRequest request) {
        progressBar.setVisibility(View.VISIBLE);
        btnSubmitTest.setEnabled(false);

        ApiInterface apiService = ApiClient.getApiInterface();
        Call<MatchResponse> call = apiService.submitMatchTest(request);

        call.enqueue(new Callback<MatchResponse>() {
            @Override
            public void onResponse(Call<MatchResponse> call, Response<MatchResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnSubmitTest.setEnabled(true);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                        && response.body().getData() != null && response.body().getData().getRecordId() != null) {
                    String recordId = response.body().getData().getRecordId();
                    navigateToResults(recordId);
                } else {
                    String errMsg = "Gönderim başarısız";
                    if (response.body() != null) {
                        errMsg += " (sunucu kodu: " + response.code() + ")";
                        if (response.body().getData() != null && response.body().getData().getMessage() != null) {
                            errMsg += ": " + response.body().getData().getMessage();
                        }
                    } else if (response.errorBody() != null) {
                        try {
                            errMsg += " (" + response.code() + "): " + response.errorBody().string();
                        } catch (Exception e) {
                            errMsg += " (" + response.code() + ")";
                        }
                    } else {
                        errMsg += " (Kod: " + response.code() + ")";
                    }
                    Toast.makeText(MatchTestActivity.this, errMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<MatchResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSubmitTest.setEnabled(true);
                Toast.makeText(MatchTestActivity.this, "Bağlantı hatası (Gönderim): " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToResults(String recordId) {
        // Explicit Intent ile Ekran 3'e geçiş
        Intent intent = new Intent(MatchTestActivity.this, MatchResultActivity.class);
        intent.putExtra("RECORD_ID_KEY", recordId);
        startActivity(intent);
    }
}
