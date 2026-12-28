package com.packseals.jewelryrfid.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.migration.Migration;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {JewelryItem.class, InventorySession.class,
        InventoryObservation.class, AppUser.class, StockMovement.class, SaleRecord.class},
        version = 8, exportSchema = false)
public abstract class JewelryDatabase extends RoomDatabase {
    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE jewelry_items ADD COLUMN photoPath TEXT NOT NULL DEFAULT ''");
        }
    };
    private static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE inventory_sessions "
                    + "ADD COLUMN uniqueEpcCount INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE inventory_sessions "
                    + "ADD COLUMN totalReadCount INTEGER NOT NULL DEFAULT 0");
        }
    };
    private static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE jewelry_items ADD COLUMN jewelleryId TEXT");
            database.execSQL("ALTER TABLE jewelry_items ADD COLUMN metalType TEXT");
            database.execSQL("ALTER TABLE jewelry_items ADD COLUMN tid TEXT");
            database.execSQL("ALTER TABLE jewelry_items ADD COLUMN description TEXT");
            database.execSQL("ALTER TABLE jewelry_items ADD COLUMN grossWeightGrams REAL NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE jewelry_items ADD COLUMN netWeightGrams REAL NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE jewelry_items ADD COLUMN stoneWeightGrams REAL NOT NULL DEFAULT 0");
            database.execSQL("CREATE UNIQUE INDEX index_jewelry_items_jewelleryId "
                    + "ON jewelry_items(jewelleryId)");
        }
    };
    private static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE inventory_observations ADD COLUMN tid TEXT");
            database.execSQL("ALTER TABLE inventory_observations ADD COLUMN rssi INTEGER");
            database.execSQL("ALTER TABLE inventory_observations ADD COLUMN antennaId INTEGER");
        }
    };
    private static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE inventory_sessions ADD COLUMN categoryFilter TEXT");
            database.execSQL("ALTER TABLE inventory_sessions ADD COLUMN locationFilter TEXT");
        }
    };
    private static final Migration MIGRATION_7_8 = new Migration(7, 8) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE jewelry_items ADD COLUMN photoFileName TEXT");
        }
    };
    private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE inventory_observations "
                    + "ADD COLUMN readCount INTEGER NOT NULL DEFAULT 1");
        }
    };

    private static volatile JewelryDatabase instance;

    public abstract JewelryDao jewelryDao();
    public abstract UserDao userDao();

    public static JewelryDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (JewelryDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            JewelryDatabase.class, "jewelry_inventory.db")
                            .addMigrations(MIGRATION_1_2)
                            .addMigrations(MIGRATION_2_3)
                            .addMigrations(MIGRATION_3_4)
                            .addMigrations(MIGRATION_4_5)
                            .addMigrations(MIGRATION_5_6)
                            .addMigrations(MIGRATION_6_7)
                            .addMigrations(MIGRATION_7_8)
                            .build();
                }
            }
        }
        return instance;
    }
}
