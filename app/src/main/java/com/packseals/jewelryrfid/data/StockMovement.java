package com.packseals.jewelryrfid.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "stock_movements")
public class StockMovement {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long itemId;
    @NonNull
    public String sku = "";
    @NonNull
    public String action = "";
    @NonNull
    public String note = "";
    public long movedAt;
}
