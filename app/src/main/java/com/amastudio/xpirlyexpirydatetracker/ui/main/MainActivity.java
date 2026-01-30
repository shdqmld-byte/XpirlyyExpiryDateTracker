package com.amastudio.xpirlyexpirydatetracker.ui.main;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.amastudio.xpirlyexpirydatetracker.R;
import com.amastudio.xpirlyexpirydatetracker.databinding.ActivityMainBinding;
import com.amastudio.xpirlyexpirydatetracker.ui.fragment.ActiveItemsFragment;
import com.amastudio.xpirlyexpirydatetracker.ui.fragment.ArchiveFragment;
import com.amastudio.xpirlyexpirydatetracker.ui.fragment.SettingsFragment;
import com.amastudio.xpirlyexpirydatetracker.utils.LocaleHelper;

public class MainActivity extends AppCompatActivity {
    
    private ActivityMainBinding binding;
    
    @Override
    protected void attachBaseContext(Context newBase) {
        // Apply saved locale before activity is created
        super.attachBaseContext(LocaleHelper.setLocale(newBase));
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Request notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        1001
                );
            }
        }
        
        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(new ActiveItemsFragment());
        }
        
        // Setup bottom navigation
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            
            int itemId = item.getItemId();
            if (itemId == R.id.nav_active) {
                selectedFragment = new ActiveItemsFragment();
            } else if (itemId == R.id.nav_archive) {
                selectedFragment = new ArchiveFragment();
            } else if (itemId == R.id.nav_settings) {
                selectedFragment = new SettingsFragment();
            }
            
            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            
            return false;
        });
    }
    
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit();
    }
}
