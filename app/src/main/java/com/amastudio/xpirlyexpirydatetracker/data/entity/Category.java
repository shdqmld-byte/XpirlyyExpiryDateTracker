package com.amastudio.xpirlyexpirydatetracker.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "categories")
public class Category {

    @PrimaryKey
    private int id;

    @ColumnInfo(name = "category_name")
    private String categoryName;

    @ColumnInfo(name = "icon_resource")
    private String iconResource;

    @ColumnInfo(name = "color_hex")
    private String colorHex;

    // No-arg constructor — Room uses this one
    public Category() {
    }

    // Parameterized constructor — for developer convenience only
    @Ignore
    public Category(int id, String categoryName, String iconResource, String colorHex) {
        this.id = id;
        this.categoryName = categoryName;
        this.iconResource = iconResource;
        this.colorHex = colorHex;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getIconResource() {
        return iconResource;
    }

    public void setIconResource(String iconResource) {
        this.iconResource = iconResource;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }
}