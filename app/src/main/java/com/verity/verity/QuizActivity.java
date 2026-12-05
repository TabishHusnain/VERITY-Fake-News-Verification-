package com.verity.verity;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.verity.verity.models.QuizQuestion;
import com.verity.verity.repositories.LearningRepository;

import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private List<QuizQuestion> questions;
    private int currentIndex = 0;
    private int score = 0;

    private TextView tvQuizTitleHeader, tvQuestionTopic, tvQuestionText, tvQuizExplanation;
    private Button[] btnOptions = new Button[4];
    private Button btnNextQuestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        findViewById(R.id.btnBackQuiz).setOnClickListener(v -> finish());

        tvQuizTitleHeader = findViewById(R.id.tvQuizTitleHeader);
        tvQuestionTopic = findViewById(R.id.tvQuestionTopic);
        tvQuestionText = findViewById(R.id.tvQuestionText);
        tvQuizExplanation = findViewById(R.id.tvQuizExplanation);
        btnNextQuestion = findViewById(R.id.btnNextQuestion);

        btnOptions[0] = findViewById(R.id.btnOpt0);
        btnOptions[1] = findViewById(R.id.btnOpt1);
        btnOptions[2] = findViewById(R.id.btnOpt2);
        btnOptions[3] = findViewById(R.id.btnOpt3);

        LearningRepository repository = new LearningRepository();
        questions = repository.getQuizQuestions();

        displayQuestion(currentIndex);

        btnNextQuestion.setOnClickListener(v -> {
            currentIndex++;
            if (currentIndex < questions.size()) {
                displayQuestion(currentIndex);
            } else {
                showQuizResults();
            }
        });
    }

    private void displayQuestion(int index) {
        QuizQuestion q = questions.get(index);

        tvQuizTitleHeader.setText("Media Literacy Quiz (" + (index + 1) + "/" + questions.size() + ")");
        tvQuestionTopic.setText(q.getTopic());
        tvQuestionText.setText(q.getQuestion());

        tvQuizExplanation.setVisibility(View.GONE);
        btnNextQuestion.setVisibility(View.GONE);

        List<String> opts = q.getOptions();
        for (int i = 0; i < 4; i++) {
            btnOptions[i].setText(opts.get(i));
            btnOptions[i].setEnabled(true);
            int optIdx = i;
            btnOptions[i].setOnClickListener(v -> handleOptionSelection(optIdx));
        }
    }

    private void handleOptionSelection(int selectedIndex) {
        QuizQuestion q = questions.get(currentIndex);

        for (Button b : btnOptions) {
            b.setEnabled(false);
        }

        if (selectedIndex == q.getCorrectIndex()) {
            score++;
            tvQuizExplanation.setText("Correct! " + q.getExplanation());
        } else {
            tvQuizExplanation.setText("Incorrect. " + q.getExplanation());
        }

        tvQuizExplanation.setVisibility(View.VISIBLE);
        btnNextQuestion.setVisibility(View.VISIBLE);
    }

    private void showQuizResults() {
        int percent = (int) (((float) score / questions.size()) * 100);

        SharedPreferences prefs = getSharedPreferences("verity_quiz_pref", Context.MODE_PRIVATE);
        int currentHigh = prefs.getInt("key_quiz_high_score", 0);
        if (percent > currentHigh) {
            prefs.edit().putInt("key_quiz_high_score", percent).apply();
        }

        new AlertDialog.Builder(this)
                .setTitle("Quiz Complete! 🎯")
                .setMessage("Your Score: " + score + " / " + questions.size() + " (" + percent + "%)\n\nGreat job strengthening your source checking and media literacy habits!")
                .setPositiveButton("Finish", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }
}
