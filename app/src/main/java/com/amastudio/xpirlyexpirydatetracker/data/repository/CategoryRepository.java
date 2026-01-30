package com.amastudio.xpirlyexpirydatetracker.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.amastudio.xpirlyexpirydatetracker.data.dao.CategoryDao;
import com.amastudio.xpirlyexpirydatetracker.data.database.AppDatabase;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Category;

import java.util.List;
import java.util.concurrent.ExecutorService;

public class CategoryRepository {
    
    private final CategoryDao categoryDao;
    private final ExecutorService executor;
    private final LiveData<List<Category>> allCategories;
    
    public CategoryRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        categoryDao = database.categoryDao();
        executor = AppDatabase.databaseWriteExecutor;
        allCategories = categoryDao.getAllCategories();
    }
    
    public LiveData<List<Category>> getAllCategories() {
        return allCategories;
    }
    
    public LiveData<Category> getCategoryById(int categoryId) {
        return categoryDao.getCategoryById(categoryId);
    }
    
    public Category getCategoryByIdSync(int categoryId) {
        return categoryDao.getCategoryByIdSync(categoryId);
    }
    
    public void insert(Category category) {
        executor.execute(() -> categoryDao.insert(category));
    }
}
