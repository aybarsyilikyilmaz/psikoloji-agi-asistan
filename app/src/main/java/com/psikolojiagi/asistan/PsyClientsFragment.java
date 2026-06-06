package com.psikolojiagi.asistan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.models.ClientListResponse;
import com.psikolojiagi.asistan.api.models.ClientListResponse.ClientLinkItem;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PsyClientsFragment extends Fragment {

    private TextView tvClientCount;
    private RecyclerView rvClients;
    private LinearLayout emptyStateClients;
    private ClientAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_psy_clients, container, false);

        tvClientCount = view.findViewById(R.id.tvClientCount);
        rvClients = view.findViewById(R.id.rvClients);
        emptyStateClients = view.findViewById(R.id.emptyStateClients);

        rvClients.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ClientAdapter(getContext());
        rvClients.setAdapter(adapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadClients();
    }

    private void loadClients() {
        ApiClient.getApiInterface().getMyClients().enqueue(new Callback<ClientListResponse>() {
            @Override
            public void onResponse(Call<ClientListResponse> call, Response<ClientListResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    List<ClientLinkItem> clients = response.body().data;
                    displayClients(clients);
                } else {
                    Toast.makeText(getContext(), "Danışanlar yüklenemedi.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ClientListResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayClients(List<ClientLinkItem> clients) {
        adapter.setItems(clients);

        int count = clients.size();
        tvClientCount.setText(count + " aktif danışan");

        if (clients.isEmpty()) {
            emptyStateClients.setVisibility(View.VISIBLE);
            rvClients.setVisibility(View.GONE);
        } else {
            emptyStateClients.setVisibility(View.GONE);
            rvClients.setVisibility(View.VISIBLE);
        }
    }
}
