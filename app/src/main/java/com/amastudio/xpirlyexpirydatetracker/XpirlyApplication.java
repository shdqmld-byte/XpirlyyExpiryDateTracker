package com.amastudio.xpirlyexpirydatetracker;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.amastudio.xpirlyexpirydatetracker.utils.LocaleHelper;
import com.amastudio.xpirlyexpirydatetracker.utils.NotificationHelper;
import com.amastudio.xpirlyexpirydatetracker.utils.ThemeHelper;
import com.amastudio.xpirlyexpirydatetracker.worker.AutoArchiveWorker;
import com.amastudio.xpirlyexpirydatetracker.worker.NotificationWorker;

import java.util.concurrent.TimeUnit;

public class XpirlyApplication extends Application {

    private static final String TAG = "XpirlyApplication";
    private static final String PREF_NAME = "app_prefs";
    private static final String KEY_TESTING_MODE = "notification_testing_mode";

    // Testing mode: 15 minutes for quick testing
    // Production mode: 24 hours (1 day)
    private static final boolean TESTING_MODE = false; // Set to TRUE for testing, FALSE for production

    @Override
    public void onCreate() {
        super.onCreate();

        Log.d(TAG, "Application starting...");

        // Apply saved theme
        ThemeHelper.applyTheme(this);
        Log.d(TAG, "Theme applied: " + ThemeHelper.getThemeName(this));

        // Apply saved locale
        LocaleHelper.setLocale(this);
        Log.d(TAG, "Locale applied: " + LocaleHelper.getLanguageName(this));

        // Create notification channel
        NotificationHelper.createNotificationChannel(this);
        Log.d(TAG, "Notification channel created");

        // Schedule background workers
        scheduleNotificationWorkers();
        scheduleAutoArchiveWorker();

        Log.d(TAG, "Application initialized successfully");
    }

    /**
     * Schedule notification workers based on frequency setting
     * User can choose: 1x, 2x, or 3x per day
     */
    private void scheduleNotificationWorkers() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int frequency = prefs.getInt("notification_frequency", 1); // Default: 1x per day

        // Cancel all existing notification workers first
        WorkManager.getInstance(this).cancelUniqueWork("notification_worker_1");
        WorkManager.getInstance(this).cancelUniqueWork("notification_worker_2");
        WorkManager.getInstance(this).cancelUniqueWork("notification_worker_3");

        // Create constraints
        Constraints constraints = new Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build();

        if (TESTING_MODE) {
            // TESTING MODE: Run every 15 minutes
            Log.w(TAG, "⚠️ TESTING MODE ACTIVE - Notifications every 15 minutes!");

            PeriodicWorkRequest testWork = new PeriodicWorkRequest.Builder(
                    NotificationWorker.class,
                    15, TimeUnit.MINUTES
            )
                    .setConstraints(constraints)
                    .build();

            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                    "notification_worker_test",
                    ExistingPeriodicWorkPolicy.REPLACE,
                    testWork
            );

            Log.d(TAG, "Notification worker scheduled (TESTING: every 15 minutes)");
        } else {
            // PRODUCTION MODE: Run based on user frequency setting

            switch (frequency) {
                case 1:
                    // 1x per day - morning only
                    scheduleWorker("notification_worker_1", 1, TimeUnit.DAYS);
                    Log.d(TAG, "Notification worker scheduled (1x per day)");
                    break;

                case 2:
                    // 2x per day - morning & evening
                    scheduleWorker("notification_worker_1", 12, TimeUnit.HOURS);
                    Log.d(TAG, "Notification workers scheduled (2x per day)");
                    break;

                case 3:
                    // 3x per day - morning, afternoon, evening
                    scheduleWorker("notification_worker_1", 8, TimeUnit.HOURS);
                    Log.d(TAG, "Notification workers scheduled (3x per day)");
                    break;

                default:
                    // Default to 1x per day
                    scheduleWorker("notification_worker_1", 1, TimeUnit.DAYS);
                    Log.d(TAG, "Notification worker scheduled (default: 1x per day)");
                    break;
            }
        }
    }

    private void scheduleWorker(String uniqueName, long interval, TimeUnit timeUnit) {
        Constraints constraints = new Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build();

        PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
                NotificationWorker.class,
                interval, timeUnit
        )
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                uniqueName,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
        );
    }

    /**
     * Schedule auto-archive worker to run once daily
     */
    private void scheduleAutoArchiveWorker() {
        Constraints constraints = new Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build();

        long interval = TESTING_MODE ? 15 : 1;
        TimeUnit timeUnit = TESTING_MODE ? TimeUnit.MINUTES : TimeUnit.DAYS;

        PeriodicWorkRequest archiveWork = new PeriodicWorkRequest.Builder(
                AutoArchiveWorker.class,
                interval, timeUnit
        )
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "auto_archive_worker",
                ExistingPeriodicWorkPolicy.KEEP,
                archiveWork
        );

        if (TESTING_MODE) {
            Log.d(TAG, "Auto-archive worker scheduled (TESTING: every 15 minutes)");
        } else {
            Log.d(TAG, "Auto-archive worker scheduled (once per day)");
        }
    }

    /**
     * Call this method to reschedule workers when frequency setting changes
     */
    public static void rescheduleNotificationWorkers(Context context) {
        XpirlyApplication app = (XpirlyApplication) context.getApplicationContext();
        app.scheduleNotificationWorkers();
        Log.d(TAG, "Notification workers rescheduled");
    }
}