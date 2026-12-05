package com.verity.verity.ui;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.verity.verity.R;
import com.verity.verity.ReportDetailActivity;
import com.verity.verity.engine.VerificationEngine;
import com.verity.verity.models.VerificationReport;
import com.verity.verity.repositories.ReportRepository;
import com.verity.verity.services.OcrService;

public class VerifyFragment extends Fragment {

    private enum Mode { TEXT, URL, OCR }
    private Mode currentMode = Mode.TEXT;

    private TextView tabText, tabUrl, tabOcr;
    private View layoutTextSection, layoutUrlSection, layoutOcrSection;
    private EditText etClaimInput, etUrlInput;
    private View layoutProgressOverlay;
    private ProgressBar progressBar;
    private TextView tvProgressMessage, tvProgressPercent;

    private OcrService ocrService;
    private VerificationEngine verificationEngine;
    private ReportRepository reportRepository;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        runOcrOnUri(imageUri);
                    }
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_verify, container, false);

        ocrService = new OcrService();
        verificationEngine = new VerificationEngine();
        reportRepository = new ReportRepository(requireContext());

        tabText = view.findViewById(R.id.tabText);
        tabUrl = view.findViewById(R.id.tabUrl);
        tabOcr = view.findViewById(R.id.tabOcr);

        layoutTextSection = view.findViewById(R.id.layoutTextSection);
        layoutUrlSection = view.findViewById(R.id.layoutUrlSection);
        layoutOcrSection = view.findViewById(R.id.layoutOcrSection);

        etClaimInput = view.findViewById(R.id.etClaimInput);
        etUrlInput = view.findViewById(R.id.etUrlInput);

        layoutProgressOverlay = view.findViewById(R.id.layoutProgressOverlay);
        progressBar = view.findViewById(R.id.progressBar);
        tvProgressMessage = view.findViewById(R.id.tvProgressMessage);
        tvProgressPercent = view.findViewById(R.id.tvProgressPercent);

        tabText.setOnClickListener(v -> switchMode(Mode.TEXT));
        tabUrl.setOnClickListener(v -> switchMode(Mode.URL));
        tabOcr.setOnClickListener(v -> switchMode(Mode.OCR));

        view.findViewById(R.id.chipSample1).setOnClickListener(v -> etClaimInput.setText("5G cellular towers release radio radiation that causes COVID-19 transmission."));
        view.findViewById(R.id.chipSample2).setOnClickListener(v -> etClaimInput.setText("NASA staged and faked the Apollo 11 moon landing in a movie studio."));
        view.findViewById(R.id.chipSample3).setOnClickListener(v -> etClaimInput.setText("Drinking 3 cups of coffee daily lowers overall mortality risk."));

        view.findViewById(R.id.btnPickImage).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        view.findViewById(R.id.btnVerifyNow).setOnClickListener(v -> startVerificationProcess());

        return view;
    }

    private void switchMode(Mode mode) {
        currentMode = mode;
        tabText.setBackground(ContextCompat.getDrawable(requireContext(), mode == Mode.TEXT ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected));
        tabText.setTextColor(ContextCompat.getColor(requireContext(), mode == Mode.TEXT ? R.color.white : R.color.text_secondary));

        tabUrl.setBackground(ContextCompat.getDrawable(requireContext(), mode == Mode.URL ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected));
        tabUrl.setTextColor(ContextCompat.getColor(requireContext(), mode == Mode.URL ? R.color.white : R.color.text_secondary));

        tabOcr.setBackground(ContextCompat.getDrawable(requireContext(), mode == Mode.OCR ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected));
        tabOcr.setTextColor(ContextCompat.getColor(requireContext(), mode == Mode.OCR ? R.color.white : R.color.text_secondary));

        layoutTextSection.setVisibility(mode == Mode.TEXT ? View.VISIBLE : View.GONE);
        layoutUrlSection.setVisibility(mode == Mode.URL ? View.VISIBLE : View.GONE);
        layoutOcrSection.setVisibility(mode == Mode.OCR ? View.VISIBLE : View.GONE);
    }

    private void runOcrOnUri(Uri uri) {
        Toast.makeText(requireContext(), "Processing image with ML Kit OCR...", Toast.LENGTH_SHORT).show();
        ocrService.processImage(requireContext(), uri, new OcrService.OcrCallback() {
            @Override
            public void onSuccess(String extractedText) {
                new OcrReviewDialog(requireContext(), extractedText, editedText -> {
                    switchMode(Mode.TEXT);
                    etClaimInput.setText(editedText);
                }).show();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(requireContext(), "OCR processing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void startVerificationProcess() {
        String claimToVerify = "";
        String inputTypeStr = "TEXT";

        if (currentMode == Mode.TEXT) {
            claimToVerify = etClaimInput.getText().toString().trim();
            inputTypeStr = "TEXT";
        } else if (currentMode == Mode.URL) {
            claimToVerify = etUrlInput.getText().toString().trim();
            inputTypeStr = "URL";
            if (!claimToVerify.startsWith("http://") && !claimToVerify.startsWith("https://")) {
                Toast.makeText(requireContext(), "Please enter a valid URL starting with http:// or https://", Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            claimToVerify = etClaimInput.getText().toString().trim();
            inputTypeStr = "IMAGE_OCR";
        }

        if (claimToVerify.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter or extract a claim to verify.", Toast.LENGTH_SHORT).show();
            return;
        }

        layoutProgressOverlay.setVisibility(View.VISIBLE);

        final String finalInputType = inputTypeStr;
        verificationEngine.analyzeClaim(claimToVerify, finalInputType, new VerificationEngine.VerificationCallback() {
            @Override
            public void onProgress(String stageMessage, int percent) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        tvProgressMessage.setText(stageMessage);
                        tvProgressPercent.setText(percent + "%");
                        progressBar.setProgress(percent);
                    });
                }
            }

            @Override
            public void onCompleted(VerificationReport report) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        layoutProgressOverlay.setVisibility(View.GONE);
                        reportRepository.saveReport(report);

                        Intent intent = new Intent(requireContext(), ReportDetailActivity.class);
                        intent.putExtra("report_extra", report);
                        startActivity(intent);
                    });
                }
            }
        });
    }
}
