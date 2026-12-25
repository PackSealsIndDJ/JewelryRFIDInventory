package com.packseals.jewelryrfid.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "jewelry_items", indices = {
        @Index(value = {"epc"}, unique = true), @Index(value = {"sku"}, unique = true)})
public class JewelryItem {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String name = "";
    @NonNull
    public String sku = "";
    @NonNull
    public String category = "";
    @NonNull
    public String purity = "";
    @NonNull
    public String location = "";
    @NonNull
    public String photoPath = "";
    public String epc;
    @NonNull
    public String stockStatus = "IN_STOCK";
    public double weightGrams;
    public double price;
    public long createdAt;
}
