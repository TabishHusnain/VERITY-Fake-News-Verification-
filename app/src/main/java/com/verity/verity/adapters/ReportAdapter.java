package com.verity.verity.adapters;

import android.content.Context;
import android.graphics.Color;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.verity.verity.R;
import com.verity.verity.models.VerificationReport;

import java.util.ArrayList;
import java.util.List;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    public interface OnReportClickListener {
        void onReportClick(VerificationReport report);
        void onSaveClick(VerificationReport report);
    }

    private final Context context;
    private final List<VerificationReport> reports = new ArrayList<>();
    private final OnReportClickListener listener;

    public ReportAdapter(Context context, OnReportClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setReports(List<VerificationReport> newReports) {
        reports.clear();
        if (newReports != null) {
            reports.addAll(newReports);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report_card, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        VerificationReport report = reports.get(position);

        holder.tvClaimText.setText(report.getOriginalClaim());
        holder.tvExplanationSnippet.setText(report.getExplanation());
        holder.tvConfidence.setText("Confidence: " + report.getConfidenceScore() + "%");

        CharSequence timeAgo = DateUtils.getRelativeTimeSpanString(
                report.getVerificationDate(),
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
        );
        holder.tvDate.setText(timeAgo);

        // Verdict Badge Styling
        holder.tvVerdictBadge.setText(report.getVerdict().name().replace("_", " "));
        setVerdictBadgeStyle(holder.tvVerdictBadge, report.getVerdict());

        holder.btnSave.setImageResource(report.isSaved() ? R.drawable.ic_check_circle : R.drawable.ic_history);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onReportClick(report);
        });

        holder.btnSave.setOnClickListener(v -> {
            if (listener != null) listener.onSaveClick(report);
        });
    }

    @Override
    public int getItemCount() {
        return reports.size();
    }

    private void setVerdictBadgeStyle(TextView tvBadge, VerificationReport.Verdict verdict) {
        switch (verdict) {
            case VERIFIED:
                tvBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_verdict_verified));
                tvBadge.setTextColor(ContextCompat.getColor(context, R.color.verdict_verified));
                break;
            case MOSTLY_TRUE:
                tvBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_verdict_verified));
                tvBadge.setTextColor(ContextCompat.getColor(context, R.color.verdict_mostly_true));
                break;
            case MISLEADING:
                tvBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_verdict_misleading));
                tvBadge.setTextColor(ContextCompat.getColor(context, R.color.verdict_misleading));
                break;
            case FALSE:
                tvBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_verdict_false));
                tvBadge.setTextColor(ContextCompat.getColor(context, R.color.verdict_false));
                break;
            case OPINION:
                tvBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_verdict_unverified));
                tvBadge.setTextColor(ContextCompat.getColor(context, R.color.verdict_opinion));
                break;
            default:
                tvBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_verdict_unverified));
                tvBadge.setTextColor(ContextCompat.getColor(context, R.color.verdict_unverified));
                break;
        }
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tvVerdictBadge, tvDate, tvClaimText, tvExplanationSnippet, tvConfidence;
        ImageView btnSave;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVerdictBadge = itemView.findViewById(R.id.tvVerdictBadge);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvClaimText = itemView.findViewById(R.id.tvClaimText);
            tvExplanationSnippet = itemView.findViewById(R.id.tvExplanationSnippet);
            tvConfidence = itemView.findViewById(R.id.tvConfidence);
            btnSave = itemView.findViewById(R.id.btnSave);
        }
    }
}
