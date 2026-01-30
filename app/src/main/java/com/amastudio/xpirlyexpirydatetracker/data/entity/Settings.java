package com.amastudio.xpirlyexpirydatetracker.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "settings")
public class Settings {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "key")
    private String key;

    @ColumnInfo(name = "value")
    private String value;

    // No-arg constructor — Room uses this one
    public Settings() {
    }

    // Parameterized constructor — for developer convenience only
    @Ignore
    public Settings(@NonNull String key, String value) {
        this.key = key;
        this.value = value;
    }

    // Getters and Setters
    @NonNull
    public String getKey() {
        return key;
    }

    public void setKey(@NonNull String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    // Settings Keys Constants
    public static final String KEY_NOTIFICATION_TIME = "notification_time";
    public static final String KEY_NOTIFICATION_ENABLED = "notification_enabled";
    public static final String KEY_DARK_MODE = "dark_mode";
    public static final String KEY_APP_LANGUAGE = "app_language";
    public static final String KEY_AUTO_ARCHIVE_DAYS = "auto_archive_days";
    public static final String KEY_FIRST_LAUNCH = "first_launch";

    // Default Values
    public static final String DEFAULT_NOTIFICATION_TIME = "08:00";
    public static final String DEFAULT_NOTIFICATION_ENABLED = "true";
    public static final String DEFAULT_DARK_MODE = "auto";
    public static final String DEFAULT_APP_LANGUAGE = "in";
    public static final String DEFAULT_AUTO_ARCHIVE_DAYS = "7";
    public static final String DEFAULT_FIRST_LAUNCH = "true";
}