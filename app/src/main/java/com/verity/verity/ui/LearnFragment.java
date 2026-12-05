package com.verity.verity.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.verity.verity.QuizActivity;
import com.verity.verity.R;
import com.verity.verity.adapters.LessonAdapter;
import com.verity.verity.models.MediaLesson;
import com.verity.verity.repositories.LearningRepository;

public class LearnFragment extends Fragment {

    private LearningRepository learningRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_learn, container, false);

        learningRepository = new LearningRepository();

        view.findViewById(R.id.btnStartQuiz).setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), QuizActivity.class));
        });

        RecyclerView rvLessons = view.findViewById(R.id.rvLessons);
        rvLessons.setLayoutManager(new LinearLayoutManager(requireContext()));

        LessonAdapter adapter = new LessonAdapter(requireContext(), lesson -> showLessonDetailModal(lesson));
        adapter.setLessons(learningRepository.getLessons());
        rvLessons.setAdapter(adapter);

        return view;
    }

    private void showLessonDetailModal(MediaLesson lesson) {
        StringBuilder sb = new StringBuilder();
        sb.append(lesson.getContent()).append("\n\nKey Takeaways:\n");
        if (lesson.getKeyTakeaways() != null) {
            for (String t : lesson.getKeyTakeaways()) {
                sb.append("• ").append(t).append("\n");
            }
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(lesson.getTitle())
                .setMessage(sb.toString())
                .setPositiveButton("Close", null)
                .show();
    }
}
