package com.amastudio.xpirlyexpirydatetracker.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.amastudio.xpirlyexpirydatetracker.data.entity.Settings;

@Dao
public interface SettingsDao{

    // Insert or replace setting
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(Settings settings);

    // Get setting by key
    @Query("SELECT * FROM settings WHERE key = :key")
    LiveData<Settings> getSettingByKey(String key);

    // Get setting by key (non-LiveData for synchronous access)
    @Query("SELECT * FROM settings WHERE key = :key")
    Settings getSettingByKeySync(String key);

    // Get setting value by key
    @Query("SELECT value FROM settings WHERE key = :key")
    String getSettingValue(String key);

    // Update setting value
    @Query("UPDATE settings SET value = :value WHERE key = :key")
    void updateSetting(String key, String value);

    // Delete all settings (for reset)
    @Query("DELETE FROM settings")
    void deleteAllSettings();
}