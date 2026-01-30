package com.amastudio.xpirlyexpirydatetracker.utils;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;

import com.amastudio.xpirlyexpirydatetracker.data.database.AppDatabase;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Category;
import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExportImportHelper {
    
    private static final String TAG = "ExportImportHelper";
    private static final String CSV_HEADER = "ID,Item Name,Category,Expiry Date,Reminder,Notes,Is Archived,Created Date";
    
    /**
     * Export all items to CSV file
     */
    public static File exportToCSV(Context context) {
        try {
            // Get all items from database
            AppDatabase database = AppDatabase.getDatabase(context);
            List<Item> items = database.itemDao().getAllActiveItemsSync();
            List<Item> archivedItems = database.itemDao().getAllArchivedItemsSync();
            
            // Combine active and archived
            List<Item> allItems = new ArrayList<>();
            allItems.addAll(items);
            allItems.addAll(archivedItems);
            
            if (allItems.isEmpty()) {
                Log.w(TAG, "No items to export");
                return null;
            }
            
            // Create export file
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String filename = "Xpirly_Export_" + timestamp + ".csv";
            
            File exportDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Xpirly");
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }
            
            File exportFile = new File(exportDir, filename);
            FileOutputStream fos = new FileOutputStream(exportFile);
            
            // Write CSV header
            fos.write((CSV_HEADER + "\n").getBytes());
            
            // Write items
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            
            for (Item item : allItems) {
                // Get category name
                Category category = database.categoryDao().getCategoryByIdSync(item.getCategoryId());
                String categoryName = category != null ? category.getCategoryName() : "Unknown";
                
                // Format: ID,Name,Category,ExpiryDate,Reminder,Notes,IsArchived,CreatedDate
                String line = String.format("%d,\"%s\",\"%s\",%s,%d,\"%s\",%b,%s\n",
                    item.getId(),
                    escapeCsv(item.getItemName()),
                    escapeCsv(categoryName),
                    dateFormat.format(new Date(item.getExpiryDate())),
                    item.getReminderInterval(),
                    escapeCsv(item.getNotes() != null ? item.getNotes() : ""),
                    item.isArchived(),
                    dateFormat.format(new Date(item.getCreatedDate()))
                );
                
                fos.write(line.getBytes());
            }
            
            fos.close();
            
            Log.d(TAG, "Exported " + allItems.size() + " items to " + exportFile.getAbsolutePath());
            return exportFile;
            
        } catch (Exception e) {
            Log.e(TAG, "Error exporting to CSV", e);
            return null;
        }
    }
    
    /**
     * Import items from CSV file
     */
    public static int importFromCSV(Context context, Uri fileUri) {
        int importedCount = 0;
        
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(
                context.getContentResolver().openInputStream(fileUri)));
            
            // Skip header
            String line = reader.readLine();
            
            AppDatabase database = AppDatabase.getDatabase(context);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            
            // Read items
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = parseCsvLine(line);
                    
                    if (parts.length < 8) {
                        Log.w(TAG, "Invalid CSV line: " + line);
                        continue;
                    }
                    
                    // Parse item data
                    String itemName = parts[1];
                    String categoryName = parts[2];
                    long expiryDate = dateFormat.parse(parts[3]).getTime();
                    int reminderInterval = Integer.parseInt(parts[4]);
                    String notes = parts[5].isEmpty() ? null : parts[5];
                    boolean isArchived = Boolean.parseBoolean(parts[6]);
                    
                    // Find category ID by name
                    int categoryId = findCategoryIdByName(database, categoryName);
                    
                    // Create item
                    Item item = new Item(itemName, categoryId, expiryDate, reminderInterval, notes);
                    item.setArchived(isArchived);
                    
                    // Insert to database
                    database.itemDao().insert(item);
                    importedCount++;
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error parsing line: " + line, e);
                }
            }
            
            reader.close();
            Log.d(TAG, "Imported " + importedCount + " items");
            
        } catch (Exception e) {
            Log.e(TAG, "Error importing from CSV", e);
        }
        
        return importedCount;
    }
    
    /**
     * Parse CSV line handling quoted fields
     */
    private static String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        
        result.add(current.toString());
        return result.toArray(new String[0]);
    }
    
    /**
     * Escape special characters in CSV
     */
    private static String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
    
    /**
     * Find category ID by name
     */
    private static int findCategoryIdByName(AppDatabase database, String categoryName) {
        List<Category> categories = database.categoryDao().getAllCategoriesSync();
        
        for (Category category : categories) {
            if (category.getCategoryName().equalsIgnoreCase(categoryName)) {
                return category.getId();
            }
        }
        
        // Default to "Lainnya" if not found
        return 7;
    }
}
