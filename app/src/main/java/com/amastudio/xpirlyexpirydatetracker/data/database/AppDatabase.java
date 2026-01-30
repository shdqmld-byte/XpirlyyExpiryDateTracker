package com.amastudio.xpirlyexpirydatetracker.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.amastudio.xpirlyexpirydatetracker.data.dao.CategoryDao;
import com.amastudio.xpirlyexpirydatetracker.data.dao.ItemDao;
import com.amastudio.xpirlyexpirydatetracker.data.dao.SettingsDao;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Category;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Settings;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {Item.class, Category.class, Settings.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    // DAOs
    public abstract ItemDao itemDao();
    public abstract CategoryDao categoryDao();
    public abstract SettingsDao settingsDao();

    // Singleton instance
    private static volatile AppDatabase INSTANCE;

    // Executor service for database operations
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    // Get database instance
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "xpirly_database"
                            )
                            .addCallback(roomCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    // Callback to populate database on first creation
    private static final RoomDatabase.Callback roomCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                // Populate categories
                CategoryDao categoryDao = INSTANCE.categoryDao();
                categoryDao.insertAll(getDefaultCategories());

                // Populate default settings
                SettingsDao settingsDao = INSTANCE.settingsDao();
                settingsDao.insertOrUpdate(new Settings(Settings.KEY_NOTIFICATION_TIME, Settings.DEFAULT_NOTIFICATION_TIME));
                settingsDao.insertOrUpdate(new Settings(Settings.KEY_NOTIFICATION_ENABLED, Settings.DEFAULT_NOTIFICATION_ENABLED));
                settingsDao.insertOrUpdate(new Settings(Settings.KEY_DARK_MODE, Settings.DEFAULT_DARK_MODE));
                settingsDao.insertOrUpdate(new Settings(Settings.KEY_APP_LANGUAGE, Settings.DEFAULT_APP_LANGUAGE));
                settingsDao.insertOrUpdate(new Settings(Settings.KEY_AUTO_ARCHIVE_DAYS, Settings.DEFAULT_AUTO_ARCHIVE_DAYS));
                settingsDao.insertOrUpdate(new Settings(Settings.KEY_FIRST_LAUNCH, Settings.DEFAULT_FIRST_LAUNCH));
            });
        }
    };

    // Get default categories
    private static List<Category> getDefaultCategories() {
        List<Category> categories = new ArrayList<>();
        categories.add(new Category(1, "Makanan", "🍞", "#FF6B6B"));
        categories.add(new Category(2, "Minuman", "🥛", "#4ECDC4"));
        categories.add(new Category(3, "Obat", "💊", "#95E1D3"));
        categories.add(new Category(4, "Skincare", "🧴", "#F38181"));
        categories.add(new Category(5, "Kosmetik", "💄", "#AA96DA"));
        categories.add(new Category(6, "Dokumen", "📄", "#FCBAD3"));
        categories.add(new Category(7, "Lainnya", "📦", "#A8D8EA"));
        return categories;
    }
}