package com.amastudio.xpirlyexpirydatetracker.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.content.Context;
import com.amastudio.xpirlyexpirydatetracker.R;

public class DateUtils {

    public static String formatDate(long timestamp, String languageCode) {
        Locale locale = languageCode.equals("en") ? Locale.ENGLISH : new Locale("in", "ID");
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", locale);
        return sdf.format(new Date(timestamp));
    }

    public static int getDaysRemaining(long expiryDate) {
        long currentTime = System.currentTimeMillis();
        long diffTime = expiryDate - currentTime;
        return (int) Math.ceil(diffTime / (1000.0 * 60 * 60 * 24));
    }

    public static String getUrgencyText(Context context, int daysRemaining, String language) {
        if (daysRemaining < 0) {
            return context.getString(R.string.urgency_expired);
        } else if (daysRemaining == 0) {
            return context.getString(R.string.urgency_today);
        } else if (daysRemaining == 1) {
            return context.getString(R.string.urgency_tomorrow);
        } else {
            return context.getString(R.string.urgency_days_left, daysRemaining);
        }
    }
}