package com.student.taskmanager.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.student.taskmanager.R;
import com.student.taskmanager.adapters.OnboardingAdapter;

public class HomeActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private TabLayout tabIndicator;
    private MaterialButton btnGetStarted;
    private MaterialButton btnLogin;
    private View btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        viewPager = findViewById(R.id.viewpager_onboarding);
        tabIndicator = findViewById(R.id.tab_indicator);
        btnGetStarted = findViewById(R.id.btn_get_started);
        btnLogin = findViewById(R.id.btn_login);
        btnNext = findViewById(R.id.btn_next);

        // Setup onboarding pages
        OnboardingAdapter adapter = new OnboardingAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabIndicator, viewPager, (tab, position) -> {}).attach();

        // Page change listener
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                int totalPages = adapter.getItemCount();
                if (position == totalPages - 1) {
                    // Last page
                    btnNext.setVisibility(View.GONE);
                    btnGetStarted.setVisibility(View.VISIBLE);
                    animateFadeIn(btnGetStarted);
                } else {
                    btnNext.setVisibility(View.VISIBLE);
                    btnGetStarted.setVisibility(View.GONE);
                }
            }
        });

        btnNext.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            viewPager.setCurrentItem(current + 1);
        });

        btnGetStarted.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        // Entrance animation for buttons
        animateBottomUp(btnGetStarted, 300);
        animateBottomUp(btnLogin, 400);
    }

    private void animateFadeIn(View view) {
        AlphaAnimation anim = new AlphaAnimation(0f, 1f);
        anim.setDuration(400);
        anim.setFillAfter(true);
        view.startAnimation(anim);
    }

    private void animateBottomUp(View view, long delay) {
        TranslateAnimation translate = new TranslateAnimation(0, 0, 100, 0);
        translate.setDuration(500);
        translate.setStartOffset(delay);

        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(500);
        fade.setStartOffset(delay);

        view.startAnimation(fade);
    }
}
