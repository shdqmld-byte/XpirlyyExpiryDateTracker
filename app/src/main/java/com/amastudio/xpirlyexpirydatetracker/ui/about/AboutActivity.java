package com.amastudio.xpirlyexpirydatetracker.ui.about;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.amastudio.xpirlyexpirydatetracker.R;
import com.amastudio.xpirlyexpirydatetracker.databinding.ActivityAboutBinding;

public class AboutActivity extends AppCompatActivity {

    private ActivityAboutBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        setupAppInfo();
        setupClickListeners();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("About");
        }

        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupAppInfo() {
        // App version
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            String version = pInfo.versionName;
            binding.textVersion.setText("Version " + version);
        } catch (PackageManager.NameNotFoundException e) {
            binding.textVersion.setText("Version 1.0.0");
        }

        // App description
        binding.textAppName.setText(R.string.app_name);
        binding.textDescription.setText("Track expiry dates and never waste food again!\n\nXpirly helps you manage product expiration dates with smart reminders, beautiful UI, and powerful features.");
    }

    private void setupClickListeners() {
        // Developer info
        binding.cardDeveloper.setOnClickListener(v -> {
            Toast.makeText(this, "Developed by AMA Studio", Toast.LENGTH_SHORT).show();
        });

        // Rate app
        binding.cardRate.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=" + getPackageName())));
            } catch (android.content.ActivityNotFoundException e) {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
            }
        });

        // Share app
        binding.cardShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Xpirly - Expiry Date Tracker");
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    "Check out Xpirly! Never waste food again with smart expiry tracking.\n\nhttps://play.google.com/store/apps/details?id=" + getPackageName());
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });

        // Privacy Policy
        binding.cardPrivacy.setOnClickListener(v -> {
            Toast.makeText(this, "Privacy Policy coming soon", Toast.LENGTH_SHORT).show();
        });

        // Terms of Service
        binding.cardTerms.setOnClickListener(v -> {
            Toast.makeText(this, "Terms of Service coming soon", Toast.LENGTH_SHORT).show();
        });

        // GitHub
        binding.cardGithub.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/amastudio"));
            startActivity(browserIntent);
        });

        // Email feedback
        binding.cardFeedback.setOnClickListener(v -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:"));
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"amastudio@example.com"});
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Xpirly Feedback");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Hi Xpirly Team,\n\n");

            try {
                startActivity(Intent.createChooser(emailIntent, "Send feedback via"));
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(this, "No email app installed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}