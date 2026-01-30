package com.amastudio.xpirlyexpirydatetracker.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;
import com.amastudio.xpirlyexpirydatetracker.data.repository.ItemRepository;

import java.util.List;

public class ItemViewModel extends AndroidViewModel {

    private final ItemRepository repository;
    private final LiveData<List<Item>> allActiveItems;
    private final LiveData<List<Item>> allArchivedItems;
    private final LiveData<Integer> activeItemCount;
    private final LiveData<Integer> urgentItemCount;

    public ItemViewModel(@NonNull Application application) {
        super(application);
        repository = new ItemRepository(application);
        allActiveItems = repository.getAllActiveItems();
        allArchivedItems = repository.getAllArchivedItems();
        activeItemCount = repository.getActiveItemCount();
        urgentItemCount = repository.getUrgentItemCount();
    }

    // ========== QUERIES ==========
    public LiveData<List<Item>> getAllActiveItems() {
        return allActiveItems;
    }

    public LiveData<List<Item>> getAllArchivedItems() {
        return allArchivedItems;
    }

    public LiveData<Item> getItemById(long itemId) {
        return repository.getItemById(itemId);
    }

    public LiveData<List<Item>> searchActiveItems(String searchQuery) {
        return repository.searchActiveItems(searchQuery);
    }

    public LiveData<List<Item>> getItemsByCategory(int categoryId) {
        return repository.getItemsByCategory(categoryId);
    }

    public LiveData<List<Item>> getItemsExpiringWithinDays(int days) {
        return repository.getItemsExpiringWithinDays(days);
    }

    public LiveData<List<Item>> getExpiredItems() {
        return repository.getExpiredItems();
    }

    public LiveData<Integer> getActiveItemCount() {
        return activeItemCount;
    }

    public LiveData<Integer> getUrgentItemCount() {
        return urgentItemCount;
    }

    // ========== INSERT ==========
    public void insert(Item item, ItemRepository.OnInsertCallback callback) {
        repository.insert(item, callback);
    }

    // ========== UPDATE ==========
    public void update(Item item) {
        repository.update(item);
    }

    // ========== DELETE ==========
    public void delete(Item item) {
        repository.delete(item);
    }

    public void deleteById(long itemId) {
        repository.deleteById(itemId);
    }

    public void deleteAllItems() {
        repository.deleteAll();
    }

    public void deleteAllArchivedItems() {
        repository.deleteAllArchived();
    }

    // ========== ARCHIVE/RESTORE ==========
    public void archiveItem(long itemId) {
        repository.archiveItem(itemId);
    }

    public void restoreItem(long itemId) {
        repository.restoreItem(itemId);
    }
}