package com.packseals.jewelryrfid.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sales")
public class SaleRecord {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long itemId;
    @NonNull
    public String sku = "";
    @NonNull
    public String customer = "";
    public double amount;
    public long soldAt;
}
