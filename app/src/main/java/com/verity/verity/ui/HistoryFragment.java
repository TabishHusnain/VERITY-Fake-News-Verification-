package com.verity.verity.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.verity.verity.CompareActivity;
import com.verity.verity.R;
import com.verity.verity.ReportDetailActivity;
import com.verity.verity.adapters.ReportAdapter;
import com.verity.verity.models.VerificationReport;
import com.verity.verity.repositories.ReportRepository;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private ReportRepository reportRepository;
    private ReportAdapter reportAdapter;
    private VerificationReport.Verdict activeFilter = null;
    private boolean savedOnlyFilter = false;
    private String currentQuery = "";

    private TextView filterAll, filterSavedOnly, filterVerified, filterMisleading, filterFalse, tvEmptyState;

    private final List<VerificationReport> selectedForCompare = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        reportRepository = new ReportRepository(requireContext());

        EditText etSearch = view.findViewById(R.id.etSearch);
        filterAll = view.findViewById(R.id.filterAll);
        filterSavedOnly = view.findViewById(R.id.filterSavedOnly);
        filterVerified = view.findViewById(R.id.filterVerified);
        filterMisleading = view.findViewById(R.id.filterMisleading);
        filterFalse = view.findViewById(R.id.filterFalse);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        Button btnCompareMode = view.findViewById(R.id.btnCompareMode);

        RecyclerView rvHistory = view.findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));

        reportAdapter = new ReportAdapter(requireContext(), new ReportAdapter.OnReportClickListener() {
            @Override
            public void onReportClick(VerificationReport report) {
                if (selectedForCompare.contains(report)) {
                    selectedForCompare.remove(report);
                    Toast.makeText(requireContext(), "Deselected for comparison", Toast.LENGTH_SHORT).show();
                } else if (selectedForCompare.size() < 2) {
                    selectedForCompare.add(report);
                    Toast.makeText(requireContext(), "Selected for comparison (" + selectedForCompare.size() + "/2)", Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(requireContext(), ReportDetailActivity.class);
                    intent.putExtra("report_extra", report);
                    startActivity(intent);
                }
            }

            @Override
            public void onSaveClick(VerificationReport report) {
                reportRepository.toggleSaveStatus(report.getId());
                applyFilterAndSearch();
            }
        });

        rvHistory.setAdapter(reportAdapter);

        filterAll.setOnClickListener(v -> setFilter(null, false));
        filterSavedOnly.setOnClickListener(v -> setFilter(null, true));
        filterVerified.setOnClickListener(v -> setFilter(VerificationReport.Verdict.VERIFIED, false));
        filterMisleading.setOnClickListener(v -> setFilter(VerificationReport.Verdict.MISLEADING, false));
        filterFalse.setOnClickListener(v -> setFilter(VerificationReport.Verdict.FALSE, false));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s.toString();
                applyFilterAndSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnCompareMode.setOnClickListener(v -> {
            if (selectedForCompare.size() < 2) {
                Toast.makeText(requireContext(), "Tap 2 claim cards to select them for comparison!", Toast.LENGTH_LONG).show();
            } else {
                Intent intent = new Intent(requireContext(), CompareActivity.class);
                intent.putExtra("report_a", selectedForCompare.get(0));
                intent.putExtra("report_b", selectedForCompare.get(1));
                startActivity(intent);
            }
        });

        applyFilterAndSearch();

        return view;
    }

    private void setFilter(VerificationReport.Verdict verdict, boolean savedOnly) {
        activeFilter = verdict;
        savedOnlyFilter = savedOnly;

        boolean isAll = (verdict == null && !savedOnly);

        filterAll.setBackground(ContextCompat.getDrawable(requireContext(), isAll ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected));
        filterAll.setTextColor(ContextCompat.getColor(requireContext(), isAll ? R.color.white : R.color.text_secondary));

        filterSavedOnly.setBackground(ContextCompat.getDrawable(requireContext(), savedOnly ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected));
        filterSavedOnly.setTextColor(ContextCompat.getColor(requireContext(), savedOnly ? R.color.white : R.color.text_secondary));

        filterVerified.setBackground(ContextCompat.getDrawable(requireContext(), verdict == VerificationReport.Verdict.VERIFIED ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected));
        filterVerified.setTextColor(ContextCompat.getColor(requireContext(), verdict == VerificationReport.Verdict.VERIFIED ? R.color.white : R.color.text_secondary));

        filterMisleading.setBackground(ContextCompat.getDrawable(requireContext(), verdict == VerificationReport.Verdict.MISLEADING ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected));
        filterMisleading.setTextColor(ContextCompat.getColor(requireContext(), verdict == VerificationReport.Verdict.MISLEADING ? R.color.white : R.color.text_secondary));

        filterFalse.setBackground(ContextCompat.getDrawable(requireContext(), verdict == VerificationReport.Verdict.FALSE ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected));
        filterFalse.setTextColor(ContextCompat.getColor(requireContext(), verdict == VerificationReport.Verdict.FALSE ? R.color.white : R.color.text_secondary));

        applyFilterAndSearch();
    }

    private void applyFilterAndSearch() {
        List<VerificationReport> list = reportRepository.searchAndFilter(currentQuery, activeFilter, savedOnlyFilter);
        reportAdapter.setReports(list);
        tvEmptyState.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
