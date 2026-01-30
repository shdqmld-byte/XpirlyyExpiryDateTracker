package com.amastudio.xpirlyexpirydatetracker.ui.adapter;

import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.amastudio.xpirlyexpirydatetracker.R;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Category;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;
import com.amastudio.xpirlyexpirydatetracker.databinding.ItemProductBinding;
import com.amastudio.xpirlyexpirydatetracker.ui.viewmodel.CategoryViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {
    
    private List<Item> items = new ArrayList<>();
    private OnItemClickListener listener;
    private CategoryViewModel categoryViewModel;
    private Map<Integer, Category> categoryCache = new HashMap<>();
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    
    public ItemAdapter(CategoryViewModel categoryViewModel) {
        this.categoryViewModel = categoryViewModel;
    }
    
    public interface OnItemClickListener {
        void onEditClick(Item item);
        void onArchiveClick(Item item);
        void onDeleteClick(Item item);
        void onRestoreClick(Item item);
    }
    
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new ItemViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(items.get(position));
    }
    
    @Override
    public int getItemCount() {
        return items.size();
    }
    
    public void setItems(List<Item> items) {
        this.items = items;
        notifyDataSetChanged();
    }
    
    class ItemViewHolder extends RecyclerView.ViewHolder {
        private final ItemProductBinding binding;
        
        public ItemViewHolder(ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(Item item) {
            // Set item name
            binding.tvItemName.setText(item.getItemName());
            
            // Load category (with caching to avoid repeated queries)
            loadCategory(item.getCategoryId(), category -> {
                if (category != null) {
                    // Set category icon (emoji)
                    binding.tvCategoryIcon.setText(category.getIconResource());
                    
                    // Set category name in the subtitle
                    SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));
                    String dateStr = sdf.format(new Date(item.getExpiryDate()));
                    binding.tvCategoryAndDate.setText(category.getCategoryName() + " • Exp: " + dateStr);
                }
            });
            
            // Set notes (if available)
            if (item.getNotes() != null && !item.getNotes().isEmpty()) {
                binding.tvNotes.setVisibility(View.VISIBLE);
                binding.tvNotes.setText("💬 " + item.getNotes());
            } else {
                binding.tvNotes.setVisibility(View.GONE);
            }
            
            // Calculate days remaining
            int daysRemaining = item.getDaysRemaining();
            Item.UrgencyLevel urgency = item.getUrgencyLevel();
            
            // Set urgency badge
            String urgencyText;
            int urgencyColor;
            
            switch (urgency) {
                case EXPIRED:
                    urgencyText = "Expired";
                    urgencyColor = Color.parseColor("#9E9E9E");
                    break;
                case CRITICAL:
                    urgencyText = daysRemaining + " hari lagi";
                    urgencyColor = Color.parseColor("#EF5350");
                    break;
                case WARNING:
                    urgencyText = daysRemaining + " hari lagi";
                    urgencyColor = Color.parseColor("#FFA726");
                    break;
                case SAFE:
                    urgencyText = daysRemaining + " hari lagi";
                    urgencyColor = Color.parseColor("#66BB6A");
                    break;
                case VERY_SAFE:
                default:
                    urgencyText = daysRemaining + " hari lagi";
                    urgencyColor = Color.parseColor("#42A5F5");
                    break;
            }
            
            binding.tvUrgencyBadge.setText(urgencyText);
            binding.tvUrgencyBadge.setBackgroundColor(urgencyColor);
            
            // Set progress bar
            int progress = calculateProgress(item);
            binding.progressBar.setProgress(progress);
            binding.progressBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(urgencyColor)
            );
            
            // Setup button clicks
            if (item.isArchived()) {
                // Archived items: hide edit and archive buttons
                binding.btnArchive.setVisibility(View.GONE);
                binding.btnEdit.setVisibility(View.GONE);
            } else {
                // Active items: show all buttons
                binding.btnArchive.setVisibility(View.VISIBLE);
                binding.btnEdit.setVisibility(View.VISIBLE);
                
                binding.btnEdit.setOnClickListener(v -> {
                    if (listener != null) listener.onEditClick(item);
                });
                
                binding.btnArchive.setOnClickListener(v -> {
                    if (listener != null) listener.onArchiveClick(item);
                });
            }
            
            binding.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(item);
            });
        }
        
        private void loadCategory(int categoryId, CategoryCallback callback) {
            // Check cache first
            if (categoryCache.containsKey(categoryId)) {
                callback.onCategoryLoaded(categoryCache.get(categoryId));
                return;
            }
            
            // Load from database in background
            executor.execute(() -> {
                Category category = categoryViewModel.getCategoryByIdSync(categoryId);
                
                // Cache the result
                if (category != null) {
                    categoryCache.put(categoryId, category);
                }
                
                // Update UI on main thread
                mainHandler.post(() -> callback.onCategoryLoaded(category));
            });
        }
        
        private int calculateProgress(Item item) {
            long totalTime = item.getExpiryDate() - item.getCreatedDate();
            long elapsed = System.currentTimeMillis() - item.getCreatedDate();
            
            if (totalTime <= 0) return 100;
            
            int progress = (int) ((elapsed * 100) / totalTime);
            return Math.min(100, Math.max(0, progress));
        }
    }
    
    // Callback interface for category loading
    interface CategoryCallback {
        void onCategoryLoaded(Category category);
    }
}
