package com.verity.verity.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.verity.verity.R;
import com.verity.verity.models.EvidenceSource;

import java.util.ArrayList;
import java.util.List;

public class SourceAdapter extends RecyclerView.Adapter<SourceAdapter.SourceViewHolder> {

    private final Context context;
    private final List<EvidenceSource> sources = new ArrayList<>();

    public SourceAdapter(Context context) {
        this.context = context;
    }

    public void setSources(List<EvidenceSource> newSources) {
        sources.clear();
        if (newSources != null) {
            sources.addAll(newSources);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SourceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_evidence_source, parent, false);
        return new SourceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SourceViewHolder holder, int position) {
        EvidenceSource src = sources.get(position);

        holder.tvPublisher.setText(src.getPublisher());
        holder.tvSourceTitle.setText(src.getTitle());
        holder.tvSourceSummary.setText(src.getSummary());
        holder.tvSourceUrl.setText(src.getUrl());

        holder.tvStanceBadge.setText(src.getStance().name());
        if (src.getStance() == EvidenceSource.Stance.SUPPORTS) {
            holder.tvStanceBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_verdict_verified));
            holder.tvStanceBadge.setTextColor(ContextCompat.getColor(context, R.color.verdict_verified));
        } else if (src.getStance() == EvidenceSource.Stance.CONTRADICTS) {
            holder.tvStanceBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_verdict_false));
            holder.tvStanceBadge.setTextColor(ContextCompat.getColor(context, R.color.verdict_false));
        } else {
            holder.tvStanceBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_verdict_unverified));
            holder.tvStanceBadge.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        }

        holder.tvSourceUrl.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(src.getUrl()));
                context.startActivity(intent);
            } catch (Exception ignored) {}
        });
    }

    @Override
    public int getItemCount() {
        return sources.size();
    }

    static class SourceViewHolder extends RecyclerView.ViewHolder {
        TextView tvPublisher, tvStanceBadge, tvSourceTitle, tvSourceSummary, tvSourceUrl;

        public SourceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPublisher = itemView.findViewById(R.id.tvPublisher);
            tvStanceBadge = itemView.findViewById(R.id.tvStanceBadge);
            tvSourceTitle = itemView.findViewById(R.id.tvSourceTitle);
            tvSourceSummary = itemView.findViewById(R.id.tvSourceSummary);
            tvSourceUrl = itemView.findViewById(R.id.tvSourceUrl);
        }
    }
}
