package com.packseals.jewelryrfid.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class JewelryDatabase_Impl extends JewelryDatabase {
  private volatile JewelryDao _jewelryDao;

  private volatile UserDao _userDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(8) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `jewelry_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `jewelleryId` TEXT, `sku` TEXT NOT NULL, `category` TEXT NOT NULL, `metalType` TEXT, `purity` TEXT NOT NULL, `location` TEXT NOT NULL, `photoPath` TEXT NOT NULL, `photoFileName` TEXT, `epc` TEXT, `tid` TEXT, `description` TEXT, `stockStatus` TEXT NOT NULL, `weightGrams` REAL NOT NULL, `grossWeightGrams` REAL NOT NULL, `netWeightGrams` REAL NOT NULL, `stoneWeightGrams` REAL NOT NULL, `price` REAL NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_jewelry_items_epc` ON `jewelry_items` (`epc`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_jewelry_items_sku` ON `jewelry_items` (`sku`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_jewelry_items_jewelleryId` ON `jewelry_items` (`jewelleryId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `inventory_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `startedAt` INTEGER NOT NULL, `endedAt` INTEGER NOT NULL, `status` TEXT, `foundCount` INTEGER NOT NULL, `missingCount` INTEGER NOT NULL, `unexpectedCount` INTEGER NOT NULL, `uniqueEpcCount` INTEGER NOT NULL, `totalReadCount` INTEGER NOT NULL, `categoryFilter` TEXT, `locationFilter` TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `inventory_observations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `epc` TEXT NOT NULL, `result` TEXT NOT NULL, `tid` TEXT, `rssi` INTEGER, `antennaId` INTEGER, `readCount` INTEGER NOT NULL, `observedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_observations_sessionId` ON `inventory_observations` (`sessionId`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_inventory_observations_sessionId_epc` ON `inventory_observations` (`sessionId`, `epc`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_users` (`username` TEXT NOT NULL, `passwordSalt` TEXT NOT NULL, `passwordHash` TEXT NOT NULL, `role` TEXT NOT NULL, PRIMARY KEY(`username`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `stock_movements` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `itemId` INTEGER NOT NULL, `sku` TEXT NOT NULL, `action` TEXT NOT NULL, `note` TEXT NOT NULL, `movedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `sales` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `itemId` INTEGER NOT NULL, `sku` TEXT NOT NULL, `customer` TEXT NOT NULL, `amount` REAL NOT NULL, `soldAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'e0ae2dc697a6b98f2bcbc7c6196450f5')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `jewelry_items`");
        db.execSQL("DROP TABLE IF EXISTS `inventory_sessions`");
        db.execSQL("DROP TABLE IF EXISTS `inventory_observations`");
        db.execSQL("DROP TABLE IF EXISTS `app_users`");
        db.execSQL("DROP TABLE IF EXISTS `stock_movements`");
        db.execSQL("DROP TABLE IF EXISTS `sales`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsJewelryItems = new HashMap<String, TableInfo.Column>(20);
        _columnsJewelryItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("jewelleryId", new TableInfo.Column("jewelleryId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("sku", new TableInfo.Column("sku", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("metalType", new TableInfo.Column("metalType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("purity", new TableInfo.Column("purity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("location", new TableInfo.Column("location", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("photoPath", new TableInfo.Column("photoPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("photoFileName", new TableInfo.Column("photoFileName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("epc", new TableInfo.Column("epc", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("tid", new TableInfo.Column("tid", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("description", new TableInfo.Column("description", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("stockStatus", new TableInfo.Column("stockStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("weightGrams", new TableInfo.Column("weightGrams", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("grossWeightGrams", new TableInfo.Column("grossWeightGrams", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("netWeightGrams", new TableInfo.Column("netWeightGrams", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("stoneWeightGrams", new TableInfo.Column("stoneWeightGrams", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("price", new TableInfo.Column("price", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJewelryItems.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysJewelryItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesJewelryItems = new HashSet<TableInfo.Index>(3);
        _indicesJewelryItems.add(new TableInfo.Index("index_jewelry_items_epc", true, Arrays.asList("epc"), Arrays.asList("ASC")));
        _indicesJewelryItems.add(new TableInfo.Index("index_jewelry_items_sku", true, Arrays.asList("sku"), Arrays.asList("ASC")));
        _indicesJewelryItems.add(new TableInfo.Index("index_jewelry_items_jewelleryId", true, Arrays.asList("jewelleryId"), Arrays.asList("ASC")));
        final TableInfo _infoJewelryItems = new TableInfo("jewelry_items", _columnsJewelryItems, _foreignKeysJewelryItems, _indicesJewelryItems);
        final TableInfo _existingJewelryItems = TableInfo.read(db, "jewelry_items");
        if (!_infoJewelryItems.equals(_existingJewelryItems)) {
          return new RoomOpenHelper.ValidationResult(false, "jewelry_items(com.packseals.jewelryrfid.data.JewelryItem).\n"
                  + " Expected:\n" + _infoJewelryItems + "\n"
                  + " Found:\n" + _existingJewelryItems);
        }
        final HashMap<String, TableInfo.Column> _columnsInventorySessions = new HashMap<String, TableInfo.Column>(11);
        _columnsInventorySessions.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventorySessions.put("startedAt", new TableInfo.Column("startedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventorySessions.put("endedAt", new TableInfo.Column("endedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventorySessions.put("status", new TableInfo.Column("status", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventorySessions.put("foundCount", new TableInfo.Column("foundCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventorySessions.put("missingCount", new TableInfo.Column("missingCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventorySessions.put("unexpectedCount", new TableInfo.Column("unexpectedCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventorySessions.put("uniqueEpcCount", new TableInfo.Column("uniqueEpcCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventorySessions.put("totalReadCount", new TableInfo.Column("totalReadCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventorySessions.put("categoryFilter", new TableInfo.Column("categoryFilter", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventorySessions.put("locationFilter", new TableInfo.Column("locationFilter", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysInventorySessions = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesInventorySessions = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoInventorySessions = new TableInfo("inventory_sessions", _columnsInventorySessions, _foreignKeysInventorySessions, _indicesInventorySessions);
        final TableInfo _existingInventorySessions = TableInfo.read(db, "inventory_sessions");
        if (!_infoInventorySessions.equals(_existingInventorySessions)) {
          return new RoomOpenHelper.ValidationResult(false, "inventory_sessions(com.packseals.jewelryrfid.data.InventorySession).\n"
                  + " Expected:\n" + _infoInventorySessions + "\n"
                  + " Found:\n" + _existingInventorySessions);
        }
        final HashMap<String, TableInfo.Column> _columnsInventoryObservations = new HashMap<String, TableInfo.Column>(9);
        _columnsInventoryObservations.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryObservations.put("sessionId", new TableInfo.Column("sessionId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryObservations.put("epc", new TableInfo.Column("epc", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryObservations.put("result", new TableInfo.Column("result", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryObservations.put("tid", new TableInfo.Column("tid", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryObservations.put("rssi", new TableInfo.Column("rssi", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryObservations.put("antennaId", new TableInfo.Column("antennaId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryObservations.put("readCount", new TableInfo.Column("readCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryObservations.put("observedAt", new TableInfo.Column("observedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysInventoryObservations = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesInventoryObservations = new HashSet<TableInfo.Index>(2);
        _indicesInventoryObservations.add(new TableInfo.Index("index_inventory_observations_sessionId", false, Arrays.asList("sessionId"), Arrays.asList("ASC")));
        _indicesInventoryObservations.add(new TableInfo.Index("index_inventory_observations_sessionId_epc", true, Arrays.asList("sessionId", "epc"), Arrays.asList("ASC", "ASC")));
        final TableInfo _infoInventoryObservations = new TableInfo("inventory_observations", _columnsInventoryObservations, _foreignKeysInventoryObservations, _indicesInventoryObservations);
        final TableInfo _existingInventoryObservations = TableInfo.read(db, "inventory_observations");
        if (!_infoInventoryObservations.equals(_existingInventoryObservations)) {
          return new RoomOpenHelper.ValidationResult(false, "inventory_observations(com.packseals.jewelryrfid.data.InventoryObservation).\n"
                  + " Expected:\n" + _infoInventoryObservations + "\n"
                  + " Found:\n" + _existingInventoryObservations);
        }
        final HashMap<String, TableInfo.Column> _columnsAppUsers = new HashMap<String, TableInfo.Column>(4);
        _columnsAppUsers.put("username", new TableInfo.Column("username", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("passwordSalt", new TableInfo.Column("passwordSalt", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("passwordHash", new TableInfo.Column("passwordHash", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("role", new TableInfo.Column("role", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppUsers = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppUsers = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAppUsers = new TableInfo("app_users", _columnsAppUsers, _foreignKeysAppUsers, _indicesAppUsers);
        final TableInfo _existingAppUsers = TableInfo.read(db, "app_users");
        if (!_infoAppUsers.equals(_existingAppUsers)) {
          return new RoomOpenHelper.ValidationResult(false, "app_users(com.packseals.jewelryrfid.data.AppUser).\n"
                  + " Expected:\n" + _infoAppUsers + "\n"
                  + " Found:\n" + _existingAppUsers);
        }
        final HashMap<String, TableInfo.Column> _columnsStockMovements = new HashMap<String, TableInfo.Column>(6);
        _columnsStockMovements.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockMovements.put("itemId", new TableInfo.Column("itemId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockMovements.put("sku", new TableInfo.Column("sku", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockMovements.put("action", new TableInfo.Column("action", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockMovements.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockMovements.put("movedAt", new TableInfo.Column("movedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysStockMovements = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesStockMovements = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoStockMovements = new TableInfo("stock_movements", _columnsStockMovements, _foreignKeysStockMovements, _indicesStockMovements);
        final TableInfo _existingStockMovements = TableInfo.read(db, "stock_movements");
        if (!_infoStockMovements.equals(_existingStockMovements)) {
          return new RoomOpenHelper.ValidationResult(false, "stock_movements(com.packseals.jewelryrfid.data.StockMovement).\n"
                  + " Expected:\n" + _infoStockMovements + "\n"
                  + " Found:\n" + _existingStockMovements);
        }
        final HashMap<String, TableInfo.Column> _columnsSales = new HashMap<String, TableInfo.Column>(6);
        _columnsSales.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSales.put("itemId", new TableInfo.Column("itemId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSales.put("sku", new TableInfo.Column("sku", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSales.put("customer", new TableInfo.Column("customer", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSales.put("amount", new TableInfo.Column("amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSales.put("soldAt", new TableInfo.Column("soldAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSales = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSales = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSales = new TableInfo("sales", _columnsSales, _foreignKeysSales, _indicesSales);
        final TableInfo _existingSales = TableInfo.read(db, "sales");
        if (!_infoSales.equals(_existingSales)) {
          return new RoomOpenHelper.ValidationResult(false, "sales(com.packseals.jewelryrfid.data.SaleRecord).\n"
                  + " Expected:\n" + _infoSales + "\n"
                  + " Found:\n" + _existingSales);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "e0ae2dc697a6b98f2bcbc7c6196450f5", "b639642172ffa1528006dbc1dc00c8f6");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "jewelry_items","inventory_sessions","inventory_observations","app_users","stock_movements","sales");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `jewelry_items`");
      _db.execSQL("DELETE FROM `inventory_sessions`");
      _db.execSQL("DELETE FROM `inventory_observations`");
      _db.execSQL("DELETE FROM `app_users`");
      _db.execSQL("DELETE FROM `stock_movements`");
      _db.execSQL("DELETE FROM `sales`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(JewelryDao.class, JewelryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(UserDao.class, UserDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public JewelryDao jewelryDao() {
    if (_jewelryDao != null) {
      return _jewelryDao;
    } else {
      synchronized(this) {
        if(_jewelryDao == null) {
          _jewelryDao = new JewelryDao_Impl(this);
        }
        return _jewelryDao;
      }
    }
  }

  @Override
  public UserDao userDao() {
    if (_userDao != null) {
      return _userDao;
    } else {
      synchronized(this) {
        if(_userDao == null) {
          _userDao = new UserDao_Impl(this);
        }
        return _userDao;
      }
    }
  }
}
