package com.amastudio.xpirlyexpirydatetracker.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.amastudio.xpirlyexpirydatetracker.data.entity.Category;

import java.util.List;

@Dao
public interface CategoryDao {

    @Insert
    void insert(Category category);

    @Insert
    void insertAll(List<Category> categories);

    @Query("SELECT * FROM categories ORDER BY id ASC")
    LiveData<List<Category>> getAllCategories();

    @Query("SELECT * FROM categories ORDER BY id ASC")
    List<Category> getAllCategoriesSync();

    @Query("SELECT * FROM categories WHERE id = :categoryId")
    LiveData<Category> getCategoryById(int categoryId);

    @Query("SELECT * FROM categories WHERE id = :categoryId")
    Category getCategoryByIdSync(int categoryId);

    @Query("DELETE FROM categories")
    void deleteAll();
}