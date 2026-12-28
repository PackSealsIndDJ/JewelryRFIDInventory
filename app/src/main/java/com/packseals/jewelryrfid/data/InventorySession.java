package com.packseals.jewelryrfid.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "inventory_sessions")
public class InventorySession {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long startedAt;
    public long endedAt;
    public String status = "OPEN";
    public int foundCount;
    public int missingCount;
    public int unexpectedCount;
    public int uniqueEpcCount;
    public int totalReadCount;
    public String categoryFilter;
    public String locationFilter;
}
