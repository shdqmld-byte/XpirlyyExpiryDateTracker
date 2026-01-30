package com.amastudio.xpirlyexpirydatetracker.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;

import java.util.List;

@Dao
public interface ItemDao {

    // ========== INSERT ==========
    @Insert
    long insert(Item item);

    @Insert
    void insertAll(List<Item> items);

    // ========== UPDATE ==========
    @Update
    void update(Item item);

    // ========== DELETE ==========
    @Delete
    void delete(Item item);

    @Query("DELETE FROM items WHERE id = :itemId")
    void deleteById(long itemId);

    @Query("DELETE FROM items")
    void deleteAll();

    @Query("DELETE FROM items WHERE is_archived = 1")
    void deleteAllArchived();

    // ========== QUERY - ACTIVE ITEMS ==========
    @Query("SELECT * FROM items WHERE is_archived = 0 ORDER BY expiry_date ASC")
    LiveData<List<Item>> getAllActiveItems();

    @Query("SELECT * FROM items WHERE is_archived = 0 ORDER BY expiry_date ASC")
    List<Item> getAllActiveItemsSync();

    // ========== QUERY - ARCHIVED ITEMS ==========
    @Query("SELECT * FROM items WHERE is_archived = 1 ORDER BY expiry_date DESC")
    LiveData<List<Item>> getAllArchivedItems();

    @Query("SELECT * FROM items WHERE is_archived = 1 ORDER BY expiry_date DESC")
    List<Item> getAllArchivedItemsSync();

    // ========== QUERY - SINGLE ITEM ==========
    @Query("SELECT * FROM items WHERE id = :itemId")
    LiveData<Item> getItemById(long itemId);

    @Query("SELECT * FROM items WHERE id = :itemId")
    Item getItemByIdSync(long itemId);

    // ========== SEARCH ==========
    @Query("SELECT * FROM items WHERE is_archived = 0 AND item_name LIKE '%' || :searchQuery || '%' ORDER BY expiry_date ASC")
    LiveData<List<Item>> searchActiveItems(String searchQuery);

    // ========== FILTER BY CATEGORY ==========
    @Query("SELECT * FROM items WHERE is_archived = 0 AND category_id = :categoryId ORDER BY expiry_date ASC")
    LiveData<List<Item>> getItemsByCategory(int categoryId);

    // ========== QUERY - EXPIRING SOON ==========
    @Query("SELECT * FROM items WHERE is_archived = 0 AND (expiry_date - :currentTime) / 86400000 <= :days ORDER BY expiry_date ASC")
    LiveData<List<Item>> getItemsExpiringWithinDays(long currentTime, int days);

    @Query("SELECT * FROM items WHERE is_archived = 0 AND (expiry_date - :currentTime) / 86400000 <= :days ORDER BY expiry_date ASC")
    List<Item> getItemsExpiringWithinDaysSync(long currentTime, int days);

    // ========== QUERY - EXPIRED ITEMS (FIXED - NO DUPLICATE) ==========
    @Query("SELECT * FROM items WHERE is_archived = 0 AND expiry_date < :currentTime ORDER BY expiry_date DESC")
    LiveData<List<Item>> getExpiredItems(long currentTime);

    @Query("SELECT * FROM items WHERE is_archived = 0 AND expiry_date < :currentTime ORDER BY expiry_date DESC")
    List<Item> getExpiredItemsSync(long currentTime);

    // ========== ARCHIVE/RESTORE ==========
    @Query("UPDATE items SET is_archived = 1 WHERE id = :itemId")
    void archiveItem(long itemId);

    @Query("UPDATE items SET is_archived = 0 WHERE id = :itemId")
    void restoreItem(long itemId);

    // ========== STATISTICS ==========
    @Query("SELECT COUNT(*) FROM items WHERE is_archived = 0")
    LiveData<Integer> getActiveItemCount();

    @Query("SELECT COUNT(*) FROM items WHERE is_archived = 0")
    int getActiveItemCountSync();

    @Query("SELECT COUNT(*) FROM items WHERE is_archived = 0 AND (expiry_date - :currentTime) / 86400000 <= 7")
    LiveData<Integer> getUrgentItemCount(long currentTime);

    @Query("SELECT COUNT(*) FROM items WHERE is_archived = 0 AND (expiry_date - :currentTime) / 86400000 <= 7")
    int getUrgentItemCountSync(long currentTime);
}