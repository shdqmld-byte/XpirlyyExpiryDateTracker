package com.amastudio.xpirlyexpirydatetracker.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;
import com.amastudio.xpirlyexpirydatetracker.databinding.FragmentActiveItemsBinding;
import com.amastudio.xpirlyexpirydatetracker.ui.adapter.ItemAdapter;
import com.amastudio.xpirlyexpirydatetracker.ui.dialog.AddItemBottomSheet;
import com.amastudio.xpirlyexpirydatetracker.ui.dialog.EditItemBottomSheet;
import com.amastudio.xpirlyexpirydatetracker.ui.viewmodel.CategoryViewModel;
import com.amastudio.xpirlyexpirydatetracker.ui.viewmodel.ItemViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ActiveItemsFragment extends Fragment {

    private FragmentActiveItemsBinding binding;
    private ItemViewModel itemViewModel;
    private CategoryViewModel categoryViewModel;
    private ItemAdapter adapter;

    private int filterCategory = 0; // 0 = semua
    private String searchQuery = "";
    private List<Item> allItems = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentActiveItemsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        itemViewModel = new ViewModelProvider(this).get(ItemViewModel.class);
        categoryViewModel = new ViewModelProvider(this).get(CategoryViewModel.class);

        setupRecyclerView();
        setupSearchView();
        setupFilterButton();
        setupFAB();
        observeData();
    }

    private void setupRecyclerView() {
        adapter = new ItemAdapter(categoryViewModel);

        adapter.setOnItemClickListener(new ItemAdapter.OnItemClickListener() {
            public void onItemClick(Item item) {
                showEditItemDialog(item);
            }

            @Override
            public void onEditClick(Item item) {
                showEditItemDialog(item);
            }

            @Override
            public void onDeleteClick(Item item) {
                itemViewModel.delete(item);
            }

            @Override
            public void onArchiveClick(Item item) {
                itemViewModel.archiveItem(item.getId());
            }

            @Override
            public void onRestoreClick(Item item) {
                // Tidak dipakai di ActiveItems — hanya di ArchivedItemsFragment
            }
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupSearchView() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchQuery = newText.toLowerCase();
                filterAndSortItems();
                return true;
            }
        });
    }

    private void setupFilterButton() {
        binding.btnFilter.setOnClickListener(v -> showFilterDialog());
    }

    private void showFilterDialog() {
        String[] categories = {"Semua", "Makanan", "Minuman", "Obat", "Skincare", "Kosmetik", "Dokumen", "Lainnya"};

        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Filter Kategori")
                .setItems(categories, (dialog, which) -> {
                    filterCategory = which;
                    filterAndSortItems();
                })
                .show();
    }

    private void setupFAB() {
        binding.fabAddItem.setOnClickListener(v -> {
            AddItemBottomSheet dialog = new AddItemBottomSheet();
            dialog.show(getChildFragmentManager(), "AddItemBottomSheet");
        });
    }

    private void observeData() {
        itemViewModel.getAllActiveItems().observe(getViewLifecycleOwner(), items -> {
            allItems = items;
            filterAndSortItems();
            updateEmptyState(items.isEmpty());
        });
    }

    private void filterAndSortItems() {
        List<Item> filtered = new ArrayList<>(allItems);

        if (filterCategory != 0) {
            filtered = filtered.stream()
                    .filter(item -> item.getCategoryId() == filterCategory)
                    .collect(Collectors.toList());
        }

        if (!searchQuery.isEmpty()) {
            filtered = filtered.stream()
                    .filter(item -> item.getItemName().toLowerCase().contains(searchQuery))
                    .collect(Collectors.toList());
        }

        Collections.sort(filtered, Comparator.comparingLong(Item::getExpiryDate));

        adapter.setItems(filtered);
        updateEmptyState(filtered.isEmpty());
    }

    private void updateEmptyState(boolean isEmpty) {
        binding.emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void showEditItemDialog(Item item) {
        EditItemBottomSheet dialog = new EditItemBottomSheet();
        dialog.setItem(item);
        dialog.show(getChildFragmentManager(), "EditItemBottomSheet");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}