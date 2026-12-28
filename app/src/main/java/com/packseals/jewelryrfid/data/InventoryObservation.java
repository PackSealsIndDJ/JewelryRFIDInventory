package com.packseals.jewelryrfid.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "inventory_observations",
        indices = {@Index("sessionId"), @Index(value = {"sessionId", "epc"}, unique = true)})
public class InventoryObservation {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long sessionId;
    @NonNull
    public String epc = "";
    @NonNull
    public String result = "";
    public String tid;
    public Integer rssi;
    public Integer antennaId;
    public int readCount = 1;
    public long observedAt;
}
