package com.verity.verity.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.verity.verity.MainActivity;
import com.verity.verity.R;
import com.verity.verity.ReportDetailActivity;
import com.verity.verity.adapters.ReportAdapter;
import com.verity.verity.models.User;
import com.verity.verity.models.VerificationReport;
import com.verity.verity.repositories.AuthRepository;
import com.verity.verity.repositories.ReportRepository;

import java.util.List;

public class DashboardFragment extends Fragment {

    private ReportRepository reportRepository;
    private AuthRepository authRepository;
    private ReportAdapter reportAdapter;

    private TextView tvWelcomeUser, tvStatTotal, tvStatVerified, tvStatMisleading;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        reportRepository = new ReportRepository(requireContext());
        authRepository = new AuthRepository(requireContext());

        tvWelcomeUser = view.findViewById(R.id.tvWelcomeUser);
        tvStatTotal = view.findViewById(R.id.tvStatTotal);
        tvStatVerified = view.findViewById(R.id.tvStatVerified);
        tvStatMisleading = view.findViewById(R.id.tvStatMisleading);

        User currentUser = authRepository.getCurrentUser();
        if (currentUser != null) {
            tvWelcomeUser.setText("Welcome, " + currentUser.getDisplayName());
        }

        View btnQuickText = view.findViewById(R.id.btnQuickText);
        View btnQuickUrl = view.findViewById(R.id.btnQuickUrl);
        View btnQuickOcr = view.findViewById(R.id.btnQuickOcr);
        TextView tvViewAllHistory = view.findViewById(R.id.tvViewAllHistory);

        btnQuickText.setOnClickListener(v -> navigateToTab(R.id.nav_verify));
        btnQuickUrl.setOnClickListener(v -> navigateToTab(R.id.nav_verify));
        btnQuickOcr.setOnClickListener(v -> navigateToTab(R.id.nav_verify));
        tvViewAllHistory.setOnClickListener(v -> navigateToTab(R.id.nav_history));

        RecyclerView rvRecentReports = view.findViewById(R.id.rvRecentReports);
        rvRecentReports.setLayoutManager(new LinearLayoutManager(requireContext()));

        reportAdapter = new ReportAdapter(requireContext(), new ReportAdapter.OnReportClickListener() {
            @Override
            public void onReportClick(VerificationReport report) {
                Intent intent = new Intent(requireContext(), ReportDetailActivity.class);
                intent.putExtra("report_extra", report);
                startActivity(intent);
            }

            @Override
            public void onSaveClick(VerificationReport report) {
                reportRepository.toggleSaveStatus(report.getId());
                loadDashboardData();
                Toast.makeText(requireContext(), report.isSaved() ? "Saved to history" : "Removed from saved", Toast.LENGTH_SHORT).show();
            }
        });

        rvRecentReports.setAdapter(reportAdapter);

        loadDashboardData();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void loadDashboardData() {
        List<VerificationReport> all = reportRepository.getAllReports();
        reportAdapter.setReports(all);

        tvStatTotal.setText(String.valueOf(all.size()));

        int misleadingCount = 0;
        int sumConfidence = 0;
        for (VerificationReport r : all) {
            if (r.getVerdict() == VerificationReport.Verdict.MISLEADING || r.getVerdict() == VerificationReport.Verdict.FALSE) {
                misleadingCount++;
            }
            sumConfidence += r.getConfidenceScore();
        }

        tvStatMisleading.setText(String.valueOf(misleadingCount));
        int avg = all.isEmpty() ? 0 : (sumConfidence / all.size());
        tvStatVerified.setText(avg + "%");
    }

    private void navigateToTab(int navId) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateToTab(navId);
        }
    }
}
