package com.amastudio.xpirlyexpirydatetracker.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.amastudio.xpirlyexpirydatetracker.data.entity.Category;
import com.amastudio.xpirlyexpirydatetracker.data.repository.CategoryRepository;

import java.util.List;

public class CategoryViewModel extends AndroidViewModel {
    
    private final CategoryRepository repository;
    private final LiveData<List<Category>> allCategories;
    
    public CategoryViewModel(@NonNull Application application) {
        super(application);
        repository = new CategoryRepository(application);
        allCategories = repository.getAllCategories();
    }
    
    public LiveData<List<Category>> getAllCategories() {
        return allCategories;
    }
    
    public LiveData<Category> getCategoryById(int categoryId) {
        return repository.getCategoryById(categoryId);
    }
    
    public Category getCategoryByIdSync(int categoryId) {
        return repository.getCategoryByIdSync(categoryId);
    }
}
