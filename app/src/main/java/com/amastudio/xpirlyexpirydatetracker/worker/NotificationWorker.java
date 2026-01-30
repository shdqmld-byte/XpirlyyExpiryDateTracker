package com.amastudio.xpirlyexpirydatetracker.worker;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.amastudio.xpirlyexpirydatetracker.data.database.AppDatabase;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;
import com.amastudio.xpirlyexpirydatetracker.utils.NotificationHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Worker to check items and send expiry notifications
 * Runs once daily at specified time
 */
public class NotificationWorker extends Worker {
    
    private static final String TAG = "NotificationWorker";
    private static final String PREF_NAME = "app_prefs";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    
    public NotificationWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }
    
    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "Notification worker started");
        
        try {
            // Check if notifications are enabled
            if (!areNotificationsEnabled()) {
                Log.d(TAG, "Notifications disabled by user");
                return Result.success();
            }
            
            // Get database instance
            AppDatabase database = AppDatabase.getDatabase(getApplicationContext());
            
            // Get all active items
            List<Item> allItems = database.itemDao().getAllActiveItemsSync();
            
            if (allItems == null || allItems.isEmpty()) {
                Log.d(TAG, "No active items found");
                return Result.success();
            }
            
            // Filter items that need notification
            List<Item> itemsToNotify = new ArrayList<>();
            long currentTime = System.currentTimeMillis();
            
            for (Item item : allItems) {
                int daysRemaining = item.getDaysRemaining();
                int reminderInterval = item.getReminderInterval();
                
                // Check if item is within reminder interval
                if (daysRemaining >= 0 && daysRemaining <= reminderInterval) {
                    itemsToNotify.add(item);
                    Log.d(TAG, "Item needs notification: " + item.getItemName() + 
                          " (Days remaining: " + daysRemaining + 
                          ", Reminder: H-" + reminderInterval + ")");
                }
            }
            
            // Send notification if there are items
            if (!itemsToNotify.isEmpty()) {
                NotificationHelper.sendExpiryNotification(getApplicationContext(), itemsToNotify);
                Log.d(TAG, "Sent notification for " + itemsToNotify.size() + " items");
            } else {
                Log.d(TAG, "No items need notification");
            }
            
            return Result.success();
            
        } catch (Exception e) {
            Log.e(TAG, "Error in notification worker", e);
            return Result.failure();
        }
    }
    
    private boolean areNotificationsEnabled() {
        SharedPreferences prefs = getApplicationContext()
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true); // Default: enabled
    }
}
