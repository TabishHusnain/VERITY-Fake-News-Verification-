package com.verity.verity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.verity.verity.adapters.OnboardingAdapter;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        ViewPager2 viewPager = findViewById(R.id.viewPagerOnboarding);
        Button btnGetStarted = findViewById(R.id.btnGetStarted);
        TextView btnSkip = findViewById(R.id.btnSkip);

        List<OnboardingAdapter.SlideItem> slides = new ArrayList<>();
        slides.add(new OnboardingAdapter.SlideItem(
                "Examine Claims with Evidence",
                "VERITY guides you through transparent evidence review. Discover what is known, what is uncertain, and why.",
                R.drawable.verity_logo
        ));
        slides.add(new OnboardingAdapter.SlideItem(
                "Extract Claims via OCR",
                "Take a photo or upload a screenshot. Our Google ML Kit text recognition extracts claim statements instantly.",
                R.drawable.ic_camera
        ));
        slides.add(new OnboardingAdapter.SlideItem(
                "Master Media Literacy",
                "Build critical thinking habits through interactive lessons, source checking guides, and quizzes.",
                R.drawable.ic_learn
        ));

        OnboardingAdapter adapter = new OnboardingAdapter(this, slides);
        viewPager.setAdapter(adapter);

        btnGetStarted.setOnClickListener(v -> {
            if (viewPager.getCurrentItem() < slides.size() - 1) {
                viewPager.setCurrentItem(viewPager.getCurrentItem() + 1);
            } else {
                navigateToLogin();
            }
        });

        btnSkip.setOnClickListener(v -> navigateToLogin());
    }

    private void navigateToLogin() {
        startActivity(new Intent(OnboardingActivity.this, LoginActivity.class));
        finish();
    }
}
