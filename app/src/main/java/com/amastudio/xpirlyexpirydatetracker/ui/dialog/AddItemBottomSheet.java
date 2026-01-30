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
import com.amastudio.xpirlyexpirydatetracker.databinding.BottomSheetAddItemBinding;
import com.amastudio.xpirlyexpirydatetracker.ui.viewmodel.ItemViewModel;
import com.amastudio.xpirlyexpirydatetracker.ui.viewmodel.CategoryViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddItemBottomSheet extends BottomSheetDialogFragment {
    
    private BottomSheetAddItemBinding binding;
    private ItemViewModel itemViewModel;
    private CategoryViewModel categoryViewModel;
    private OnItemAddedListener listener;
    
    private int selectedCategoryId = 1; // Default: Makanan
    private long selectedExpiryDate = 0;
    private int selectedReminderInterval = 7; // Default: H-7
    
    public interface OnItemAddedListener {
        void onItemAdded(Item item);
    }
    
    public void setOnItemAddedListener(OnItemAddedListener listener) {
        this.listener = listener;
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetAddItemBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
        categoryViewModel = new ViewModelProvider(requireActivity()).get(CategoryViewModel.class);
        
        setupUI();
        loadCategories();
    }
    
    private void setupUI() {
        // Date picker
        binding.btnSelectDate.setOnClickListener(v -> showDatePicker());
        
        // Reminder chips
        setupReminderChips();
        
        // Save button
        binding.btnSave.setOnClickListener(v -> saveItem());
        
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
    
    private void setupCategoryChips(java.util.List<Category> categories) {
        binding.chipGroupCategories.removeAllViews();
        
        for (Category category : categories) {
            Chip chip = new Chip(requireContext());
            chip.setText(category.getIconResource() + " " + category.getCategoryName());
            chip.setCheckable(true);
            chip.setId(category.getId());
            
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
        
        // Default selected: H-7
        binding.chipReminder7.setChecked(true);
    }
    
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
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
    
    private void saveItem() {
        // Validate input
        String itemName = binding.etItemName.getText().toString().trim();
        
        if (itemName.isEmpty()) {
            binding.etItemName.setError(getString(R.string.validation_name_required));
            return;
        }
        
        if (selectedExpiryDate == 0) {
            Toast.makeText(requireContext(), R.string.validation_date_required, Toast.LENGTH_SHORT).show();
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
        
        // Create item
        Item item = new Item(itemName, selectedCategoryId, selectedExpiryDate, selectedReminderInterval, notes);
        
        // Save to database
        itemViewModel.insert(item, itemId -> {
            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), R.string.toast_item_added, Toast.LENGTH_SHORT).show();
                
                if (listener != null) {
                    item.setId(itemId);
                    listener.onItemAdded(item);
                }
                
                dismiss();
            });
        });
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
