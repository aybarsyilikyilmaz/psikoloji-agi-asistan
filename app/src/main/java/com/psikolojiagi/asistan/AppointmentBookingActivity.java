package com.psikolojiagi.asistan;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;

import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.ApiInterface;
import com.psikolojiagi.asistan.api.models.AppointmentResponse;
import com.psikolojiagi.asistan.models.AppointmentRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AppointmentBookingActivity extends AppCompatActivity {

    private ImageView ivBookAvatar;
    private TextView tvBookName, tvBookTitle, tvSelectedDayLabel;
    private TextInputEditText etFullName, etPhone, etEmail;
    private RecyclerView rvDays, rvHours;
    private LinearLayout llSelectedTimesContainer;
    private Button btnConfirmAppointment;

    private List<DayModel> daysList = new ArrayList<>();
    private List<String> hoursList = new ArrayList<>();
    
    // Format: "YYYY-MM-DD HH:mm" -> User readable: "05 Haziran Çarşamba 14:00"
    private List<SelectedTime> selectedTimes = new ArrayList<>();

    private DayAdapter dayAdapter;
    private HourAdapter hourAdapter;

    private DayModel currentSelectedDay;
    private String psychologistSlug;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_booking);

        ivBookAvatar = findViewById(R.id.ivBookAvatar);
        tvBookName = findViewById(R.id.tvBookName);
        tvBookTitle = findViewById(R.id.tvBookTitle);
        tvSelectedDayLabel = findViewById(R.id.tvSelectedDayLabel);
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        rvDays = findViewById(R.id.rvDays);
        rvHours = findViewById(R.id.rvHours);
        llSelectedTimesContainer = findViewById(R.id.llSelectedTimesContainer);
        btnConfirmAppointment = findViewById(R.id.btnConfirmAppointment);
        ImageButton btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        // Uzman Bilgileri
        String name = getIntent().getStringExtra("PSYCHOLOGIST_NAME");
        String title = getIntent().getStringExtra("PSYCHOLOGIST_TITLE");
        String image = getIntent().getStringExtra("PSYCHOLOGIST_IMAGE");
        psychologistSlug = getIntent().getStringExtra("PSYCHOLOGIST_SLUG");

        if (name != null) tvBookName.setText(name);
        if (title != null) tvBookTitle.setText(title);
        if (image != null && !image.isEmpty()) {
            if (!image.startsWith("http")) {
                String baseUrl = ApiClient.BASE_URL;
                if (baseUrl.endsWith("/")) {
                    baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
                }
                image = baseUrl + image;
            }
            Glide.with(this)
                 .load(image)
                 .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                 .skipMemoryCache(true)
                 .centerCrop()
                 .into(ivBookAvatar);
        }

        // Setup Takvim Verisi
        generateDays();
        generateHours();

        // Setup Days RecyclerView
        rvDays.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        dayAdapter = new DayAdapter(daysList, day -> {
            currentSelectedDay = day;
            tvSelectedDayLabel.setText(day.dayName + ", " + day.dayNumber + " " + day.monthName + " Saatleri");
            hourAdapter.notifyDataSetChanged(); // Saati yenile (seçimleri check etmek için)
        });
        rvDays.setAdapter(dayAdapter);

        // İlk günü seç
        if (!daysList.isEmpty()) {
            currentSelectedDay = daysList.get(0);
            tvSelectedDayLabel.setText(currentSelectedDay.dayName + ", " + currentSelectedDay.dayNumber + " " + currentSelectedDay.monthName + " Saatleri");
        }

        // Setup Hours RecyclerView
        rvHours.setLayoutManager(new GridLayoutManager(this, 4));
        hourAdapter = new HourAdapter(hoursList, hour -> {
            toggleHourSelection(currentSelectedDay, hour);
        });
        rvHours.setAdapter(hourAdapter);

        // Gönder Butonu
        btnConfirmAppointment.setOnClickListener(v -> {
            String fullName = etFullName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            if (fullName.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Lütfen adınızı, telefon numaranızı ve e-posta adresinizi girin.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedTimes.size() != 3) {
                Toast.makeText(this, "Lütfen 3 farklı saat seçin.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (psychologistSlug == null || psychologistSlug.isEmpty()) {
                Toast.makeText(this, "Psikolog bilgisi eksik.", Toast.LENGTH_SHORT).show();
                return;
            }

            btnConfirmAppointment.setEnabled(false);
            btnConfirmAppointment.setText("Gönderiliyor...");

            List<AppointmentRequest.TimeSlot> slots = new ArrayList<>();
            for (SelectedTime st : selectedTimes) {
                slots.add(new AppointmentRequest.TimeSlot(st.day.dayNumber + " " + st.day.monthName, st.hour));
            }

            AppointmentRequest request = new AppointmentRequest(fullName, phone, email, psychologistSlug, slots);
            ApiInterface apiService = ApiClient.getClient().create(ApiInterface.class);

            apiService.bookAppointment(request).enqueue(new Callback<AppointmentResponse>() {
                @Override
                public void onResponse(Call<AppointmentResponse> call, Response<AppointmentResponse> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(AppointmentBookingActivity.this, "Randevu talebiniz başarıyla alındı! E-posta ile bilgilendirileceksiniz.", Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Toast.makeText(AppointmentBookingActivity.this, "Bir hata oluştu. Lütfen tekrar deneyin.", Toast.LENGTH_SHORT).show();
                        btnConfirmAppointment.setEnabled(true);
                        btnConfirmAppointment.setText("Randevu Talep Et (" + selectedTimes.size() + "/3)");
                    }
                }

                @Override
                public void onFailure(Call<AppointmentResponse> call, Throwable t) {
                    Toast.makeText(AppointmentBookingActivity.this, "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    btnConfirmAppointment.setEnabled(true);
                    btnConfirmAppointment.setText("Randevu Talep Et (" + selectedTimes.size() + "/3)");
                }
            });
        });
    }

    private void generateDays() {
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdfDayName = new SimpleDateFormat("EEE", new Locale("tr"));
        SimpleDateFormat sdfMonth = new SimpleDateFormat("MMMM", new Locale("tr"));

        for (int i = 0; i < 14; i++) {
            DayModel day = new DayModel();
            day.dateObj = cal.getTime();
            day.dayNumber = String.valueOf(cal.get(Calendar.DAY_OF_MONTH));
            day.dayName = sdfDayName.format(cal.getTime());
            day.monthName = sdfMonth.format(cal.getTime());
            daysList.add(day);

            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
    }

    private void generateHours() {
        hoursList.add("08:00"); hoursList.add("09:00"); hoursList.add("10:00");
        hoursList.add("11:00"); hoursList.add("12:00"); hoursList.add("13:00");
        hoursList.add("14:00"); hoursList.add("15:00"); hoursList.add("16:00");
        hoursList.add("17:00"); hoursList.add("18:00");
    }

    private void toggleHourSelection(DayModel day, String hour) {
        String matchKey = getUniqueTimeKey(day, hour);
        SelectedTime existing = null;

        for (SelectedTime st : selectedTimes) {
            if (st.uniqueKey.equals(matchKey)) {
                existing = st;
                break;
            }
        }

        if (existing != null) {
            selectedTimes.remove(existing);
        } else {
            if (selectedTimes.size() >= 3) {
                Toast.makeText(this, "En fazla 3 saat seçebilirsiniz.", Toast.LENGTH_SHORT).show();
                return;
            }
            SelectedTime newTime = new SelectedTime();
            newTime.day = day;
            newTime.hour = hour;
            newTime.uniqueKey = matchKey;
            selectedTimes.add(newTime);
        }

        hourAdapter.notifyDataSetChanged();
        updateSelectedTimesUI();
    }

    private String getUniqueTimeKey(DayModel day, String hour) {
        return day.dayNumber + day.monthName + day.dayName + hour;
    }

    private void updateSelectedTimesUI() {
        llSelectedTimesContainer.removeAllViews();
        
        for (SelectedTime st : selectedTimes) {
            View view = LayoutInflater.from(this).inflate(R.layout.item_calendar_selected_time, llSelectedTimesContainer, false);
            TextView tvText = view.findViewById(R.id.tvSelectedTimeText);
            ImageButton btnRemove = view.findViewById(R.id.btnRemoveTime);

            tvText.setText(st.day.dayNumber + " " + st.day.monthName + " " + st.day.dayName + " - " + st.hour);

            btnRemove.setOnClickListener(v -> {
                selectedTimes.remove(st);
                hourAdapter.notifyDataSetChanged();
                updateSelectedTimesUI();
            });

            llSelectedTimesContainer.addView(view);
        }

        btnConfirmAppointment.setText("Randevu Talep Et (" + selectedTimes.size() + "/3)");
        btnConfirmAppointment.setEnabled(selectedTimes.size() == 3);
    }

    // --- Models ---
    private static class DayModel {
        Date dateObj;
        String dayNumber;
        String dayName;
        String monthName;
    }

    private static class SelectedTime {
        DayModel day;
        String hour;
        String uniqueKey;
    }

    // --- Adapters ---
    private class DayAdapter extends RecyclerView.Adapter<DayAdapter.DayViewHolder> {
        List<DayModel> list;
        OnDayClickListener listener;
        int selectedPos = 0;

        DayAdapter(List<DayModel> list, OnDayClickListener listener) {
            this.list = list;
            this.listener = listener;
        }

        @NonNull @Override
        public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_calendar_day, parent, false);
            return new DayViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
            DayModel day = list.get(position);
            holder.tvNum.setText(day.dayNumber);
            holder.tvName.setText(day.dayName);
            holder.tvMonth.setText(day.monthName);

            if (position == selectedPos) {
                holder.container.setBackgroundResource(R.drawable.bg_day_selector_selected);
            } else {
                holder.container.setBackgroundResource(R.drawable.bg_day_selector_unselected);
            }

            holder.itemView.setOnClickListener(v -> {
                int oldPos = selectedPos;
                selectedPos = position;
                notifyItemChanged(oldPos);
                notifyItemChanged(selectedPos);
                listener.onDayClick(day);
            });
        }

        @Override public int getItemCount() { return list.size(); }

        class DayViewHolder extends RecyclerView.ViewHolder {
            LinearLayout container;
            TextView tvNum, tvName, tvMonth;
            DayViewHolder(@NonNull View itemView) {
                super(itemView);
                container = itemView.findViewById(R.id.llDayContainer);
                tvNum = itemView.findViewById(R.id.tvDayNumber);
                tvName = itemView.findViewById(R.id.tvDayName);
                tvMonth = itemView.findViewById(R.id.tvMonthName);
            }
        }
    }

    interface OnDayClickListener { void onDayClick(DayModel day); }

    private class HourAdapter extends RecyclerView.Adapter<HourAdapter.HourViewHolder> {
        List<String> list;
        OnHourClickListener listener;

        HourAdapter(List<String> list, OnHourClickListener listener) {
            this.list = list;
            this.listener = listener;
        }

        @NonNull @Override
        public HourViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_calendar_hour, parent, false);
            return new HourViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull HourViewHolder holder, int position) {
            String hour = list.get(position);
            holder.tvHour.setText(hour);

            boolean isSelected = false;
            String matchKey = getUniqueTimeKey(currentSelectedDay, hour);
            for (SelectedTime st : selectedTimes) {
                if (st.uniqueKey.equals(matchKey)) {
                    isSelected = true;
                    break;
                }
            }

            if (isSelected) {
                holder.tvHour.setBackgroundResource(R.drawable.bg_hour_selector_selected);
                holder.tvHour.setTextColor(getResources().getColor(R.color.white));
            } else {
                holder.tvHour.setBackgroundResource(R.drawable.bg_hour_selector_unselected);
                holder.tvHour.setTextColor(getResources().getColor(R.color.text_main));
            }

            holder.itemView.setOnClickListener(v -> listener.onHourClick(hour));
        }

        @Override public int getItemCount() { return list.size(); }

        class HourViewHolder extends RecyclerView.ViewHolder {
            TextView tvHour;
            HourViewHolder(@NonNull View itemView) {
                super(itemView);
                tvHour = itemView.findViewById(R.id.tvHour);
            }
        }
    }

    interface OnHourClickListener { void onHourClick(String hour); }
}
