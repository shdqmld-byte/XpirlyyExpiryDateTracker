package com.amastudio.xpirlyexpirydatetracker.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.amastudio.xpirlyexpirydatetracker.data.dao.ItemDao;
import com.amastudio.xpirlyexpirydatetracker.data.database.AppDatabase;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;

import java.util.List;
import java.util.concurrent.ExecutorService;

public class ItemRepository {

    private final ItemDao itemDao;
    private final ExecutorService executor;
    private final LiveData<List<Item>> allActiveItems;
    private final LiveData<List<Item>> allArchivedItems;

    public ItemRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        itemDao = database.itemDao();
        executor = AppDatabase.databaseWriteExecutor;
        allActiveItems = itemDao.getAllActiveItems();
        allArchivedItems = itemDao.getAllArchivedItems();
    }

    // ========== QUERIES ==========
    public LiveData<List<Item>> getAllActiveItems() {
        return allActiveItems;
    }

    public LiveData<List<Item>> getAllArchivedItems() {
        return allArchivedItems;
    }

    public LiveData<Item> getItemById(long itemId) {
        return itemDao.getItemById(itemId);
    }

    public LiveData<List<Item>> searchActiveItems(String searchQuery) {
        return itemDao.searchActiveItems(searchQuery);
    }

    public LiveData<List<Item>> getItemsByCategory(int categoryId) {
        return itemDao.getItemsByCategory(categoryId);
    }

    public LiveData<List<Item>> getItemsExpiringWithinDays(int days) {
        long currentTime = System.currentTimeMillis();
        return itemDao.getItemsExpiringWithinDays(currentTime, days);
    }

    public LiveData<List<Item>> getExpiredItems() {
        long currentTime = System.currentTimeMillis();
        return itemDao.getExpiredItems(currentTime);
    }

    public LiveData<Integer> getActiveItemCount() {
        return itemDao.getActiveItemCount();
    }

    public LiveData<Integer> getUrgentItemCount() {
        long currentTime = System.currentTimeMillis();
        return itemDao.getUrgentItemCount(currentTime);
    }

    // ========== INSERT ==========
    public void insert(Item item, OnInsertCallback callback) {
        executor.execute(() -> {
            long itemId = itemDao.insert(item);
            if (callback != null) {
                callback.onInserted(itemId);
            }
        });
    }

    public interface OnInsertCallback {
        void onInserted(long itemId);
    }

    // ========== UPDATE ==========
    public void update(Item item) {
        executor.execute(() -> itemDao.update(item));
    }

    // ========== DELETE ==========
    public void delete(Item item) {
        executor.execute(() -> itemDao.delete(item));
    }

    public void deleteById(long itemId) {
        executor.execute(() -> itemDao.deleteById(itemId));
    }

    public void deleteAll() {
        executor.execute(() -> itemDao.deleteAll());
    }

    public void deleteAllArchived() {
        executor.execute(() -> itemDao.deleteAllArchived());
    }

    // ========== ARCHIVE/RESTORE ==========
    public void archiveItem(long itemId) {
        executor.execute(() -> itemDao.archiveItem(itemId));
    }

    public void restoreItem(long itemId) {
        executor.execute(() -> itemDao.restoreItem(itemId));
    }
}