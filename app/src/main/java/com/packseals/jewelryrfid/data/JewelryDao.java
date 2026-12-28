package com.packseals.jewelryrfid.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import java.util.List;

@Dao
public interface JewelryDao {
    @Insert
    long insertItem(JewelryItem item);

    @Insert
    List<Long> insertItems(List<JewelryItem> items);

    @Update
    void updateItem(JewelryItem item);

    @Delete
    void deleteItem(JewelryItem item);
    @Query("SELECT * FROM jewelry_items ORDER BY createdAt DESC")
    LiveData<List<JewelryItem>> observeItems();

    @Query("SELECT * FROM jewelry_items ORDER BY createdAt DESC")
    List<JewelryItem> getItems();

    @Query("SELECT * FROM jewelry_items WHERE epc = :epc LIMIT 1")
    JewelryItem findByEpc(String epc);

    @Query("SELECT * FROM jewelry_items WHERE sku = :sku LIMIT 1")
    JewelryItem findBySku(String sku);

    @Query("SELECT * FROM jewelry_items WHERE jewelleryId = :jewelleryId LIMIT 1")
    JewelryItem findByJewelleryId(String jewelleryId);

    @Query("SELECT COUNT(*) FROM jewelry_items")
    LiveData<Integer> observeItemCount();

    @Query("SELECT COUNT(*) FROM jewelry_items WHERE epc IS NOT NULL AND epc != ''")
    LiveData<Integer> observeTaggedCount();

    @Query("SELECT * FROM inventory_observations WHERE sessionId = :sessionId AND epc = :epc LIMIT 1")
    InventoryObservation findObservation(long sessionId, String epc);

    @Query("DELETE FROM inventory_observations WHERE sessionId = :sessionId")
    void clearObservations(long sessionId);

    @Insert
    long insertSession(InventorySession session);

    @Update
    void updateSession(InventorySession session);

    @Query("SELECT * FROM inventory_sessions WHERE status = 'OPEN' ORDER BY startedAt DESC LIMIT 1")
    InventorySession findOpenSession();

    @Insert
    long insertObservation(InventoryObservation observation);

    @Update
    void updateObservation(InventoryObservation observation);

    @Insert
    List<Long> insertObservations(List<InventoryObservation> observations);

    @Query("SELECT * FROM inventory_sessions ORDER BY startedAt DESC LIMIT 20")
    List<InventorySession> getRecentSessions();

    @Query("SELECT * FROM inventory_sessions ORDER BY startedAt DESC")
    List<InventorySession> getAllSessions();

    @Query("SELECT * FROM inventory_observations WHERE sessionId = :sessionId ORDER BY observedAt DESC")
    List<InventoryObservation> getObservations(long sessionId);

    @Query("SELECT DISTINCT epc FROM inventory_observations WHERE sessionId = :sessionId")
    List<String> getObservedEpcs(long sessionId);

    @Query("SELECT COUNT(DISTINCT epc) FROM inventory_observations WHERE sessionId = :sessionId AND result != 'MISSING'")
    int countUniqueEpcsRead(long sessionId);

    @Query("SELECT COALESCE(SUM(readCount), 0) FROM inventory_observations WHERE sessionId = :sessionId AND result != 'MISSING'")
    int countTotalReads(long sessionId);

    @Query("SELECT COUNT(*) FROM inventory_observations WHERE sessionId = :sessionId AND result = 'FOUND'")
    int countFound(long sessionId);

    @Query("SELECT COUNT(*) FROM inventory_observations WHERE sessionId = :sessionId AND result = 'UNEXPECTED'")
    int countUnexpected(long sessionId);

    @Insert
    long insertMovement(StockMovement movement);

    @Query("SELECT * FROM stock_movements ORDER BY movedAt DESC LIMIT 30")
    List<StockMovement> getRecentMovements();

    @Query("SELECT * FROM stock_movements ORDER BY movedAt DESC")
    List<StockMovement> getAllMovements();

    @Insert
    long insertSale(SaleRecord sale);

    @Query("SELECT * FROM sales ORDER BY soldAt DESC LIMIT 30")
    List<SaleRecord> getRecentSales();

    @Query("SELECT * FROM sales ORDER BY soldAt DESC")
    List<SaleRecord> getAllSales();

    @Transaction
    default void applyMovement(JewelryItem item, StockMovement movement) {
        updateItem(item);
        insertMovement(movement);
    }

    @Transaction
    default void recordSale(JewelryItem item, SaleRecord sale) {
        updateItem(item);
        insertSale(sale);
    }

    @Transaction
    default void closeSession(InventorySession session, List<InventoryObservation> missing) {
        if (!missing.isEmpty()) {
            insertObservations(missing);
        }
        updateSession(session);
    }
}
