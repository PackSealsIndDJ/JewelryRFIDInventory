package com.packseals.jewelryrfid.ui;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.packseals.jewelryrfid.R;
import com.packseals.jewelryrfid.data.InventoryRepository;
import com.packseals.jewelryrfid.data.InventoryViewModel;
import com.packseals.jewelryrfid.data.JewelryItem;
import com.packseals.jewelryrfid.util.CsvCodec;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class JewelryActivity extends AppCompatActivity {
    private InventoryRepository repository;
    private TextInputEditText nameInput;
    private TextInputEditText skuInput;
    private TextInputEditText categoryInput;
    private TextInputEditText purityInput;
    private TextInputEditText locationInput;
    private TextInputEditText weightInput;
    private TextInputEditText priceInput;
    private TextInputEditText epcInput;
    private TextView message;
    private LinearLayout list;
    private MaterialButton saveButton;
    private final ActivityResultLauncher<String[]> importLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::importCsv);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jewelry);
        repository = InventoryRepository.getInstance(this);
        nameInput = findViewById(R.id.itemName);
        skuInput = findViewById(R.id.itemSku);
        categoryInput = findViewById(R.id.itemCategory);
        purityInput = findViewById(R.id.itemPurity);
        locationInput = findViewById(R.id.itemLocation);
        weightInput = findViewById(R.id.itemWeight);
        priceInput = findViewById(R.id.itemPrice);
        epcInput = findViewById(R.id.itemEpc);
        message = findViewById(R.id.catalogMessage);
        list = findViewById(R.id.catalogList);
        saveButton = findViewById(R.id.saveItem);

        InventoryViewModel viewModel = new ViewModelProvider(this).get(InventoryViewModel.class);
        viewModel.items().observe(this, this::renderItems);
        saveButton.setOnClickListener(v -> saveItem());
        findViewById(R.id.importCsv).setOnClickListener(v ->
                importLauncher.launch(new String[]{"text/*", "application/csv", "application/vnd.ms-excel"}));
    }

    private void saveItem() {
        String name = value(nameInput).trim();
        String sku = value(skuInput).trim().toUpperCase(Locale.ROOT);
        String category = value(categoryInput).trim();
        String epc = value(epcInput).trim().toUpperCase(Locale.ROOT);
        if (name.isEmpty() || sku.isEmpty() || category.isEmpty()) {
            message.setText("Name, stock code, and category are required.");
            return;
        }
        try {
            JewelryItem item = new JewelryItem();
            item.name = name;
            item.sku = sku;
            item.category = category;
            item.purity = value(purityInput).trim();
            item.location = value(locationInput).trim();
            item.weightGrams = optionalNumber(value(weightInput), "Weight");
            item.price = optionalNumber(value(priceInput), "Price");
            item.epc = epc.isEmpty() ? null : epc;
            item.createdAt = System.currentTimeMillis();
            saveButton.setEnabled(false);
            repository.execute(() -> {
                try {
                    repository.jewelryDao().insertItem(item);
                    runOnUiThread(() -> {
                        clearForm();
                        message.setText("Item saved to the offline catalog.");
                        saveButton.setEnabled(true);
                    });
                } catch (Exception exception) {
                    runOnUiThread(() -> {
                        message.setText("Could not save item. Check that its EPC is not already registered.");
                        saveButton.setEnabled(true);
                    });
                }
            });
        } catch (IllegalArgumentException exception) {
            message.setText(exception.getMessage());
        }
    }

    private void importCsv(Uri uri) {
        if (uri == null) {
            return;
        }
        message.setText("Reading CSV…");
        repository.execute(() -> {
            try (InputStream input = getContentResolver().openInputStream(uri)) {
                if (input == null) {
                    throw new IllegalStateException("The selected file could not be opened.");
                }
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                }
                List<JewelryItem> items = parseItems(output.toString(StandardCharsets.UTF_8.name()));
                if (items.isEmpty()) {
                    throw new IllegalArgumentException("The CSV contains no catalog rows.");
                }
                repository.jewelryDao().insertItems(items);
                runOnUiThread(() -> message.setText(items.size() + " items imported."));
            } catch (Exception exception) {
                runOnUiThread(() -> message.setText("CSV import failed: " + safeMessage(exception)));
            }
        });
    }

    private List<JewelryItem> parseItems(String csv) {
        List<List<String>> rows = CsvCodec.parse(csv);
        if (rows.size() < 2) {
            throw new IllegalArgumentException("Expected a header row and at least one item.");
        }
        Map<String, Integer> columns = new HashMap<>();
        List<String> header = rows.get(0);
        for (int i = 0; i < header.size(); i++) {
            columns.put(header.get(i).trim().toLowerCase(Locale.ROOT), i);
        }
        requireColumn(columns, "name");
        requireColumn(columns, "sku");
        requireColumn(columns, "category");
        List<JewelryItem> items = new ArrayList<>();
        for (int rowIndex = 1; rowIndex < rows.size(); rowIndex++) {
            List<String> row = rows.get(rowIndex);
            if (row.size() < header.size()) {
                throw new IllegalArgumentException("CSV row " + (rowIndex + 1) + " has missing columns.");
            }
            JewelryItem item = new JewelryItem();
            item.name = cell(row, columns, "name").trim();
            item.sku = cell(row, columns, "sku").trim().toUpperCase(Locale.ROOT);
            item.category = cell(row, columns, "category").trim();
            item.purity = cell(row, columns, "purity").trim();
            item.location = cell(row, columns, "location").trim();
            String epc = cell(row, columns, "epc").trim().toUpperCase(Locale.ROOT);
            item.epc = epc.isEmpty() ? null : epc;
            item.weightGrams = optionalNumber(cell(row, columns, "weightgrams"), "Weight");
            item.price = optionalNumber(cell(row, columns, "price"), "Price");
            if (item.name.isEmpty() || item.sku.isEmpty() || item.category.isEmpty()) {
                throw new IllegalArgumentException("CSV row " + (rowIndex + 1)
                        + " needs name, sku, and category.");
            }
            item.createdAt = System.currentTimeMillis();
            items.add(item);
        }
        return items;
    }

    private String cell(List<String> row, Map<String, Integer> columns, String name) {
        Integer index = columns.get(name);
        return index == null || index >= row.size() ? "" : row.get(index);
    }

    private void requireColumn(Map<String, Integer> columns, String name) {
        if (!columns.containsKey(name)) {
            throw new IllegalArgumentException("CSV is missing the required '" + name + "' column.");
        }
    }

    private double optionalNumber(String value, String label) {
        if (value.trim().isEmpty()) {
            return 0d;
        }
        try {
            double number = Double.parseDouble(value.trim());
            if (!Double.isFinite(number) || number < 0d) {
                throw new NumberFormatException();
            }
            return number;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " must be a non-negative number.");
        }
    }

    private void renderItems(List<JewelryItem> items) {
        list.removeAllViews();
        if (items.isEmpty()) {
            addRow("No catalog items yet. Add a piece above or import a CSV.");
            return;
        }
        for (JewelryItem item : items) {
            String details = item.name + "  ·  " + item.sku + "\n"
                    + item.category + (item.purity.isEmpty() ? "" : "  ·  " + item.purity)
                    + (item.location.isEmpty() ? "" : "  ·  " + item.location)
                    + "\nEPC: " + (item.epc == null ? "Not assigned" : item.epc);
            addRow(details + "\nStock: " + item.stockStatus.replace('_', ' '));
        }
    }

    private void addRow(String text) {
        TextView row = new TextView(this);
        row.setText(text);
        row.setTextColor(getColor(R.color.ink));
        row.setTextSize(15);
        row.setPadding(4, 14, 4, 14);
        list.addView(row);
        View divider = new View(this);
        divider.setBackgroundColor(0xFFE4D9CC);
        list.addView(divider, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1));
    }

    private void clearForm() {
        nameInput.setText("");
        skuInput.setText("");
        categoryInput.setText("");
        purityInput.setText("");
        locationInput.setText("");
        weightInput.setText("");
        priceInput.setText("");
        epcInput.setText("");
    }

    private String value(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private String safeMessage(Exception exception) {
        String detail = exception.getMessage();
        return detail == null || detail.isEmpty() ? "unexpected file or database error" : detail;
    }
}
