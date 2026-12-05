package com.verity.verity;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.verity.verity.models.VerificationReport;

public class CompareActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compare);

        VerificationReport reportA = (VerificationReport) getIntent().getSerializableExtra("report_a");
        VerificationReport reportB = (VerificationReport) getIntent().getSerializableExtra("report_b");

        if (reportA == null || reportB == null) {
            Toast.makeText(this, "Select 2 reports to compare.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        findViewById(R.id.btnBackCompare).setOnClickListener(v -> finish());

        TextView tvClaimA = findViewById(R.id.tvClaimA);
        TextView tvVerdictA = findViewById(R.id.tvVerdictA);
        TextView tvExplanationA = findViewById(R.id.tvExplanationA);

        TextView tvClaimB = findViewById(R.id.tvClaimB);
        TextView tvVerdictB = findViewById(R.id.tvVerdictB);
        TextView tvExplanationB = findViewById(R.id.tvExplanationB);

        tvClaimA.setText(reportA.getOriginalClaim());
        tvVerdictA.setText(reportA.getVerdict().name().replace("_", " ") + " (" + reportA.getConfidenceScore() + "%)");
        tvExplanationA.setText(reportA.getExplanation());

        tvClaimB.setText(reportB.getOriginalClaim());
        tvVerdictB.setText(reportB.getVerdict().name().replace("_", " ") + " (" + reportB.getConfidenceScore() + "%)");
        tvExplanationB.setText(reportB.getExplanation());
    }
}
