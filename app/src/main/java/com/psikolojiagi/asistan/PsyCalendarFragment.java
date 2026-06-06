package com.psikolojiagi.asistan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.models.AppointmentListResponse;
import com.psikolojiagi.asistan.api.models.AppointmentListResponse.AppointmentItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PsyCalendarFragment extends Fragment {

    private CalendarView calendarView;
    private TextView tvSelectedDateHeader;
    private RecyclerView rvCalendarSessions;
    private LinearLayout llCalendarEmptyState;
    private AppointmentAdapter adapter;

    private List<AppointmentItem> allAppointments = new ArrayList<>();
    private Calendar selectedCalendar = Calendar.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_psy_calendar, container, false);

        calendarView = view.findViewById(R.id.calendarView);
        tvSelectedDateHeader = view.findViewById(R.id.tvSelectedDateHeader);
        rvCalendarSessions = view.findViewById(R.id.rvCalendarSessions);
        llCalendarEmptyState = view.findViewById(R.id.llCalendarEmptyState);

        rvCalendarSessions.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AppointmentAdapter(getContext());
        rvCalendarSessions.setAdapter(adapter);

        // Calendar selected date change listener
        calendarView.setOnDateChangeListener((view1, year, month, dayOfMonth) -> {
            selectedCalendar.set(Calendar.YEAR, year);
            selectedCalendar.set(Calendar.MONTH, month);
            selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateSelectedDateHeader();
            filterAndDisplay();
        });

        updateSelectedDateHeader();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAppointments();
    }

    private void loadAppointments() {
        ApiClient.getApiInterface().getPsychologistAppointments(1).enqueue(new Callback<AppointmentListResponse>() {
            @Override
            public void onResponse(Call<AppointmentListResponse> call, Response<AppointmentListResponse> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null && response.body().data != null) {
                    allAppointments = response.body().data;
                    filterAndDisplay();
                } else {
                    if (isAdded()) {
                        Toast.makeText(getContext(), "Randevular yüklenemedi.", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<AppointmentListResponse> call, Throwable t) {
                if (isAdded()) {
                    Toast.makeText(getContext(), "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void updateSelectedDateHeader() {
        SimpleDateFormat sdf = new SimpleDateFormat("d MMMM yyyy, EEEE", new Locale("tr"));
        tvSelectedDateHeader.setText(sdf.format(selectedCalendar.getTime()) + " Seansları");
    }

    private void filterAndDisplay() {
        List<AppointmentItem> filtered = new ArrayList<>();
        
        int selYear = selectedCalendar.get(Calendar.YEAR);
        int selMonth = selectedCalendar.get(Calendar.MONTH);
        int selDay = selectedCalendar.get(Calendar.DAY_OF_MONTH);

        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        for (AppointmentItem item : allAppointments) {
            // Only display confirmed/completed appointments on the calendar
            if (!"confirmed".equals(item.status) && !"completed".equals(item.status)) {
                continue;
            }

            if (item.timeManagement != null && item.timeManagement.scheduledDate != null) {
                try {
                    // Extract Date
                    String isoDate = item.timeManagement.scheduledDate.replace("Z", "+0000");
                    java.text.SimpleDateFormat isoParser;
                    if (isoDate.contains(".")) {
                        isoParser = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", java.util.Locale.US);
                    } else {
                        isoParser = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", java.util.Locale.US);
                    }
                    Date dateObj = isoParser.parse(isoDate);
                    
                    Calendar apptCal = Calendar.getInstance();
                    apptCal.setTime(dateObj);

                    if (apptCal.get(Calendar.YEAR) == selYear &&
                        apptCal.get(Calendar.MONTH) == selMonth &&
                        apptCal.get(Calendar.DAY_OF_MONTH) == selDay) {
                        filtered.add(item);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        adapter.setItems(filtered);

        if (filtered.isEmpty()) {
            llCalendarEmptyState.setVisibility(View.VISIBLE);
            rvCalendarSessions.setVisibility(View.GONE);
        } else {
            llCalendarEmptyState.setVisibility(View.GONE);
            rvCalendarSessions.setVisibility(View.VISIBLE);
        }
    }
}
