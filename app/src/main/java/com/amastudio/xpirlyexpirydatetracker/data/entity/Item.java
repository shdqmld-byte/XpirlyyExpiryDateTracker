package com.amastudio.xpirlyexpirydatetracker.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "items",
        indices = {
                @Index(value = {"expiry_date"}),
                @Index(value = {"is_archived"}),
                @Index(value = {"category_id"})
        },
        foreignKeys = @ForeignKey(
                entity = Category.class,
                parentColumns = "id",
                childColumns = "category_id",
                onDelete = ForeignKey.CASCADE
        )
)
public class Item {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "item_name")
    private String itemName;

    @ColumnInfo(name = "category_id")
    private int categoryId;

    @ColumnInfo(name = "expiry_date")
    private long expiryDate;

    @ColumnInfo(name = "created_date")
    private long createdDate;

    @ColumnInfo(name = "reminder_interval")
    private int reminderInterval;

    @ColumnInfo(name = "image_path")
    private String imagePath;

    @ColumnInfo(name = "is_archived")
    private boolean isArchived;

    @ColumnInfo(name = "notes")
    private String notes;

    // No-arg constructor — Room uses this one
    public Item() {
        this.createdDate = System.currentTimeMillis();
        this.isArchived = false;
    }

    // Parameterized constructor — for developer convenience only
    @Ignore
    public Item(String itemName, int categoryId, long expiryDate, int reminderInterval, String notes) {
        this.itemName = itemName;
        this.categoryId = categoryId;
        this.expiryDate = expiryDate;
        this.reminderInterval = reminderInterval;
        this.notes = notes;
        this.createdDate = System.currentTimeMillis();
        this.isArchived = false;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public long getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(long expiryDate) {
        this.expiryDate = expiryDate;
    }

    public long getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(long createdDate) {
        this.createdDate = createdDate;
    }

    public int getReminderInterval() {
        return reminderInterval;
    }

    public void setReminderInterval(int reminderInterval) {
        this.reminderInterval = reminderInterval;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isArchived() {
        return isArchived;
    }

    public void setArchived(boolean archived) {
        isArchived = archived;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Helper methods
    public int getDaysRemaining() {
        long currentTime = System.currentTimeMillis();
        long diffTime = expiryDate - currentTime;
        return (int) Math.ceil(diffTime / (1000.0 * 60 * 60 * 24));
    }

    public UrgencyLevel getUrgencyLevel() {
        int daysRemaining = getDaysRemaining();

        if (daysRemaining < 0) {
            return UrgencyLevel.EXPIRED;
        } else if (daysRemaining <= 3) {
            return UrgencyLevel.CRITICAL;
        } else if (daysRemaining <= 7) {
            return UrgencyLevel.WARNING;
        } else if (daysRemaining <= 14) {
            return UrgencyLevel.SAFE;
        } else {
            return UrgencyLevel.VERY_SAFE;
        }
    }

    public enum UrgencyLevel {
        EXPIRED,
        CRITICAL,
        WARNING,
        SAFE,
        VERY_SAFE
    }
}