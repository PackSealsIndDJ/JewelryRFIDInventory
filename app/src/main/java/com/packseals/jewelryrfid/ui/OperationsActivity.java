package com.packseals.jewelryrfid.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.packseals.jewelryrfid.R;
import com.packseals.jewelryrfid.data.InventoryRepository;
import com.packseals.jewelryrfid.data.JewelryItem;
import com.packseals.jewelryrfid.data.SaleRecord;
import com.packseals.jewelryrfid.data.StockMovement;
import com.packseals.jewelryrfid.util.UserSession;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class OperationsActivity extends AppCompatActivity {
    private InventoryRepository repository;
    private TextInputEditText movementSku;
    private TextInputEditText movementNote;
    private TextInputEditText saleSku;
    private TextInputEditText saleCustomer;
    private TextInputEditText saleAmount;
    private TextView message;
    private LinearLayout history;
    private MaterialButton moveOut;
    private MaterialButton returnToStock;
    private MaterialButton recordSale;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!UserSession.requireAdmin(this)) {
            return;
        }
        setContentView(R.layout.activity_operations);
        repository = InventoryRepository.getInstance(this);
        movementSku = findViewById(R.id.movementSku);
        movementNote = findViewById(R.id.movementNote);
        saleSku = findViewById(R.id.saleSku);
        saleCustomer = findViewById(R.id.saleCustomer);
        saleAmount = findViewById(R.id.saleAmount);
        message = findViewById(R.id.operationsMessage);
        history = findViewById(R.id.operationsHistory);
        moveOut = findViewById(R.id.moveOut);
        returnToStock = findViewById(R.id.returnToStock);
        recordSale = findViewById(R.id.recordSale);
        moveOut.setOnClickListener(v -> moveStock("MOVE_OUT"));
        returnToStock.setOnClickListener(v -> moveStock("RETURN"));
        recordSale.setOnClickListener(v -> sellItem());
        refreshHistory();
    }

    private void moveStock(String action) {
        String sku = value(movementSku).trim().toUpperCase(Locale.ROOT);
        String note = value(movementNote).trim();
        if (sku.isEmpty() || note.isEmpty()) {
            message.setText("Enter the SKU and a movement reason.");
            return;
        }
        setMovementButtonsEnabled(false);
        repository.execute(() -> {
            try {
                JewelryItem item = repository.jewelryDao().findBySku(sku);
                if (item == null) {
                    throw new IllegalArgumentException("No catalog item has SKU " + sku + ".");
                }
                String requiredState = "MOVE_OUT".equals(action) ? "IN_STOCK" : "OUT_OF_STOCK";
                if (!requiredState.equals(item.stockStatus)) {
                    throw new IllegalStateException("Item is currently "
                            + item.stockStatus.replace('_', ' ') + "; this movement is not valid.");
                }
                item.stockStatus = "MOVE_OUT".equals(action) ? "OUT_OF_STOCK" : "IN_STOCK";
                StockMovement movement = new StockMovement();
                movement.itemId = item.id;
                movement.sku = item.sku;
                movement.action = action;
                movement.note = note;
                movement.movedAt = System.currentTimeMillis();
                repository.jewelryDao().applyMovement(item, movement);
                runOnUiThread(() -> {
                    message.setText("Movement recorded. " + sku + " is now "
                            + item.stockStatus.replace('_', ' ') + ".");
                    movementNote.setText("");
                    setMovementButtonsEnabled(true);
                    refreshHistory();
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    message.setText("Movement failed: " + safeMessage(exception));
                    setMovementButtonsEnabled(true);
                });
            }
        });
    }

    private void sellItem() {
        String sku = value(saleSku).trim().toUpperCase(Locale.ROOT);
        String customer = value(saleCustomer).trim();
        double amount;
        if (sku.isEmpty()) {
            message.setText("Enter the SKU to record a sale.");
            return;
        }
        try {
            amount = Double.parseDouble(value(saleAmount).trim());
            if (!Double.isFinite(amount) || amount <= 0d) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException exception) {
            message.setText("Sale amount must be greater than zero.");
            return;
        }
        recordSale.setEnabled(false);
        double saleValue = amount;
        repository.execute(() -> {
            try {
                JewelryItem item = repository.jewelryDao().findBySku(sku);
                if (item == null) {
                    throw new IllegalArgumentException("No catalog item has SKU " + sku + ".");
                }
                if (!"IN_STOCK".equals(item.stockStatus)) {
                    throw new IllegalStateException("Item is not available for sale ("
                            + item.stockStatus.replace('_', ' ') + ").");
                }
                item.stockStatus = "SOLD";
                SaleRecord sale = new SaleRecord();
                sale.itemId = item.id;
                sale.sku = item.sku;
                sale.customer = customer.isEmpty() ? "Walk-in" : customer;
                sale.amount = saleValue;
                sale.soldAt = System.currentTimeMillis();
                repository.jewelryDao().recordSale(item, sale);
                runOnUiThread(() -> {
                    message.setText("Sale recorded for " + sku + ".");
                    saleSku.setText("");
                    saleCustomer.setText("");
                    saleAmount.setText("");
                    recordSale.setEnabled(true);
                    refreshHistory();
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    message.setText("Sale failed: " + safeMessage(exception));
                    recordSale.setEnabled(true);
                });
            }
        });
    }

    private void refreshHistory() {
        repository.execute(() -> {
            List<HistoryRow> rows = new ArrayList<>();
            for (StockMovement movement : repository.jewelryDao().getRecentMovements()) {
                rows.add(new HistoryRow(movement.movedAt,
                        "STOCK · " + movement.action.replace('_', ' ') + " · "
                                + movement.sku + " · " + movement.note));
            }
            for (SaleRecord sale : repository.jewelryDao().getRecentSales()) {
                rows.add(new HistoryRow(sale.soldAt,
                        "SALE · " + sale.sku + " · " + sale.customer
                                + " · " + String.format(Locale.US, "%.2f", sale.amount)));
            }
            Collections.sort(rows, Comparator.comparingLong((HistoryRow row) -> row.timestamp).reversed());
            runOnUiThread(() -> renderHistory(rows));
        });
    }

    private void renderHistory(List<HistoryRow> rows) {
        history.removeAllViews();
        if (rows.isEmpty()) {
            addHistoryRow("No stock movements or sales recorded yet.");
            return;
        }
        for (HistoryRow row : rows) {
            String date = android.text.format.DateFormat.format("MMM d, yyyy HH:mm", row.timestamp).toString();
            addHistoryRow(date + "\n" + row.description);
        }
    }

    private void addHistoryRow(String text) {
        TextView row = new TextView(this);
        row.setText(text);
        row.setTextColor(getColor(R.color.ink));
        row.setTextSize(14);
        row.setPadding(4, 12, 4, 12);
        history.addView(row);
        View divider = new View(this);
        divider.setBackgroundColor(0xFFE4D9CC);
        history.addView(divider, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1));
    }

    private void setMovementButtonsEnabled(boolean enabled) {
        moveOut.setEnabled(enabled);
        returnToStock.setEnabled(enabled);
    }

    private String value(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private String safeMessage(Exception exception) {
        return exception.getMessage() == null ? "database operation failed" : exception.getMessage();
    }

    private static class HistoryRow {
        final long timestamp;
        final String description;

        HistoryRow(long timestamp, String description) {
            this.timestamp = timestamp;
            this.description = description;
        }
    }
}
