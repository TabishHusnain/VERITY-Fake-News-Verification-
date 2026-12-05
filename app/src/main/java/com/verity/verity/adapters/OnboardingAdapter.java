package com.verity.verity.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.verity.verity.R;

import java.util.List;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.SlideViewHolder> {

    public static class SlideItem {
        public String title;
        public String description;
        public int iconRes;

        public SlideItem(String title, String description, int iconRes) {
            this.title = title;
            this.description = description;
            this.iconRes = iconRes;
        }
    }

    private final Context context;
    private final List<SlideItem> slides;

    public OnboardingAdapter(Context context, List<SlideItem> slides) {
        this.context = context;
        this.slides = slides;
    }

    @NonNull
    @Override
    public SlideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_onboarding_slide, parent, false);
        return new SlideViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SlideViewHolder holder, int position) {
        SlideItem item = slides.get(position);
        holder.tvSlideTitle.setText(item.title);
        holder.tvSlideDesc.setText(item.description);
        holder.imgSlideIcon.setImageResource(item.iconRes);
    }

    @Override
    public int getItemCount() {
        return slides != null ? slides.size() : 0;
    }

    static class SlideViewHolder extends RecyclerView.ViewHolder {
        ImageView imgSlideIcon;
        TextView tvSlideTitle, tvSlideDesc;

        public SlideViewHolder(@NonNull View itemView) {
            super(itemView);
            imgSlideIcon = itemView.findViewById(R.id.imgSlideIcon);
            tvSlideTitle = itemView.findViewById(R.id.tvSlideTitle);
            tvSlideDesc = itemView.findViewById(R.id.tvSlideDesc);
        }
    }
}
