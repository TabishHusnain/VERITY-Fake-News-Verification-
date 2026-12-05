package com.verity.verity;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.verity.verity.adapters.SourceAdapter;
import com.verity.verity.engine.VerificationEngine;
import com.verity.verity.models.VerificationReport;
import com.verity.verity.services.PdfExportService;

import java.io.File;

public class ReportDetailActivity extends AppCompatActivity {

    private VerificationReport report;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_detail);

        report = (VerificationReport) getIntent().getSerializableExtra("report_extra");
        if (report == null) {
            Toast.makeText(this, "Report data not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        TextView tvVerdictTitle = findViewById(R.id.tvVerdictTitle);
        TextView tvConfidencePercent = findViewById(R.id.tvConfidencePercent);
        TextView tvCategoryBadge = findViewById(R.id.tvCategoryBadge);
        TextView tvReportIdDate = findViewById(R.id.tvReportIdDate);
        View cardVerdict = findViewById(R.id.cardVerdict);

        TextView tvOriginalClaim = findViewById(R.id.tvOriginalClaim);
        TextView tvExplanation = findViewById(R.id.tvExplanation);

        RecyclerView rvSupporting = findViewById(R.id.rvSupporting);
        RecyclerView rvContradicting = findViewById(R.id.rvContradicting);

        View tvHeaderSupporting = findViewById(R.id.tvHeaderSupporting);
        View tvHeaderContradicting = findViewById(R.id.tvHeaderContradicting);

        TextView tvCaveatsList = findViewById(R.id.tvCaveatsList);
        View tvHeaderCaveats = findViewById(R.id.tvHeaderCaveats);

        tvVerdictTitle.setText(report.getVerdict().name().replace("_", " "));
        tvConfidencePercent.setText(report.getConfidenceScore() + "% Strength");
        tvCategoryBadge.setText(report.getCategory() != null ? report.getCategory() : "General Claim");

        String dateStr = DateFormat.format("yyyy-MM-dd HH:mm", report.getVerificationDate()).toString();
        tvReportIdDate.setText("ID: " + report.getId() + " • " + dateStr);

        setVerdictCardStyle(cardVerdict, tvVerdictTitle, report.getVerdict());

        tvOriginalClaim.setText(report.getOriginalClaim());
        tvExplanation.setText(report.getExplanation());

        // Supporting Sources
        if (report.getSupportingSources() != null && !report.getSupportingSources().isEmpty()) {
            rvSupporting.setLayoutManager(new LinearLayoutManager(this));
            SourceAdapter supAdapter = new SourceAdapter(this);
            supAdapter.setSources(report.getSupportingSources());
            rvSupporting.setAdapter(supAdapter);
            rvSupporting.setVisibility(View.VISIBLE);
            tvHeaderSupporting.setVisibility(View.VISIBLE);
        } else {
            rvSupporting.setVisibility(View.GONE);
            tvHeaderSupporting.setVisibility(View.GONE);
        }

        // Contradicting Sources
        if (report.getContradictingSources() != null && !report.getContradictingSources().isEmpty()) {
            rvContradicting.setLayoutManager(new LinearLayoutManager(this));
            SourceAdapter conAdapter = new SourceAdapter(this);
            conAdapter.setSources(report.getContradictingSources());
            rvContradicting.setAdapter(conAdapter);
            rvContradicting.setVisibility(View.VISIBLE);
            tvHeaderContradicting.setVisibility(View.VISIBLE);
        } else {
            rvContradicting.setVisibility(View.GONE);
            tvHeaderContradicting.setVisibility(View.GONE);
        }

        // Caveats
        if (report.getContextCaveats() != null && !report.getContextCaveats().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String c : report.getContextCaveats()) {
                sb.append("• ").append(c).append("\n\n");
            }
            tvCaveatsList.setText(sb.toString().trim());
            tvCaveatsList.setVisibility(View.VISIBLE);
            tvHeaderCaveats.setVisibility(View.VISIBLE);
        } else {
            tvCaveatsList.setVisibility(View.GONE);
            tvHeaderCaveats.setVisibility(View.GONE);
        }

        // Copy Text action
        findViewById(R.id.btnCopy).setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("VERITY Report", "VERITY Fact Check Report #" + report.getId() + "\nClaim: " + report.getOriginalClaim() + "\nVerdict: " + report.getVerdict().name() + " (" + report.getConfidenceScore() + "%)\nAnalysis: " + report.getExplanation());
            if (clipboard != null) {
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Report summary copied to clipboard!", Toast.LENGTH_SHORT).show();
            }
        });

        // Share action
        findViewById(R.id.btnShare).setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "VERITY Fact Check Report");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "VERITY Fact-Check Report #" + report.getId() + "\nClaim: " + report.getOriginalClaim() + "\nVerdict: " + report.getVerdict().name() + " (" + report.getConfidenceScore() + "%)\nAnalysis: " + report.getExplanation());
            startActivity(Intent.createChooser(shareIntent, "Share Report"));
        });

        // PDF Export action
        findViewById(R.id.btnExportPdf).setOnClickListener(v -> {
            Toast.makeText(this, "Generating PDF document...", Toast.LENGTH_SHORT).show();
            PdfExportService.exportReportToPdf(this, report, new PdfExportService.PdfExportCallback() {
                @Override
                public void onSuccess(File pdfFile) {
                    runOnUiThread(() -> Toast.makeText(ReportDetailActivity.this, "PDF saved: " + pdfFile.getName(), Toast.LENGTH_LONG).show());
                }

                @Override
                public void onFailure(Exception e) {
                    runOnUiThread(() -> Toast.makeText(ReportDetailActivity.this, "PDF export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            });
        });

        // Grounded Assistant Action
        findViewById(R.id.btnAskAssistant).setOnClickListener(v -> showGroundedAssistantDialog());
    }

    private void setVerdictCardStyle(View card, TextView title, VerificationReport.Verdict verdict) {
        switch (verdict) {
            case VERIFIED:
                card.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_verdict_verified));
                title.setTextColor(ContextCompat.getColor(this, R.color.verdict_verified));
                break;
            case MOSTLY_TRUE:
                card.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_verdict_verified));
                title.setTextColor(ContextCompat.getColor(this, R.color.verdict_mostly_true));
                break;
            case MISLEADING:
                card.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_verdict_misleading));
                title.setTextColor(ContextCompat.getColor(this, R.color.verdict_misleading));
                break;
            case FALSE:
                card.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_verdict_false));
                title.setTextColor(ContextCompat.getColor(this, R.color.verdict_false));
                break;
            case OPINION:
                card.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_verdict_unverified));
                title.setTextColor(ContextCompat.getColor(this, R.color.verdict_opinion));
                break;
            default:
                card.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_verdict_unverified));
                title.setTextColor(ContextCompat.getColor(this, R.color.verdict_unverified));
                break;
        }
    }

    private void showGroundedAssistantDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_grounded_qa);

        EditText etQuestion = dialog.findViewById(R.id.etQuestion);
        TextView tvAnswer = dialog.findViewById(R.id.tvAssistantAnswer);

        dialog.findViewById(R.id.btnSubmitQuestion).setOnClickListener(v -> {
            String q = etQuestion.getText().toString().trim();
            if (q.isEmpty()) return;

            String answer = VerificationEngine.answerGroundedQuestion(report, q);
            tvAnswer.setText(answer);
            tvAnswer.setVisibility(View.VISIBLE);
        });

        dialog.show();
    }
}
