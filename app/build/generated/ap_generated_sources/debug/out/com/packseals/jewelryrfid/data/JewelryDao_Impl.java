package com.packseals.jewelryrfid.data;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class JewelryDao_Impl implements JewelryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<JewelryItem> __insertionAdapterOfJewelryItem;

  private final EntityInsertionAdapter<InventorySession> __insertionAdapterOfInventorySession;

  private final EntityInsertionAdapter<InventoryObservation> __insertionAdapterOfInventoryObservation;

  private final EntityInsertionAdapter<StockMovement> __insertionAdapterOfStockMovement;

  private final EntityInsertionAdapter<SaleRecord> __insertionAdapterOfSaleRecord;

  private final EntityDeletionOrUpdateAdapter<JewelryItem> __deletionAdapterOfJewelryItem;

  private final EntityDeletionOrUpdateAdapter<JewelryItem> __updateAdapterOfJewelryItem;

  private final EntityDeletionOrUpdateAdapter<InventorySession> __updateAdapterOfInventorySession;

  private final EntityDeletionOrUpdateAdapter<InventoryObservation> __updateAdapterOfInventoryObservation;

  private final SharedSQLiteStatement __preparedStmtOfClearObservations;

  public JewelryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfJewelryItem = new EntityInsertionAdapter<JewelryItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `jewelry_items` (`id`,`name`,`jewelleryId`,`sku`,`category`,`metalType`,`purity`,`location`,`photoPath`,`photoFileName`,`epc`,`tid`,`description`,`stockStatus`,`weightGrams`,`grossWeightGrams`,`netWeightGrams`,`stoneWeightGrams`,`price`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final JewelryItem entity) {
        statement.bindLong(1, entity.id);
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.jewelleryId == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.jewelleryId);
        }
        if (entity.sku == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.sku);
        }
        if (entity.category == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.category);
        }
        if (entity.metalType == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.metalType);
        }
        if (entity.purity == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.purity);
        }
        if (entity.location == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.location);
        }
        if (entity.photoPath == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.photoPath);
        }
        if (entity.photoFileName == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.photoFileName);
        }
        if (entity.epc == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.epc);
        }
        if (entity.tid == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.tid);
        }
        if (entity.description == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.description);
        }
        if (entity.stockStatus == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.stockStatus);
        }
        statement.bindDouble(15, entity.weightGrams);
        statement.bindDouble(16, entity.grossWeightGrams);
        statement.bindDouble(17, entity.netWeightGrams);
        statement.bindDouble(18, entity.stoneWeightGrams);
        statement.bindDouble(19, entity.price);
        statement.bindLong(20, entity.createdAt);
      }
    };
    this.__insertionAdapterOfInventorySession = new EntityInsertionAdapter<InventorySession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `inventory_sessions` (`id`,`startedAt`,`endedAt`,`status`,`foundCount`,`missingCount`,`unexpectedCount`,`uniqueEpcCount`,`totalReadCount`,`categoryFilter`,`locationFilter`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final InventorySession entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.startedAt);
        statement.bindLong(3, entity.endedAt);
        if (entity.status == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.status);
        }
        statement.bindLong(5, entity.foundCount);
        statement.bindLong(6, entity.missingCount);
        statement.bindLong(7, entity.unexpectedCount);
        statement.bindLong(8, entity.uniqueEpcCount);
        statement.bindLong(9, entity.totalReadCount);
        if (entity.categoryFilter == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.categoryFilter);
        }
        if (entity.locationFilter == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.locationFilter);
        }
      }
    };
    this.__insertionAdapterOfInventoryObservation = new EntityInsertionAdapter<InventoryObservation>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `inventory_observations` (`id`,`sessionId`,`epc`,`result`,`tid`,`rssi`,`antennaId`,`readCount`,`observedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final InventoryObservation entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.sessionId);
        if (entity.epc == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.epc);
        }
        if (entity.result == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.result);
        }
        if (entity.tid == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.tid);
        }
        if (entity.rssi == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.rssi);
        }
        if (entity.antennaId == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.antennaId);
        }
        statement.bindLong(8, entity.readCount);
        statement.bindLong(9, entity.observedAt);
      }
    };
    this.__insertionAdapterOfStockMovement = new EntityInsertionAdapter<StockMovement>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `stock_movements` (`id`,`itemId`,`sku`,`action`,`note`,`movedAt`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final StockMovement entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.itemId);
        if (entity.sku == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.sku);
        }
        if (entity.action == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.action);
        }
        if (entity.note == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.note);
        }
        statement.bindLong(6, entity.movedAt);
      }
    };
    this.__insertionAdapterOfSaleRecord = new EntityInsertionAdapter<SaleRecord>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `sales` (`id`,`itemId`,`sku`,`customer`,`amount`,`soldAt`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final SaleRecord entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.itemId);
        if (entity.sku == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.sku);
        }
        if (entity.customer == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.customer);
        }
        statement.bindDouble(5, entity.amount);
        statement.bindLong(6, entity.soldAt);
      }
    };
    this.__deletionAdapterOfJewelryItem = new EntityDeletionOrUpdateAdapter<JewelryItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `jewelry_items` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final JewelryItem entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfJewelryItem = new EntityDeletionOrUpdateAdapter<JewelryItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `jewelry_items` SET `id` = ?,`name` = ?,`jewelleryId` = ?,`sku` = ?,`category` = ?,`metalType` = ?,`purity` = ?,`location` = ?,`photoPath` = ?,`photoFileName` = ?,`epc` = ?,`tid` = ?,`description` = ?,`stockStatus` = ?,`weightGrams` = ?,`grossWeightGrams` = ?,`netWeightGrams` = ?,`stoneWeightGrams` = ?,`price` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final JewelryItem entity) {
        statement.bindLong(1, entity.id);
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.jewelleryId == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.jewelleryId);
        }
        if (entity.sku == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.sku);
        }
        if (entity.category == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.category);
        }
        if (entity.metalType == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.metalType);
        }
        if (entity.purity == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.purity);
        }
        if (entity.location == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.location);
        }
        if (entity.photoPath == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.photoPath);
        }
        if (entity.photoFileName == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.photoFileName);
        }
        if (entity.epc == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.epc);
        }
        if (entity.tid == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.tid);
        }
        if (entity.description == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.description);
        }
        if (entity.stockStatus == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.stockStatus);
        }
        statement.bindDouble(15, entity.weightGrams);
        statement.bindDouble(16, entity.grossWeightGrams);
        statement.bindDouble(17, entity.netWeightGrams);
        statement.bindDouble(18, entity.stoneWeightGrams);
        statement.bindDouble(19, entity.price);
        statement.bindLong(20, entity.createdAt);
        statement.bindLong(21, entity.id);
      }
    };
    this.__updateAdapterOfInventorySession = new EntityDeletionOrUpdateAdapter<InventorySession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `inventory_sessions` SET `id` = ?,`startedAt` = ?,`endedAt` = ?,`status` = ?,`foundCount` = ?,`missingCount` = ?,`unexpectedCount` = ?,`uniqueEpcCount` = ?,`totalReadCount` = ?,`categoryFilter` = ?,`locationFilter` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final InventorySession entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.startedAt);
        statement.bindLong(3, entity.endedAt);
        if (entity.status == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.status);
        }
        statement.bindLong(5, entity.foundCount);
        statement.bindLong(6, entity.missingCount);
        statement.bindLong(7, entity.unexpectedCount);
        statement.bindLong(8, entity.uniqueEpcCount);
        statement.bindLong(9, entity.totalReadCount);
        if (entity.categoryFilter == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.categoryFilter);
        }
        if (entity.locationFilter == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.locationFilter);
        }
        statement.bindLong(12, entity.id);
      }
    };
    this.__updateAdapterOfInventoryObservation = new EntityDeletionOrUpdateAdapter<InventoryObservation>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `inventory_observations` SET `id` = ?,`sessionId` = ?,`epc` = ?,`result` = ?,`tid` = ?,`rssi` = ?,`antennaId` = ?,`readCount` = ?,`observedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final InventoryObservation entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.sessionId);
        if (entity.epc == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.epc);
        }
        if (entity.result == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.result);
        }
        if (entity.tid == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.tid);
        }
        if (entity.rssi == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.rssi);
        }
        if (entity.antennaId == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.antennaId);
        }
        statement.bindLong(8, entity.readCount);
        statement.bindLong(9, entity.observedAt);
        statement.bindLong(10, entity.id);
      }
    };
    this.__preparedStmtOfClearObservations = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM inventory_observations WHERE sessionId = ?";
        return _query;
      }
    };
  }

  @Override
  public long insertItem(final JewelryItem item) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfJewelryItem.insertAndReturnId(item);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public List<Long> insertItems(final List<JewelryItem> items) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final List<Long> _result = __insertionAdapterOfJewelryItem.insertAndReturnIdsList(items);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long insertSession(final InventorySession session) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfInventorySession.insertAndReturnId(session);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long insertObservation(final InventoryObservation observation) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfInventoryObservation.insertAndReturnId(observation);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public List<Long> insertObservations(final List<InventoryObservation> observations) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final List<Long> _result = __insertionAdapterOfInventoryObservation.insertAndReturnIdsList(observations);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long insertMovement(final StockMovement movement) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfStockMovement.insertAndReturnId(movement);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long insertSale(final SaleRecord sale) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfSaleRecord.insertAndReturnId(sale);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteItem(final JewelryItem item) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfJewelryItem.handle(item);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateItem(final JewelryItem item) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfJewelryItem.handle(item);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateSession(final InventorySession session) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfInventorySession.handle(session);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateObservation(final InventoryObservation observation) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfInventoryObservation.handle(observation);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void applyMovement(final JewelryItem item, final StockMovement movement) {
    __db.beginTransaction();
    try {
      JewelryDao.super.applyMovement(item, movement);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void recordSale(final JewelryItem item, final SaleRecord sale) {
    __db.beginTransaction();
    try {
      JewelryDao.super.recordSale(item, sale);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void closeSession(final InventorySession session,
      final List<InventoryObservation> missing) {
    __db.beginTransaction();
    try {
      JewelryDao.super.closeSession(session, missing);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void clearObservations(final long sessionId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfClearObservations.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, sessionId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfClearObservations.release(_stmt);
    }
  }

  @Override
  public LiveData<List<JewelryItem>> observeItems() {
    final String _sql = "SELECT * FROM jewelry_items ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"jewelry_items"}, false, new Callable<List<JewelryItem>>() {
      @Override
      @Nullable
      public List<JewelryItem> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfJewelleryId = CursorUtil.getColumnIndexOrThrow(_cursor, "jewelleryId");
          final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfMetalType = CursorUtil.getColumnIndexOrThrow(_cursor, "metalType");
          final int _cursorIndexOfPurity = CursorUtil.getColumnIndexOrThrow(_cursor, "purity");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
          final int _cursorIndexOfPhotoFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "photoFileName");
          final int _cursorIndexOfEpc = CursorUtil.getColumnIndexOrThrow(_cursor, "epc");
          final int _cursorIndexOfTid = CursorUtil.getColumnIndexOrThrow(_cursor, "tid");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfStockStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "stockStatus");
          final int _cursorIndexOfWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "weightGrams");
          final int _cursorIndexOfGrossWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "grossWeightGrams");
          final int _cursorIndexOfNetWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "netWeightGrams");
          final int _cursorIndexOfStoneWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "stoneWeightGrams");
          final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<JewelryItem> _result = new ArrayList<JewelryItem>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final JewelryItem _item;
            _item = new JewelryItem();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfJewelleryId)) {
              _item.jewelleryId = null;
            } else {
              _item.jewelleryId = _cursor.getString(_cursorIndexOfJewelleryId);
            }
            if (_cursor.isNull(_cursorIndexOfSku)) {
              _item.sku = null;
            } else {
              _item.sku = _cursor.getString(_cursorIndexOfSku);
            }
            if (_cursor.isNull(_cursorIndexOfCategory)) {
              _item.category = null;
            } else {
              _item.category = _cursor.getString(_cursorIndexOfCategory);
            }
            if (_cursor.isNull(_cursorIndexOfMetalType)) {
              _item.metalType = null;
            } else {
              _item.metalType = _cursor.getString(_cursorIndexOfMetalType);
            }
            if (_cursor.isNull(_cursorIndexOfPurity)) {
              _item.purity = null;
            } else {
              _item.purity = _cursor.getString(_cursorIndexOfPurity);
            }
            if (_cursor.isNull(_cursorIndexOfLocation)) {
              _item.location = null;
            } else {
              _item.location = _cursor.getString(_cursorIndexOfLocation);
            }
            if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
              _item.photoPath = null;
            } else {
              _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
            }
            if (_cursor.isNull(_cursorIndexOfPhotoFileName)) {
              _item.photoFileName = null;
            } else {
              _item.photoFileName = _cursor.getString(_cursorIndexOfPhotoFileName);
            }
            if (_cursor.isNull(_cursorIndexOfEpc)) {
              _item.epc = null;
            } else {
              _item.epc = _cursor.getString(_cursorIndexOfEpc);
            }
            if (_cursor.isNull(_cursorIndexOfTid)) {
              _item.tid = null;
            } else {
              _item.tid = _cursor.getString(_cursorIndexOfTid);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfStockStatus)) {
              _item.stockStatus = null;
            } else {
              _item.stockStatus = _cursor.getString(_cursorIndexOfStockStatus);
            }
            _item.weightGrams = _cursor.getDouble(_cursorIndexOfWeightGrams);
            _item.grossWeightGrams = _cursor.getDouble(_cursorIndexOfGrossWeightGrams);
            _item.netWeightGrams = _cursor.getDouble(_cursorIndexOfNetWeightGrams);
            _item.stoneWeightGrams = _cursor.getDouble(_cursorIndexOfStoneWeightGrams);
            _item.price = _cursor.getDouble(_cursorIndexOfPrice);
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public List<JewelryItem> getItems() {
    final String _sql = "SELECT * FROM jewelry_items ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfJewelleryId = CursorUtil.getColumnIndexOrThrow(_cursor, "jewelleryId");
      final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
      final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
      final int _cursorIndexOfMetalType = CursorUtil.getColumnIndexOrThrow(_cursor, "metalType");
      final int _cursorIndexOfPurity = CursorUtil.getColumnIndexOrThrow(_cursor, "purity");
      final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfPhotoFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "photoFileName");
      final int _cursorIndexOfEpc = CursorUtil.getColumnIndexOrThrow(_cursor, "epc");
      final int _cursorIndexOfTid = CursorUtil.getColumnIndexOrThrow(_cursor, "tid");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfStockStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "stockStatus");
      final int _cursorIndexOfWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "weightGrams");
      final int _cursorIndexOfGrossWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "grossWeightGrams");
      final int _cursorIndexOfNetWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "netWeightGrams");
      final int _cursorIndexOfStoneWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "stoneWeightGrams");
      final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final List<JewelryItem> _result = new ArrayList<JewelryItem>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final JewelryItem _item;
        _item = new JewelryItem();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfName)) {
          _item.name = null;
        } else {
          _item.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfJewelleryId)) {
          _item.jewelleryId = null;
        } else {
          _item.jewelleryId = _cursor.getString(_cursorIndexOfJewelleryId);
        }
        if (_cursor.isNull(_cursorIndexOfSku)) {
          _item.sku = null;
        } else {
          _item.sku = _cursor.getString(_cursorIndexOfSku);
        }
        if (_cursor.isNull(_cursorIndexOfCategory)) {
          _item.category = null;
        } else {
          _item.category = _cursor.getString(_cursorIndexOfCategory);
        }
        if (_cursor.isNull(_cursorIndexOfMetalType)) {
          _item.metalType = null;
        } else {
          _item.metalType = _cursor.getString(_cursorIndexOfMetalType);
        }
        if (_cursor.isNull(_cursorIndexOfPurity)) {
          _item.purity = null;
        } else {
          _item.purity = _cursor.getString(_cursorIndexOfPurity);
        }
        if (_cursor.isNull(_cursorIndexOfLocation)) {
          _item.location = null;
        } else {
          _item.location = _cursor.getString(_cursorIndexOfLocation);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _item.photoPath = null;
        } else {
          _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoFileName)) {
          _item.photoFileName = null;
        } else {
          _item.photoFileName = _cursor.getString(_cursorIndexOfPhotoFileName);
        }
        if (_cursor.isNull(_cursorIndexOfEpc)) {
          _item.epc = null;
        } else {
          _item.epc = _cursor.getString(_cursorIndexOfEpc);
        }
        if (_cursor.isNull(_cursorIndexOfTid)) {
          _item.tid = null;
        } else {
          _item.tid = _cursor.getString(_cursorIndexOfTid);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _item.description = null;
        } else {
          _item.description = _cursor.getString(_cursorIndexOfDescription);
        }
        if (_cursor.isNull(_cursorIndexOfStockStatus)) {
          _item.stockStatus = null;
        } else {
          _item.stockStatus = _cursor.getString(_cursorIndexOfStockStatus);
        }
        _item.weightGrams = _cursor.getDouble(_cursorIndexOfWeightGrams);
        _item.grossWeightGrams = _cursor.getDouble(_cursorIndexOfGrossWeightGrams);
        _item.netWeightGrams = _cursor.getDouble(_cursorIndexOfNetWeightGrams);
        _item.stoneWeightGrams = _cursor.getDouble(_cursorIndexOfStoneWeightGrams);
        _item.price = _cursor.getDouble(_cursorIndexOfPrice);
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public JewelryItem findByEpc(final String epc) {
    final String _sql = "SELECT * FROM jewelry_items WHERE epc = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (epc == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, epc);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfJewelleryId = CursorUtil.getColumnIndexOrThrow(_cursor, "jewelleryId");
      final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
      final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
      final int _cursorIndexOfMetalType = CursorUtil.getColumnIndexOrThrow(_cursor, "metalType");
      final int _cursorIndexOfPurity = CursorUtil.getColumnIndexOrThrow(_cursor, "purity");
      final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfPhotoFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "photoFileName");
      final int _cursorIndexOfEpc = CursorUtil.getColumnIndexOrThrow(_cursor, "epc");
      final int _cursorIndexOfTid = CursorUtil.getColumnIndexOrThrow(_cursor, "tid");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfStockStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "stockStatus");
      final int _cursorIndexOfWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "weightGrams");
      final int _cursorIndexOfGrossWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "grossWeightGrams");
      final int _cursorIndexOfNetWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "netWeightGrams");
      final int _cursorIndexOfStoneWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "stoneWeightGrams");
      final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final JewelryItem _result;
      if (_cursor.moveToFirst()) {
        _result = new JewelryItem();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfJewelleryId)) {
          _result.jewelleryId = null;
        } else {
          _result.jewelleryId = _cursor.getString(_cursorIndexOfJewelleryId);
        }
        if (_cursor.isNull(_cursorIndexOfSku)) {
          _result.sku = null;
        } else {
          _result.sku = _cursor.getString(_cursorIndexOfSku);
        }
        if (_cursor.isNull(_cursorIndexOfCategory)) {
          _result.category = null;
        } else {
          _result.category = _cursor.getString(_cursorIndexOfCategory);
        }
        if (_cursor.isNull(_cursorIndexOfMetalType)) {
          _result.metalType = null;
        } else {
          _result.metalType = _cursor.getString(_cursorIndexOfMetalType);
        }
        if (_cursor.isNull(_cursorIndexOfPurity)) {
          _result.purity = null;
        } else {
          _result.purity = _cursor.getString(_cursorIndexOfPurity);
        }
        if (_cursor.isNull(_cursorIndexOfLocation)) {
          _result.location = null;
        } else {
          _result.location = _cursor.getString(_cursorIndexOfLocation);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _result.photoPath = null;
        } else {
          _result.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoFileName)) {
          _result.photoFileName = null;
        } else {
          _result.photoFileName = _cursor.getString(_cursorIndexOfPhotoFileName);
        }
        if (_cursor.isNull(_cursorIndexOfEpc)) {
          _result.epc = null;
        } else {
          _result.epc = _cursor.getString(_cursorIndexOfEpc);
        }
        if (_cursor.isNull(_cursorIndexOfTid)) {
          _result.tid = null;
        } else {
          _result.tid = _cursor.getString(_cursorIndexOfTid);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _result.description = null;
        } else {
          _result.description = _cursor.getString(_cursorIndexOfDescription);
        }
        if (_cursor.isNull(_cursorIndexOfStockStatus)) {
          _result.stockStatus = null;
        } else {
          _result.stockStatus = _cursor.getString(_cursorIndexOfStockStatus);
        }
        _result.weightGrams = _cursor.getDouble(_cursorIndexOfWeightGrams);
        _result.grossWeightGrams = _cursor.getDouble(_cursorIndexOfGrossWeightGrams);
        _result.netWeightGrams = _cursor.getDouble(_cursorIndexOfNetWeightGrams);
        _result.stoneWeightGrams = _cursor.getDouble(_cursorIndexOfStoneWeightGrams);
        _result.price = _cursor.getDouble(_cursorIndexOfPrice);
        _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public JewelryItem findBySku(final String sku) {
    final String _sql = "SELECT * FROM jewelry_items WHERE sku = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (sku == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, sku);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfJewelleryId = CursorUtil.getColumnIndexOrThrow(_cursor, "jewelleryId");
      final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
      final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
      final int _cursorIndexOfMetalType = CursorUtil.getColumnIndexOrThrow(_cursor, "metalType");
      final int _cursorIndexOfPurity = CursorUtil.getColumnIndexOrThrow(_cursor, "purity");
      final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfPhotoFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "photoFileName");
      final int _cursorIndexOfEpc = CursorUtil.getColumnIndexOrThrow(_cursor, "epc");
      final int _cursorIndexOfTid = CursorUtil.getColumnIndexOrThrow(_cursor, "tid");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfStockStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "stockStatus");
      final int _cursorIndexOfWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "weightGrams");
      final int _cursorIndexOfGrossWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "grossWeightGrams");
      final int _cursorIndexOfNetWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "netWeightGrams");
      final int _cursorIndexOfStoneWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "stoneWeightGrams");
      final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final JewelryItem _result;
      if (_cursor.moveToFirst()) {
        _result = new JewelryItem();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfJewelleryId)) {
          _result.jewelleryId = null;
        } else {
          _result.jewelleryId = _cursor.getString(_cursorIndexOfJewelleryId);
        }
        if (_cursor.isNull(_cursorIndexOfSku)) {
          _result.sku = null;
        } else {
          _result.sku = _cursor.getString(_cursorIndexOfSku);
        }
        if (_cursor.isNull(_cursorIndexOfCategory)) {
          _result.category = null;
        } else {
          _result.category = _cursor.getString(_cursorIndexOfCategory);
        }
        if (_cursor.isNull(_cursorIndexOfMetalType)) {
          _result.metalType = null;
        } else {
          _result.metalType = _cursor.getString(_cursorIndexOfMetalType);
        }
        if (_cursor.isNull(_cursorIndexOfPurity)) {
          _result.purity = null;
        } else {
          _result.purity = _cursor.getString(_cursorIndexOfPurity);
        }
        if (_cursor.isNull(_cursorIndexOfLocation)) {
          _result.location = null;
        } else {
          _result.location = _cursor.getString(_cursorIndexOfLocation);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _result.photoPath = null;
        } else {
          _result.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoFileName)) {
          _result.photoFileName = null;
        } else {
          _result.photoFileName = _cursor.getString(_cursorIndexOfPhotoFileName);
        }
        if (_cursor.isNull(_cursorIndexOfEpc)) {
          _result.epc = null;
        } else {
          _result.epc = _cursor.getString(_cursorIndexOfEpc);
        }
        if (_cursor.isNull(_cursorIndexOfTid)) {
          _result.tid = null;
        } else {
          _result.tid = _cursor.getString(_cursorIndexOfTid);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _result.description = null;
        } else {
          _result.description = _cursor.getString(_cursorIndexOfDescription);
        }
        if (_cursor.isNull(_cursorIndexOfStockStatus)) {
          _result.stockStatus = null;
        } else {
          _result.stockStatus = _cursor.getString(_cursorIndexOfStockStatus);
        }
        _result.weightGrams = _cursor.getDouble(_cursorIndexOfWeightGrams);
        _result.grossWeightGrams = _cursor.getDouble(_cursorIndexOfGrossWeightGrams);
        _result.netWeightGrams = _cursor.getDouble(_cursorIndexOfNetWeightGrams);
        _result.stoneWeightGrams = _cursor.getDouble(_cursorIndexOfStoneWeightGrams);
        _result.price = _cursor.getDouble(_cursorIndexOfPrice);
        _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public JewelryItem findByJewelleryId(final String jewelleryId) {
    final String _sql = "SELECT * FROM jewelry_items WHERE jewelleryId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (jewelleryId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, jewelleryId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfJewelleryId = CursorUtil.getColumnIndexOrThrow(_cursor, "jewelleryId");
      final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
      final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
      final int _cursorIndexOfMetalType = CursorUtil.getColumnIndexOrThrow(_cursor, "metalType");
      final int _cursorIndexOfPurity = CursorUtil.getColumnIndexOrThrow(_cursor, "purity");
      final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfPhotoFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "photoFileName");
      final int _cursorIndexOfEpc = CursorUtil.getColumnIndexOrThrow(_cursor, "epc");
      final int _cursorIndexOfTid = CursorUtil.getColumnIndexOrThrow(_cursor, "tid");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfStockStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "stockStatus");
      final int _cursorIndexOfWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "weightGrams");
      final int _cursorIndexOfGrossWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "grossWeightGrams");
      final int _cursorIndexOfNetWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "netWeightGrams");
      final int _cursorIndexOfStoneWeightGrams = CursorUtil.getColumnIndexOrThrow(_cursor, "stoneWeightGrams");
      final int _cursorIndexOfPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "price");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final JewelryItem _result;
      if (_cursor.moveToFirst()) {
        _result = new JewelryItem();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfJewelleryId)) {
          _result.jewelleryId = null;
        } else {
          _result.jewelleryId = _cursor.getString(_cursorIndexOfJewelleryId);
        }
        if (_cursor.isNull(_cursorIndexOfSku)) {
          _result.sku = null;
        } else {
          _result.sku = _cursor.getString(_cursorIndexOfSku);
        }
        if (_cursor.isNull(_cursorIndexOfCategory)) {
          _result.category = null;
        } else {
          _result.category = _cursor.getString(_cursorIndexOfCategory);
        }
        if (_cursor.isNull(_cursorIndexOfMetalType)) {
          _result.metalType = null;
        } else {
          _result.metalType = _cursor.getString(_cursorIndexOfMetalType);
        }
        if (_cursor.isNull(_cursorIndexOfPurity)) {
          _result.purity = null;
        } else {
          _result.purity = _cursor.getString(_cursorIndexOfPurity);
        }
        if (_cursor.isNull(_cursorIndexOfLocation)) {
          _result.location = null;
        } else {
          _result.location = _cursor.getString(_cursorIndexOfLocation);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _result.photoPath = null;
        } else {
          _result.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoFileName)) {
          _result.photoFileName = null;
        } else {
          _result.photoFileName = _cursor.getString(_cursorIndexOfPhotoFileName);
        }
        if (_cursor.isNull(_cursorIndexOfEpc)) {
          _result.epc = null;
        } else {
          _result.epc = _cursor.getString(_cursorIndexOfEpc);
        }
        if (_cursor.isNull(_cursorIndexOfTid)) {
          _result.tid = null;
        } else {
          _result.tid = _cursor.getString(_cursorIndexOfTid);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _result.description = null;
        } else {
          _result.description = _cursor.getString(_cursorIndexOfDescription);
        }
        if (_cursor.isNull(_cursorIndexOfStockStatus)) {
          _result.stockStatus = null;
        } else {
          _result.stockStatus = _cursor.getString(_cursorIndexOfStockStatus);
        }
        _result.weightGrams = _cursor.getDouble(_cursorIndexOfWeightGrams);
        _result.grossWeightGrams = _cursor.getDouble(_cursorIndexOfGrossWeightGrams);
        _result.netWeightGrams = _cursor.getDouble(_cursorIndexOfNetWeightGrams);
        _result.stoneWeightGrams = _cursor.getDouble(_cursorIndexOfStoneWeightGrams);
        _result.price = _cursor.getDouble(_cursorIndexOfPrice);
        _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<Integer> observeItemCount() {
    final String _sql = "SELECT COUNT(*) FROM jewelry_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"jewelry_items"}, false, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<Integer> observeTaggedCount() {
    final String _sql = "SELECT COUNT(*) FROM jewelry_items WHERE epc IS NOT NULL AND epc != ''";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"jewelry_items"}, false, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public InventoryObservation findObservation(final long sessionId, final String epc) {
    final String _sql = "SELECT * FROM inventory_observations WHERE sessionId = ? AND epc = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    _argIndex = 2;
    if (epc == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, epc);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfEpc = CursorUtil.getColumnIndexOrThrow(_cursor, "epc");
      final int _cursorIndexOfResult = CursorUtil.getColumnIndexOrThrow(_cursor, "result");
      final int _cursorIndexOfTid = CursorUtil.getColumnIndexOrThrow(_cursor, "tid");
      final int _cursorIndexOfRssi = CursorUtil.getColumnIndexOrThrow(_cursor, "rssi");
      final int _cursorIndexOfAntennaId = CursorUtil.getColumnIndexOrThrow(_cursor, "antennaId");
      final int _cursorIndexOfReadCount = CursorUtil.getColumnIndexOrThrow(_cursor, "readCount");
      final int _cursorIndexOfObservedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "observedAt");
      final InventoryObservation _result;
      if (_cursor.moveToFirst()) {
        _result = new InventoryObservation();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        _result.sessionId = _cursor.getLong(_cursorIndexOfSessionId);
        if (_cursor.isNull(_cursorIndexOfEpc)) {
          _result.epc = null;
        } else {
          _result.epc = _cursor.getString(_cursorIndexOfEpc);
        }
        if (_cursor.isNull(_cursorIndexOfResult)) {
          _result.result = null;
        } else {
          _result.result = _cursor.getString(_cursorIndexOfResult);
        }
        if (_cursor.isNull(_cursorIndexOfTid)) {
          _result.tid = null;
        } else {
          _result.tid = _cursor.getString(_cursorIndexOfTid);
        }
        if (_cursor.isNull(_cursorIndexOfRssi)) {
          _result.rssi = null;
        } else {
          _result.rssi = _cursor.getInt(_cursorIndexOfRssi);
        }
        if (_cursor.isNull(_cursorIndexOfAntennaId)) {
          _result.antennaId = null;
        } else {
          _result.antennaId = _cursor.getInt(_cursorIndexOfAntennaId);
        }
        _result.readCount = _cursor.getInt(_cursorIndexOfReadCount);
        _result.observedAt = _cursor.getLong(_cursorIndexOfObservedAt);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public InventorySession findOpenSession() {
    final String _sql = "SELECT * FROM inventory_sessions WHERE status = 'OPEN' ORDER BY startedAt DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
      final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfFoundCount = CursorUtil.getColumnIndexOrThrow(_cursor, "foundCount");
      final int _cursorIndexOfMissingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "missingCount");
      final int _cursorIndexOfUnexpectedCount = CursorUtil.getColumnIndexOrThrow(_cursor, "unexpectedCount");
      final int _cursorIndexOfUniqueEpcCount = CursorUtil.getColumnIndexOrThrow(_cursor, "uniqueEpcCount");
      final int _cursorIndexOfTotalReadCount = CursorUtil.getColumnIndexOrThrow(_cursor, "totalReadCount");
      final int _cursorIndexOfCategoryFilter = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryFilter");
      final int _cursorIndexOfLocationFilter = CursorUtil.getColumnIndexOrThrow(_cursor, "locationFilter");
      final InventorySession _result;
      if (_cursor.moveToFirst()) {
        _result = new InventorySession();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        _result.startedAt = _cursor.getLong(_cursorIndexOfStartedAt);
        _result.endedAt = _cursor.getLong(_cursorIndexOfEndedAt);
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _result.foundCount = _cursor.getInt(_cursorIndexOfFoundCount);
        _result.missingCount = _cursor.getInt(_cursorIndexOfMissingCount);
        _result.unexpectedCount = _cursor.getInt(_cursorIndexOfUnexpectedCount);
        _result.uniqueEpcCount = _cursor.getInt(_cursorIndexOfUniqueEpcCount);
        _result.totalReadCount = _cursor.getInt(_cursorIndexOfTotalReadCount);
        if (_cursor.isNull(_cursorIndexOfCategoryFilter)) {
          _result.categoryFilter = null;
        } else {
          _result.categoryFilter = _cursor.getString(_cursorIndexOfCategoryFilter);
        }
        if (_cursor.isNull(_cursorIndexOfLocationFilter)) {
          _result.locationFilter = null;
        } else {
          _result.locationFilter = _cursor.getString(_cursorIndexOfLocationFilter);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<InventorySession> getRecentSessions() {
    final String _sql = "SELECT * FROM inventory_sessions ORDER BY startedAt DESC LIMIT 20";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
      final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfFoundCount = CursorUtil.getColumnIndexOrThrow(_cursor, "foundCount");
      final int _cursorIndexOfMissingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "missingCount");
      final int _cursorIndexOfUnexpectedCount = CursorUtil.getColumnIndexOrThrow(_cursor, "unexpectedCount");
      final int _cursorIndexOfUniqueEpcCount = CursorUtil.getColumnIndexOrThrow(_cursor, "uniqueEpcCount");
      final int _cursorIndexOfTotalReadCount = CursorUtil.getColumnIndexOrThrow(_cursor, "totalReadCount");
      final int _cursorIndexOfCategoryFilter = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryFilter");
      final int _cursorIndexOfLocationFilter = CursorUtil.getColumnIndexOrThrow(_cursor, "locationFilter");
      final List<InventorySession> _result = new ArrayList<InventorySession>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final InventorySession _item;
        _item = new InventorySession();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.startedAt = _cursor.getLong(_cursorIndexOfStartedAt);
        _item.endedAt = _cursor.getLong(_cursorIndexOfEndedAt);
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.foundCount = _cursor.getInt(_cursorIndexOfFoundCount);
        _item.missingCount = _cursor.getInt(_cursorIndexOfMissingCount);
        _item.unexpectedCount = _cursor.getInt(_cursorIndexOfUnexpectedCount);
        _item.uniqueEpcCount = _cursor.getInt(_cursorIndexOfUniqueEpcCount);
        _item.totalReadCount = _cursor.getInt(_cursorIndexOfTotalReadCount);
        if (_cursor.isNull(_cursorIndexOfCategoryFilter)) {
          _item.categoryFilter = null;
        } else {
          _item.categoryFilter = _cursor.getString(_cursorIndexOfCategoryFilter);
        }
        if (_cursor.isNull(_cursorIndexOfLocationFilter)) {
          _item.locationFilter = null;
        } else {
          _item.locationFilter = _cursor.getString(_cursorIndexOfLocationFilter);
        }
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<InventorySession> getAllSessions() {
    final String _sql = "SELECT * FROM inventory_sessions ORDER BY startedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
      final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfFoundCount = CursorUtil.getColumnIndexOrThrow(_cursor, "foundCount");
      final int _cursorIndexOfMissingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "missingCount");
      final int _cursorIndexOfUnexpectedCount = CursorUtil.getColumnIndexOrThrow(_cursor, "unexpectedCount");
      final int _cursorIndexOfUniqueEpcCount = CursorUtil.getColumnIndexOrThrow(_cursor, "uniqueEpcCount");
      final int _cursorIndexOfTotalReadCount = CursorUtil.getColumnIndexOrThrow(_cursor, "totalReadCount");
      final int _cursorIndexOfCategoryFilter = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryFilter");
      final int _cursorIndexOfLocationFilter = CursorUtil.getColumnIndexOrThrow(_cursor, "locationFilter");
      final List<InventorySession> _result = new ArrayList<InventorySession>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final InventorySession _item;
        _item = new InventorySession();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.startedAt = _cursor.getLong(_cursorIndexOfStartedAt);
        _item.endedAt = _cursor.getLong(_cursorIndexOfEndedAt);
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.foundCount = _cursor.getInt(_cursorIndexOfFoundCount);
        _item.missingCount = _cursor.getInt(_cursorIndexOfMissingCount);
        _item.unexpectedCount = _cursor.getInt(_cursorIndexOfUnexpectedCount);
        _item.uniqueEpcCount = _cursor.getInt(_cursorIndexOfUniqueEpcCount);
        _item.totalReadCount = _cursor.getInt(_cursorIndexOfTotalReadCount);
        if (_cursor.isNull(_cursorIndexOfCategoryFilter)) {
          _item.categoryFilter = null;
        } else {
          _item.categoryFilter = _cursor.getString(_cursorIndexOfCategoryFilter);
        }
        if (_cursor.isNull(_cursorIndexOfLocationFilter)) {
          _item.locationFilter = null;
        } else {
          _item.locationFilter = _cursor.getString(_cursorIndexOfLocationFilter);
        }
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<InventoryObservation> getObservations(final long sessionId) {
    final String _sql = "SELECT * FROM inventory_observations WHERE sessionId = ? ORDER BY observedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfEpc = CursorUtil.getColumnIndexOrThrow(_cursor, "epc");
      final int _cursorIndexOfResult = CursorUtil.getColumnIndexOrThrow(_cursor, "result");
      final int _cursorIndexOfTid = CursorUtil.getColumnIndexOrThrow(_cursor, "tid");
      final int _cursorIndexOfRssi = CursorUtil.getColumnIndexOrThrow(_cursor, "rssi");
      final int _cursorIndexOfAntennaId = CursorUtil.getColumnIndexOrThrow(_cursor, "antennaId");
      final int _cursorIndexOfReadCount = CursorUtil.getColumnIndexOrThrow(_cursor, "readCount");
      final int _cursorIndexOfObservedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "observedAt");
      final List<InventoryObservation> _result = new ArrayList<InventoryObservation>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final InventoryObservation _item;
        _item = new InventoryObservation();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.sessionId = _cursor.getLong(_cursorIndexOfSessionId);
        if (_cursor.isNull(_cursorIndexOfEpc)) {
          _item.epc = null;
        } else {
          _item.epc = _cursor.getString(_cursorIndexOfEpc);
        }
        if (_cursor.isNull(_cursorIndexOfResult)) {
          _item.result = null;
        } else {
          _item.result = _cursor.getString(_cursorIndexOfResult);
        }
        if (_cursor.isNull(_cursorIndexOfTid)) {
          _item.tid = null;
        } else {
          _item.tid = _cursor.getString(_cursorIndexOfTid);
        }
        if (_cursor.isNull(_cursorIndexOfRssi)) {
          _item.rssi = null;
        } else {
          _item.rssi = _cursor.getInt(_cursorIndexOfRssi);
        }
        if (_cursor.isNull(_cursorIndexOfAntennaId)) {
          _item.antennaId = null;
        } else {
          _item.antennaId = _cursor.getInt(_cursorIndexOfAntennaId);
        }
        _item.readCount = _cursor.getInt(_cursorIndexOfReadCount);
        _item.observedAt = _cursor.getLong(_cursorIndexOfObservedAt);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<String> getObservedEpcs(final long sessionId) {
    final String _sql = "SELECT DISTINCT epc FROM inventory_observations WHERE sessionId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final List<String> _result = new ArrayList<String>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final String _item;
        if (_cursor.isNull(0)) {
          _item = null;
        } else {
          _item = _cursor.getString(0);
        }
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int countUniqueEpcsRead(final long sessionId) {
    final String _sql = "SELECT COUNT(DISTINCT epc) FROM inventory_observations WHERE sessionId = ? AND result != 'MISSING'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int countTotalReads(final long sessionId) {
    final String _sql = "SELECT COALESCE(SUM(readCount), 0) FROM inventory_observations WHERE sessionId = ? AND result != 'MISSING'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int countFound(final long sessionId) {
    final String _sql = "SELECT COUNT(*) FROM inventory_observations WHERE sessionId = ? AND result = 'FOUND'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int countUnexpected(final long sessionId) {
    final String _sql = "SELECT COUNT(*) FROM inventory_observations WHERE sessionId = ? AND result = 'UNEXPECTED'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<StockMovement> getRecentMovements() {
    final String _sql = "SELECT * FROM stock_movements ORDER BY movedAt DESC LIMIT 30";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
      final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
      final int _cursorIndexOfAction = CursorUtil.getColumnIndexOrThrow(_cursor, "action");
      final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
      final int _cursorIndexOfMovedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "movedAt");
      final List<StockMovement> _result = new ArrayList<StockMovement>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final StockMovement _item;
        _item = new StockMovement();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.itemId = _cursor.getLong(_cursorIndexOfItemId);
        if (_cursor.isNull(_cursorIndexOfSku)) {
          _item.sku = null;
        } else {
          _item.sku = _cursor.getString(_cursorIndexOfSku);
        }
        if (_cursor.isNull(_cursorIndexOfAction)) {
          _item.action = null;
        } else {
          _item.action = _cursor.getString(_cursorIndexOfAction);
        }
        if (_cursor.isNull(_cursorIndexOfNote)) {
          _item.note = null;
        } else {
          _item.note = _cursor.getString(_cursorIndexOfNote);
        }
        _item.movedAt = _cursor.getLong(_cursorIndexOfMovedAt);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<StockMovement> getAllMovements() {
    final String _sql = "SELECT * FROM stock_movements ORDER BY movedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
      final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
      final int _cursorIndexOfAction = CursorUtil.getColumnIndexOrThrow(_cursor, "action");
      final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
      final int _cursorIndexOfMovedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "movedAt");
      final List<StockMovement> _result = new ArrayList<StockMovement>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final StockMovement _item;
        _item = new StockMovement();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.itemId = _cursor.getLong(_cursorIndexOfItemId);
        if (_cursor.isNull(_cursorIndexOfSku)) {
          _item.sku = null;
        } else {
          _item.sku = _cursor.getString(_cursorIndexOfSku);
        }
        if (_cursor.isNull(_cursorIndexOfAction)) {
          _item.action = null;
        } else {
          _item.action = _cursor.getString(_cursorIndexOfAction);
        }
        if (_cursor.isNull(_cursorIndexOfNote)) {
          _item.note = null;
        } else {
          _item.note = _cursor.getString(_cursorIndexOfNote);
        }
        _item.movedAt = _cursor.getLong(_cursorIndexOfMovedAt);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<SaleRecord> getRecentSales() {
    final String _sql = "SELECT * FROM sales ORDER BY soldAt DESC LIMIT 30";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
      final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
      final int _cursorIndexOfCustomer = CursorUtil.getColumnIndexOrThrow(_cursor, "customer");
      final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
      final int _cursorIndexOfSoldAt = CursorUtil.getColumnIndexOrThrow(_cursor, "soldAt");
      final List<SaleRecord> _result = new ArrayList<SaleRecord>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final SaleRecord _item;
        _item = new SaleRecord();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.itemId = _cursor.getLong(_cursorIndexOfItemId);
        if (_cursor.isNull(_cursorIndexOfSku)) {
          _item.sku = null;
        } else {
          _item.sku = _cursor.getString(_cursorIndexOfSku);
        }
        if (_cursor.isNull(_cursorIndexOfCustomer)) {
          _item.customer = null;
        } else {
          _item.customer = _cursor.getString(_cursorIndexOfCustomer);
        }
        _item.amount = _cursor.getDouble(_cursorIndexOfAmount);
        _item.soldAt = _cursor.getLong(_cursorIndexOfSoldAt);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<SaleRecord> getAllSales() {
    final String _sql = "SELECT * FROM sales ORDER BY soldAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
      final int _cursorIndexOfSku = CursorUtil.getColumnIndexOrThrow(_cursor, "sku");
      final int _cursorIndexOfCustomer = CursorUtil.getColumnIndexOrThrow(_cursor, "customer");
      final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
      final int _cursorIndexOfSoldAt = CursorUtil.getColumnIndexOrThrow(_cursor, "soldAt");
      final List<SaleRecord> _result = new ArrayList<SaleRecord>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final SaleRecord _item;
        _item = new SaleRecord();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.itemId = _cursor.getLong(_cursorIndexOfItemId);
        if (_cursor.isNull(_cursorIndexOfSku)) {
          _item.sku = null;
        } else {
          _item.sku = _cursor.getString(_cursorIndexOfSku);
        }
        if (_cursor.isNull(_cursorIndexOfCustomer)) {
          _item.customer = null;
        } else {
          _item.customer = _cursor.getString(_cursorIndexOfCustomer);
        }
        _item.amount = _cursor.getDouble(_cursorIndexOfAmount);
        _item.soldAt = _cursor.getLong(_cursorIndexOfSoldAt);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
