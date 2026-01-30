package com.amastudio.xpirlyexpirydatetracker.ui.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.amastudio.xpirlyexpirydatetracker.R;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;
import com.amastudio.xpirlyexpirydatetracker.databinding.FragmentArchiveBinding;
import com.amastudio.xpirlyexpirydatetracker.ui.adapter.ItemAdapter;
import com.amastudio.xpirlyexpirydatetracker.ui.viewmodel.ItemViewModel;
import com.amastudio.xpirlyexpirydatetracker.ui.viewmodel.CategoryViewModel;

public class ArchiveFragment extends Fragment {
    
    private FragmentArchiveBinding binding;
    private ItemViewModel viewModel;
    private CategoryViewModel categoryViewModel;
    private ItemAdapter adapter;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentArchiveBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize ViewModels
        viewModel = new ViewModelProvider(this).get(ItemViewModel.class);
        categoryViewModel = new ViewModelProvider(this).get(CategoryViewModel.class);
        
        // Setup RecyclerView
        setupRecyclerView();
        
        // Observe data
        observeData();
        
        // Setup Delete All button
        binding.btnDeleteAll.setOnClickListener(v -> showDeleteAllConfirmation());
    }
    
    private void setupRecyclerView() {
        adapter = new ItemAdapter(categoryViewModel);
        adapter.setOnItemClickListener(new ItemAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(Item item) {
                // Not used in archive (button hidden)
            }
            
            @Override
            public void onArchiveClick(Item item) {
                // Not used in archive (button hidden)
            }
            
            @Override
            public void onDeleteClick(Item item) {
                showDeleteConfirmation(item);
            }
            
            @Override
            public void onRestoreClick(Item item) {
                viewModel.restoreItem(item.getId());
                Toast.makeText(requireContext(), R.string.toast_item_restored, Toast.LENGTH_SHORT).show();
            }
        });
        
        binding.recyclerViewArchived.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewArchived.setAdapter(adapter);
    }
    
    private void observeData() {
        viewModel.getAllArchivedItems().observe(getViewLifecycleOwner(), items -> {
            if (items != null && !items.isEmpty()) {
                adapter.setItems(items);
                binding.recyclerViewArchived.setVisibility(View.VISIBLE);
                binding.emptyStateLayout.setVisibility(View.GONE);
                binding.btnDeleteAll.setEnabled(true);
            } else {
                binding.recyclerViewArchived.setVisibility(View.GONE);
                binding.emptyStateLayout.setVisibility(View.VISIBLE);
                binding.btnDeleteAll.setEnabled(false);
            }
        });
    }
    
    private void showDeleteConfirmation(Item item) {
        new AlertDialog.Builder(requireContext())
            .setTitle(R.string.dialog_delete_title)
            .setMessage(R.string.dialog_delete_message)
            .setPositiveButton(R.string.dialog_confirm, (dialog, which) -> {
                viewModel.delete(item);
                Toast.makeText(requireContext(), R.string.toast_item_deleted, Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(R.string.dialog_cancel, null)
            .show();
    }
    
    private void showDeleteAllConfirmation() {
        new AlertDialog.Builder(requireContext())
            .setTitle(R.string.dialog_delete_all_title)
            .setMessage(R.string.dialog_delete_all_message)
            .setPositiveButton(R.string.dialog_confirm, (dialog, which) -> {
                viewModel.deleteAllArchivedItems();
                Toast.makeText(requireContext(), "Semua arsip dihapus", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(R.string.dialog_cancel, null)
            .show();
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
