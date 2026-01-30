package com.amastudio.xpirlyexpirydatetracker.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.amastudio.xpirlyexpirydatetracker.R;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;
import com.amastudio.xpirlyexpirydatetracker.ui.main.MainActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationHelper {
    
    private static final String CHANNEL_ID = "expiry_reminders";
    private static final String CHANNEL_NAME = "Pengingat Kedaluwarsa";
    private static final String CHANNEL_DESC = "Notifikasi untuk barang yang akan segera kedaluwarsa";
    private static final int NOTIFICATION_ID = 1001;
    
    /**
     * Create notification channel for Android O and above
     */
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESC);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 500, 200, 500});
            
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
    
    /**
     * Send notification for expiring items
     */
    public static void sendExpiryNotification(Context context, List<Item> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        
        // Create intent to open app
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );
        
        // Build notification
        String title = context.getString(R.string.notif_title);
        String message;
        
        if (items.size() == 1) {
            Item item = items.get(0);
            int daysRemaining = item.getDaysRemaining();
            
            if (daysRemaining == 0) {
                message = item.getItemName() + " akan kedaluwarsa hari ini!";
            } else if (daysRemaining == 1) {
                message = item.getItemName() + " akan kedaluwarsa besok!";
            } else {
                message = item.getItemName() + " akan kedaluwarsa dalam " + daysRemaining + " hari";
            }
        } else {
            message = items.size() + " barang akan segera kedaluwarsa!";
        }
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(new long[]{0, 500, 200, 500});
        
        // Add inbox style for multiple items
        if (items.size() > 1) {
            NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();
            inboxStyle.setBigContentTitle(message);
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM", new Locale("id", "ID"));
            for (int i = 0; i < Math.min(items.size(), 5); i++) {
                Item item = items.get(i);
                String dateStr = sdf.format(new Date(item.getExpiryDate()));
                inboxStyle.addLine("• " + item.getItemName() + " - " + dateStr);
            }
            
            if (items.size() > 5) {
                inboxStyle.addLine("+ " + (items.size() - 5) + " lainnya");
            }
            
            builder.setStyle(inboxStyle);
        }
        
        // Show notification
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        try {
            notificationManager.notify(NOTIFICATION_ID, builder.build());
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Send notification for a single item
     */
    public static void sendSingleItemNotification(Context context, Item item) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context,
            (int) item.getId(),
            intent,
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );
        
        String title = context.getString(R.string.notif_title);
        int daysRemaining = item.getDaysRemaining();
        String message;
        
        if (daysRemaining == 0) {
            message = item.getItemName() + " akan kedaluwarsa hari ini!";
        } else if (daysRemaining == 1) {
            message = item.getItemName() + " akan kedaluwarsa besok!";
        } else {
            message = item.getItemName() + " akan kedaluwarsa dalam " + daysRemaining + " hari";
        }
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(new long[]{0, 500, 200, 500});
        
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        try {
            notificationManager.notify((int) item.getId(), builder.build());
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Cancel all notifications
     */
    public static void cancelAllNotifications(Context context) {
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.cancelAll();
    }
    
    /**
     * Check if notifications are enabled
     */
    public static boolean areNotificationsEnabled(Context context) {
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        return notificationManager.areNotificationsEnabled();
    }
}
