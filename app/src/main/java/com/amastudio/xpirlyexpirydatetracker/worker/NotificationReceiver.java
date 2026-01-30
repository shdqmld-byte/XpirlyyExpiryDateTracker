package com.amastudio.xpirlyexpirydatetracker.worker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

/**
 * Receiver to restart workers after device reboot
 */
public class NotificationReceiver extends BroadcastReceiver {
    
    private static final String TAG = "NotificationReceiver";
    
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Log.d(TAG, "Device boot completed, restarting workers");
            
            // Restart notification worker
            scheduleNotificationWorker(context);
            
            // Restart auto-archive worker
            scheduleAutoArchiveWorker(context);
        }
    }
    
    private void scheduleNotificationWorker(Context context) {
        PeriodicWorkRequest notificationWork = new PeriodicWorkRequest.Builder(
            NotificationWorker.class,
            1, TimeUnit.DAYS
        ).build();
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "notification_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            notificationWork
        );
        
        Log.d(TAG, "Notification worker scheduled");
    }
    
    private void scheduleAutoArchiveWorker(Context context) {
        PeriodicWorkRequest archiveWork = new PeriodicWorkRequest.Builder(
            AutoArchiveWorker.class,
            1, TimeUnit.DAYS
        ).build();
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "auto_archive_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            archiveWork
        );
        
        Log.d(TAG, "Auto-archive worker scheduled");
    }
}
