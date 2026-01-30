package com.amastudio.xpirlyexpirydatetracker.ui.splash;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.amastudio.xpirlyexpirydatetracker.databinding.ActivitySplashBinding;
import com.amastudio.xpirlyexpirydatetracker.ui.main.MainActivity;
import com.amastudio.xpirlyexpirydatetracker.ui.onboarding.OnboardingActivity;

public class SplashActivity extends AppCompatActivity {
    private ActivitySplashBinding binding;
    private static final int SPLASH_DURATION = 1500; // 1.5 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            boolean isFirstLaunch = prefs.getBoolean("first_launch", true);

            Intent intent;
            if (isFirstLaunch) {
                intent = new Intent(SplashActivity.this, OnboardingActivity.class);
                prefs.edit().putBoolean("first_launch", false).apply();
            } else {
                intent = new Intent(SplashActivity.this, MainActivity.class);
            }

            startActivity(intent);
            finish();
        }, SPLASH_DURATION);
    }
}