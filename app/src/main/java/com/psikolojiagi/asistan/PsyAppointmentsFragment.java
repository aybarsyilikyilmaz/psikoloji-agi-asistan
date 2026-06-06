package com.psikolojiagi.asistan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.models.AppointmentListResponse;
import com.psikolojiagi.asistan.api.models.AppointmentListResponse.AppointmentItem;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PsyAppointmentsFragment extends Fragment {

    private TabLayout tabLayout;
    private RecyclerView rvAppointments;
    private LinearLayout emptyState;
    private AppointmentAdapter adapter;

    private List<AppointmentItem> allAppointments = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_psy_appointments, container, false);

        tabLayout = view.findViewById(R.id.tabAppointments);
        rvAppointments = view.findViewById(R.id.rvAppointments);
        emptyState = view.findViewById(R.id.emptyState);

        rvAppointments.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AppointmentAdapter(getContext());
        rvAppointments.setAdapter(adapter);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterAndDisplay(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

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
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    allAppointments = response.body().data;
                    filterAndDisplay(tabLayout.getSelectedTabPosition());
                } else {
                    Toast.makeText(getContext(), "Randevular yüklenemedi.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AppointmentListResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterAndDisplay(int tabIndex) {
        List<AppointmentItem> filtered = new ArrayList<>();
        for (AppointmentItem item : allAppointments) {
            if (tabIndex == 0) { // Bekleyen
                if ("pending".equals(item.status)) {
                    filtered.add(item);
                }
            } else if (tabIndex == 1) { // Onaylanan
                if ("confirmed".equals(item.status)) {
                    filtered.add(item);
                }
            } else if (tabIndex == 2) { // Tamamlanan
                if ("completed".equals(item.status)) {
                    filtered.add(item);
                }
            }
        }

        adapter.setItems(filtered);

        if (filtered.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            rvAppointments.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            rvAppointments.setVisibility(View.VISIBLE);
        }
    }
}
