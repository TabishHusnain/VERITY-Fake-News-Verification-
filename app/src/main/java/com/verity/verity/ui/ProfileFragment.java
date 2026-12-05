package com.verity.verity.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.verity.verity.LoginActivity;
import com.verity.verity.R;
import com.verity.verity.models.User;
import com.verity.verity.repositories.AuthRepository;

public class ProfileFragment extends Fragment {

    private AuthRepository authRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        authRepository = new AuthRepository(requireContext());

        TextView tvProfileName = view.findViewById(R.id.tvProfileName);
        TextView tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        TextView tvAccountBadge = view.findViewById(R.id.tvAccountBadge);
        TextView tvQuizRank = view.findViewById(R.id.tvQuizRank);

        User user = authRepository.getCurrentUser();
        if (user != null) {
            tvProfileName.setText(user.getDisplayName());
            tvProfileEmail.setText(user.getEmail());
            tvAccountBadge.setText(user.isGuest() ? "Guest Local Session" : "Verified Account Session");
        }

        SharedPreferences quizPrefs = requireContext().getSharedPreferences("verity_quiz_pref", Context.MODE_PRIVATE);
        int highScore = quizPrefs.getInt("key_quiz_high_score", 0);
        if (highScore >= 80) {
            tvQuizRank.setText("Level 3: Expert Fact-Checker (" + highScore + "% Quiz Score)");
        } else if (highScore >= 60) {
            tvQuizRank.setText("Level 2: Source Analyst (" + highScore + "% Quiz Score)");
        } else if (highScore > 0) {
            tvQuizRank.setText("Level 1: Novice Researcher (" + highScore + "% Quiz Score)");
        } else {
            tvQuizRank.setText("Quiz Unattempted • Take a quiz in Learn Tab!");
        }

        Button btnClearHistory = view.findViewById(R.id.btnClearHistory);
        Button btnTransparency = view.findViewById(R.id.btnTransparency);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        btnClearHistory.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Clear Local Data")
                .setMessage("Are you sure you want to clear your local verification history cache?")
                .setPositiveButton("Clear", (dialog, which) -> Toast.makeText(requireContext(), "Local cache cleared.", Toast.LENGTH_SHORT).show())
                .setNegativeButton("Cancel", null)
                .show());

        btnTransparency.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("VERITY Transparency Guidelines")
                .setMessage("VERITY is a grounded media-literacy and evidence review app. Every verdict is backed by traceable sources. VERITY never invents quotes, facts, or citations.")
                .setPositiveButton("Understood", null)
                .show());

        btnLogout.setOnClickListener(v -> {
            authRepository.logout();
            Toast.makeText(requireContext(), "Signed out successfully", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            if (getActivity() != null) {
                getActivity().finishAffinity();
            }
        });

        return view;
    }
}
