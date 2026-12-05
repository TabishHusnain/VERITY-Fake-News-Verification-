package com.verity.verity.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.verity.verity.R;
import com.verity.verity.models.MediaLesson;

import java.util.ArrayList;
import java.util.List;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {

    public interface OnLessonClickListener {
        void onLessonClick(MediaLesson lesson);
    }

    private final Context context;
    private final List<MediaLesson> lessons = new ArrayList<>();
    private final OnLessonClickListener listener;

    public LessonAdapter(Context context, OnLessonClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setLessons(List<MediaLesson> newLessons) {
        lessons.clear();
        if (newLessons != null) {
            lessons.addAll(newLessons);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_lesson_card, parent, false);
        return new LessonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        MediaLesson lesson = lessons.get(position);

        holder.tvCategory.setText(lesson.getCategory());
        holder.tvDuration.setText(lesson.getDuration());
        holder.tvLessonTitle.setText(lesson.getTitle());
        holder.tvLessonSubtitle.setText(lesson.getSubtitle());

        holder.btnReadLesson.setOnClickListener(v -> {
            if (listener != null) listener.onLessonClick(lesson);
        });
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onLessonClick(lesson);
        });
    }

    @Override
    public int getItemCount() {
        return lessons.size();
    }

    static class LessonViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvDuration, tvLessonTitle, tvLessonSubtitle;
        Button btnReadLesson;

        public LessonViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvLessonTitle = itemView.findViewById(R.id.tvLessonTitle);
            tvLessonSubtitle = itemView.findViewById(R.id.tvLessonSubtitle);
            btnReadLesson = itemView.findViewById(R.id.btnReadLesson);
        }
    }
}
