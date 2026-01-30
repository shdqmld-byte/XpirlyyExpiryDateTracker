package com.amastudio.xpirlyexpirydatetracker.ui.dialog;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.amastudio.xpirlyexpirydatetracker.R;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Category;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;
import com.amastudio.xpirlyexpirydatetracker.databinding.BottomSheetEditItemBinding;
import com.amastudio.xpirlyexpirydatetracker.ui.viewmodel.ItemViewModel;
import com.amastudio.xpirlyexpirydatetracker.ui.viewmodel.CategoryViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class EditItemBottomSheet extends BottomSheetDialogFragment {
    
    private BottomSheetEditItemBinding binding;
    private ItemViewModel itemViewModel;
    private CategoryViewModel categoryViewModel;
    private OnItemUpdatedListener listener;
    
    private Item currentItem;
    private int selectedCategoryId;
    private long selectedExpiryDate;
    private int selectedReminderInterval;
    
    public interface OnItemUpdatedListener {
        void onItemUpdated(Item item);
    }
    
    public void setOnItemUpdatedListener(OnItemUpdatedListener listener) {
        this.listener = listener;
    }
    
    public void setItem(Item item) {
        this.currentItem = item;
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetEditItemBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
        categoryViewModel = new ViewModelProvider(requireActivity()).get(CategoryViewModel.class);
        
        if (currentItem == null) {
            dismiss();
            return;
        }
        
        // Initialize with current item data
        selectedCategoryId = currentItem.getCategoryId();
        selectedExpiryDate = currentItem.getExpiryDate();
        selectedReminderInterval = currentItem.getReminderInterval();
        
        setupUI();
        loadCategories();
        populateData();
    }
    
    private void setupUI() {
        // Date picker
        binding.btnSelectDate.setOnClickListener(v -> showDatePicker());
        
        // Reminder chips
        setupReminderChips();
        
        // Save button
        binding.btnSave.setOnClickListener(v -> updateItem());
        
        // Cancel button
        binding.btnCancel.setOnClickListener(v -> dismiss());
    }
    
    private void loadCategories() {
        categoryViewModel.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            if (categories != null && !categories.isEmpty()) {
                setupCategoryChips(categories);
            }
        });
    }
    
    private void populateData() {
        // Set item name
        binding.etItemName.setText(currentItem.getItemName());
        
        // Set expiry date
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));
        binding.btnSelectDate.setText(sdf.format(new Date(currentItem.getExpiryDate())));
        
        // Set notes
        if (currentItem.getNotes() != null) {
            binding.etNotes.setText(currentItem.getNotes());
        }
    }
    
    private void setupCategoryChips(java.util.List<Category> categories) {
        binding.chipGroupCategories.removeAllViews();
        
        for (Category category : categories) {
            Chip chip = new Chip(requireContext());
            chip.setText(category.getIconResource() + " " + category.getCategoryName());
            chip.setCheckable(true);
            chip.setId(category.getId());
            
            // Check current category
            if (category.getId() == selectedCategoryId) {
                chip.setChecked(true);
            }
            
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedCategoryId = category.getId();
                }
            });
            
            binding.chipGroupCategories.addView(chip);
        }
    }
    
    private void setupReminderChips() {
        binding.chipGroupReminder.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int checkedId = checkedIds.get(0);
                
                if (checkedId == R.id.chip_reminder_1) {
                    selectedReminderInterval = 1;
                } else if (checkedId == R.id.chip_reminder_3) {
                    selectedReminderInterval = 3;
                } else if (checkedId == R.id.chip_reminder_7) {
                    selectedReminderInterval = 7;
                } else if (checkedId == R.id.chip_reminder_14) {
                    selectedReminderInterval = 14;
                } else if (checkedId == R.id.chip_reminder_30) {
                    selectedReminderInterval = 30;
                }
            }
        });
        
        // Check current reminder interval
        switch (selectedReminderInterval) {
            case 1:
                binding.chipReminder1.setChecked(true);
                break;
            case 3:
                binding.chipReminder3.setChecked(true);
                break;
            case 7:
                binding.chipReminder7.setChecked(true);
                break;
            case 14:
                binding.chipReminder14.setChecked(true);
                break;
            case 30:
                binding.chipReminder30.setChecked(true);
                break;
        }
    }
    
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(selectedExpiryDate);
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            requireContext(),
            (view, year, month, dayOfMonth) -> {
                Calendar selectedDate = Calendar.getInstance();
                selectedDate.set(year, month, dayOfMonth, 23, 59, 59);
                selectedExpiryDate = selectedDate.getTimeInMillis();
                
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));
                binding.btnSelectDate.setText(sdf.format(new Date(selectedExpiryDate)));
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        // Set minimum date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }
    
    private void updateItem() {
        // Validate input
        String itemName = binding.etItemName.getText().toString().trim();
        
        if (itemName.isEmpty()) {
            binding.etItemName.setError(getString(R.string.validation_name_required));
            return;
        }
        
        if (selectedExpiryDate < System.currentTimeMillis()) {
            Toast.makeText(requireContext(), R.string.validation_date_invalid, Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Get notes
        String notes = binding.etNotes.getText().toString().trim();
        if (notes.isEmpty()) {
            notes = null;
        }
        
        // Update item properties
        currentItem.setItemName(itemName);
        currentItem.setCategoryId(selectedCategoryId);
        currentItem.setExpiryDate(selectedExpiryDate);
        currentItem.setReminderInterval(selectedReminderInterval);
        currentItem.setNotes(notes);
        
        // Update in database
        itemViewModel.update(currentItem);
        
        Toast.makeText(requireContext(), R.string.toast_item_updated, Toast.LENGTH_SHORT).show();
        
        if (listener != null) {
            listener.onItemUpdated(currentItem);
        }
        
        dismiss();
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
