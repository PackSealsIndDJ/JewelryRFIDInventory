package com.packseals.jewelryrfid.util;

import com.packseals.jewelryrfid.data.JewelryItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class CatalogCsvParser {
    private CatalogCsvParser() {}

    public static Preview parse(String csv) {
        List<List<String>> rows = CsvCodec.parse(csv);
        if (rows.size() < 2) {
            throw new IllegalArgumentException("Expected a header row and at least one item.");
        }
        Map<String, Integer> columns = new HashMap<>();
        List<String> header = rows.get(0);
        for (int i = 0; i < header.size(); i++) {
            String name = header.get(i).trim().toLowerCase(Locale.ROOT);
            if (i == 0) {
                name = name.replace("\uFEFF", "");
            }
            columns.put(name, i);
        }
        requireColumn(columns, "name");
        requireColumn(columns, "sku");
        requireColumn(columns, "category");

        Preview preview = new Preview();
        if (columns.containsKey("photo") || columns.containsKey("photouri")
                || columns.containsKey("photo_path") || columns.containsKey("photostatus")) {
            preview.warnings.add("Photo files are not included in CSV. URI/path columns are ignored; "
                    + "attach images after import. A CSV cannot grant access to referenced files.");
        }
        Set<String> seenSkus = new HashSet<>();
        Set<String> seenEpcs = new HashSet<>();
        for (int rowIndex = 1; rowIndex < rows.size(); rowIndex++) {
            List<String> row = rows.get(rowIndex);
            int csvLine = rowIndex + 1;
            try {
                if (row.size() < header.size()) {
                    throw new IllegalArgumentException("missing columns");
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
                    throw new IllegalArgumentException("name, sku, and category are required");
                }
                if (!seenSkus.add(item.sku)) {
                    throw new IllegalArgumentException("SKU is duplicated in this file");
                }
                if (item.epc != null && !seenEpcs.add(item.epc)) {
                    throw new IllegalArgumentException("EPC is duplicated in this file");
                }
                item.createdAt = System.currentTimeMillis();
                preview.validItems.add(item);
            } catch (IllegalArgumentException exception) {
                preview.errors.add("Line " + csvLine + ": " + safeMessage(exception));
            }
        }
        if (preview.validItems.isEmpty() && preview.errors.isEmpty()) {
            throw new IllegalArgumentException("The CSV contains no catalog rows.");
        }
        return preview;
    }

    private static String cell(List<String> row, Map<String, Integer> columns, String name) {
        Integer index = columns.get(name);
        return index == null || index >= row.size() ? "" : row.get(index);
    }

    private static void requireColumn(Map<String, Integer> columns, String name) {
        if (!columns.containsKey(name)) {
            throw new IllegalArgumentException("CSV is missing the required '" + name + "' column.");
        }
    }

    private static double optionalNumber(String value, String label) {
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

    private static String safeMessage(Exception exception) {
        return exception.getMessage() == null || exception.getMessage().isEmpty()
                ? "invalid value" : exception.getMessage();
    }

    public static final class Preview {
        public final List<JewelryItem> validItems = new ArrayList<>();
        public final List<String> errors = new ArrayList<>();
        public final List<String> warnings = new ArrayList<>();
    }
}
