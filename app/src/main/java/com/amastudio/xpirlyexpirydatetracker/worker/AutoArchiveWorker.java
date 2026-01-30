package com.amastudio.xpirlyexpirydatetracker.worker;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.amastudio.xpirlyexpirydatetracker.data.database.AppDatabase;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;

import java.util.List;

/**
 * Worker to automatically archive expired items
 * Runs once daily
 */
public class AutoArchiveWorker extends Worker {

    private static final String TAG = "AutoArchiveWorker";

    public AutoArchiveWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "Auto-archive worker started");

        try {
            // Get database instance
            AppDatabase database = AppDatabase.getDatabase(getApplicationContext());
            long currentTime = System.currentTimeMillis();

            // Get all expired items (SYNC VERSION)
            List<Item> expiredItems = database.itemDao().getExpiredItemsSync(currentTime);

            if (expiredItems != null && !expiredItems.isEmpty()) {
                Log.d(TAG, "Found " + expiredItems.size() + " expired items to archive");

                // Archive each expired item
                for (Item item : expiredItems) {
                    database.itemDao().archiveItem(item.getId());
                    Log.d(TAG, "Archived item: " + item.getItemName());
                }

                Log.d(TAG, "Successfully archived " + expiredItems.size() + " items");
            } else {
                Log.d(TAG, "No expired items found");
            }

            return Result.success();

        } catch (Exception e) {
            Log.e(TAG, "Error in auto-archive worker", e);
            return Result.failure();
        }
    }
}