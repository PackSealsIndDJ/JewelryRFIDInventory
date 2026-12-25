package com.packseals.jewelryrfid.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {JewelryItem.class, InventorySession.class,
        InventoryObservation.class, AppUser.class, StockMovement.class, SaleRecord.class},
        version = 1, exportSchema = false)
public abstract class JewelryDatabase extends RoomDatabase {
    private static volatile JewelryDatabase instance;

    public abstract JewelryDao jewelryDao();
    public abstract UserDao userDao();

    public static JewelryDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (JewelryDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            JewelryDatabase.class, "jewelry_inventory.db").build();
                }
            }
        }
        return instance;
    }
}
