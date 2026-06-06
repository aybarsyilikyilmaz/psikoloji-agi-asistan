package com.psikolojiagi.asistan;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class MatchFragment extends Fragment {

    private static final String PREFS_NAME = "PsikolojiAgiPrefs";
    private static final String USER_NAME_KEY = "userName";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_match, container, false);

        View btnStartMatch = view.findViewById(R.id.btnStartMatch);

        btnStartMatch.setOnClickListener(v -> {
            SharedPreferences prefs = requireContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String userName = prefs.getString(USER_NAME_KEY, "");

            Intent intent = new Intent(requireContext(), MatchTestActivity.class);
            intent.putExtra(USER_NAME_KEY, userName);
            startActivity(intent);
        });

        return view;
    }
}
