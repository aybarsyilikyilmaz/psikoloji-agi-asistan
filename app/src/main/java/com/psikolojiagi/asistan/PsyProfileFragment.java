package com.psikolojiagi.asistan;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.models.Psychologist;
import com.psikolojiagi.asistan.api.models.PsychologistDetailResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PsyProfileFragment extends Fragment {

    private ImageView ivPsyProfileAvatar;
    private TextView tvPsyProfileInitials, tvPsyProfileName, tvPsyProfileTitle;
    private TextView tvPsyProfileEmail, tvPsyProfilePhone, tvPsyProfileExpertises;
    private MaterialButton btnLogoutPsy, btnEditPsyProfile;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_psy_profile, container, false);

        ivPsyProfileAvatar = view.findViewById(R.id.ivPsyProfileAvatar);
        tvPsyProfileInitials = view.findViewById(R.id.tvPsyProfileInitials);
        tvPsyProfileName = view.findViewById(R.id.tvPsyProfileName);
        tvPsyProfileTitle = view.findViewById(R.id.tvPsyProfileTitle);
        tvPsyProfileEmail = view.findViewById(R.id.tvPsyProfileEmail);
        tvPsyProfilePhone = view.findViewById(R.id.tvPsyProfilePhone);
        tvPsyProfileExpertises = view.findViewById(R.id.tvPsyProfileExpertises);
        btnLogoutPsy = view.findViewById(R.id.btnLogoutPsy);
        btnEditPsyProfile = view.findViewById(R.id.btnEditPsyProfile);

        btnLogoutPsy.setOnClickListener(v -> logoutUser());
        btnEditPsyProfile.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), PsyProfileEditActivity.class);
            startActivity(intent);
        });

        loadProfileData();

        return view;
    }

    private void loadProfileData() {
        ApiClient.getApiInterface().getMyProfile().enqueue(new Callback<PsychologistDetailResponse>() {
            @Override
            public void onResponse(Call<PsychologistDetailResponse> call, Response<PsychologistDetailResponse> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    displayProfile(response.body().getData());
                } else {
                    if (isAdded()) {
                        Toast.makeText(getContext(), "Profil bilgileri yüklenemedi.", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<PsychologistDetailResponse> call, Throwable t) {
                if (isAdded()) {
                    Toast.makeText(getContext(), "Bağlantı hatası: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void displayProfile(Psychologist profile) {
        tvPsyProfileName.setText(profile.getFullName());
        tvPsyProfileTitle.setText(profile.getTitle() != null ? profile.getTitle() : "Uzman Psikolog");

        // Display contact info from prefs or default since user object is referenced inside detail
        SharedPreferences prefs = requireContext().getSharedPreferences("PsikolojiAgiPrefs", Context.MODE_PRIVATE);
        String savedEmail = prefs.getString("userEmail", "-");
        String savedPhone = prefs.getString("userPhone", "-");

        tvPsyProfileEmail.setText("E-posta: " + savedEmail);
        tvPsyProfilePhone.setText("Telefon: " + savedPhone);

        // Expertises
        String expertises = profile.getExpertise();
        if (expertises != null && !expertises.isEmpty()) {
            tvPsyProfileExpertises.setText(expertises);
        } else {
            tvPsyProfileExpertises.setText("Belirtilmemiş");
        }

        // Initials
        String initial = "";
        if (profile.getFirstName() != null && !profile.getFirstName().isEmpty()) {
            initial += profile.getFirstName().substring(0, 1).toUpperCase();
        }
        tvPsyProfileInitials.setText(initial);

        // Avatar
        String imagePath = profile.getImage();
        if (imagePath != null && !imagePath.isEmpty()) {
            if (!imagePath.startsWith("http")) {
                String baseUrl = ApiClient.BASE_URL;
                if (baseUrl.endsWith("/")) {
                    baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
                }
                imagePath = baseUrl + imagePath;
            }
            ivPsyProfileAvatar.setVisibility(View.VISIBLE);
            Glide.with(this)
                 .load(imagePath)
                 .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                 .skipMemoryCache(true)
                 .centerCrop()
                 .into(ivPsyProfileAvatar);
        } else {
            ivPsyProfileAvatar.setVisibility(View.GONE);
        }
    }

    private void logoutUser() {
        if (getContext() == null) return;

        SharedPreferences prefs = requireContext().getSharedPreferences("PsikolojiAgiPrefs", Context.MODE_PRIVATE);
        prefs.edit().clear().apply(); // Clear all (token, role, name, email, phone)
        ApiClient.setToken(null);

        Intent intent = new Intent(requireContext(), AuthActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}
