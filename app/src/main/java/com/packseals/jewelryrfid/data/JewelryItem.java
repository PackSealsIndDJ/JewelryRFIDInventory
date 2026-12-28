package com.packseals.jewelryrfid.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "jewelry_items", indices = {
        @Index(value = {"epc"}, unique = true), @Index(value = {"sku"}, unique = true),
        @Index(value = {"jewelleryId"}, unique = true)})
public class JewelryItem {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String name = "";
    public String jewelleryId;
    @NonNull
    public String sku = "";
    @NonNull
    public String category = "";
    public String metalType;
    @NonNull
    public String purity = "";
    @NonNull
    public String location = "";
    @NonNull
    public String photoPath = "";
    public String photoFileName;
    public String epc;
    public String tid;
    public String description;
    @NonNull
    public String stockStatus = "IN_STOCK";
    public double weightGrams;
    public double grossWeightGrams;
    public double netWeightGrams;
    public double stoneWeightGrams;
    public double price;
    public long createdAt;
}
