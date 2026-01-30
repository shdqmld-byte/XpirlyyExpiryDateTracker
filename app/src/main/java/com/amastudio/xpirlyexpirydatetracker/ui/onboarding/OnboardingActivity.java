package com.amastudio.xpirlyexpirydatetracker.ui.onboarding;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.amastudio.xpirlyexpirydatetracker.R;
import com.amastudio.xpirlyexpirydatetracker.databinding.ActivityOnboardingBinding;
import com.amastudio.xpirlyexpirydatetracker.ui.main.MainActivity;
import com.google.android.material.tabs.TabLayoutMediator;

public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding binding;
    private OnboardingAdapter adapter;

    private static final String PREF_NAME = "app_prefs";
    private static final String KEY_ONBOARDING_COMPLETED = "onboarding_completed";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if onboarding already completed
        if (isOnboardingCompleted(this)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupViewPager();
        setupButtons();
        setupIndicator();
    }

    private void setupViewPager() {
        adapter = new OnboardingAdapter();
        binding.viewPager.setAdapter(adapter);

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateUI(position);
            }
        });
    }

    private void setupButtons() {
        binding.btnSkip.setOnClickListener(v -> finishOnboarding());

        binding.btnNext.setOnClickListener(v -> {
            int currentPage = binding.viewPager.getCurrentItem();
            if (currentPage < adapter.getItemCount() - 1) {
                binding.viewPager.setCurrentItem(currentPage + 1);
            } else {
                finishOnboarding();
            }
        });
    }

    private void setupIndicator() {
        // Use TabLayoutMediator for ViewPager2
        new TabLayoutMediator(binding.indicator, binding.viewPager,
                (tab, position) -> {
                    // TabLayoutMediator automatically creates tabs
                }
        ).attach();
    }

    private void updateUI(int position) {
        boolean isLastPage = position == adapter.getItemCount() - 1;

        binding.btnSkip.setVisibility(isLastPage ? View.GONE : View.VISIBLE);
        binding.btnNext.setText(isLastPage ? R.string.onboarding_start : R.string.onboarding_next);
    }

    private void finishOnboarding() {
        // Mark onboarding as completed
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, true).apply();

        // Go to main activity
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    public static boolean isOnboardingCompleted(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false);
    }
}