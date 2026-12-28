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
            String name = normalizeHeader(header.get(i));
            if (i == 0) {
                name = name.replace("\uFEFF", "");
            }
            columns.put(name, i);
        }
        if (!columns.containsKey("name") && !columns.containsKey("jewelleryname")
                && !columns.containsKey("jewelryname")) {
            throw new IllegalArgumentException("CSV is missing the required 'Jewellery_Name' column.");
        }
        requireColumn(columns, "sku");
        requireColumn(columns, "category");

        Preview preview = new Preview();
        boolean hasPhotoColumns = columns.containsKey("photofilename") || columns.containsKey("photouri")
                || columns.containsKey("photo") || columns.containsKey("photopath")
                || columns.containsKey("photostatus");
        Set<String> seenSkus = new HashSet<>();
        Set<String> seenEpcs = new HashSet<>();
        Set<String> seenJewelleryIds = new HashSet<>();
        for (int rowIndex = 1; rowIndex < rows.size(); rowIndex++) {
            List<String> row = rows.get(rowIndex);
            int csvLine = rowIndex + 1;
            try {
                if (row.size() < header.size()) {
                    throw new IllegalArgumentException("missing columns");
                }
                JewelryItem item = new JewelryItem();
                item.name = firstCell(row, columns, "name", "jewelleryname", "jewelryname").trim();
                String jewelleryId = firstCell(row, columns, "jewelleryid", "jewelryid", "id").trim();
                item.jewelleryId = jewelleryId.isEmpty()
                        ? null : jewelleryId.toUpperCase(Locale.ROOT);
                item.sku = cell(row, columns, "sku").trim().toUpperCase(Locale.ROOT);
                item.category = cell(row, columns, "category").trim();
                item.metalType = firstCell(row, columns, "metaltype", "metal").trim();
                item.purity = cell(row, columns, "purity").trim();
                item.location = cell(row, columns, "location").trim();
                String epc = cell(row, columns, "epc").trim().toUpperCase(Locale.ROOT);
                item.epc = epc.isEmpty() ? null : epc;
                String tid = cell(row, columns, "tid").trim().toUpperCase(Locale.ROOT);
                item.tid = tid.isEmpty() ? null : tid;
                item.description = cell(row, columns, "description").trim();
                item.photoFileName = photoFilename(
                        firstCell(row, columns, "photofilename").trim());
                String photoUri = firstCell(row, columns, "photouri", "photo", "photopath").trim();
                item.grossWeightGrams = optionalNumber(
                        firstCell(row, columns, "grossweight", "grossweightgrams"), "Gross weight");
                item.netWeightGrams = optionalNumber(
                        firstCell(row, columns, "netweight", "netweightgrams", "weightgrams"), "Net weight");
                item.stoneWeightGrams = optionalNumber(
                        firstCell(row, columns, "stoneweight", "stoneweightgrams"), "Stone weight");
                item.weightGrams = item.netWeightGrams;
                item.price = optionalNumber(cell(row, columns, "price"), "Price");
                if (item.name.isEmpty() || item.sku.isEmpty() || item.category.isEmpty()) {
                    throw new IllegalArgumentException("name, sku, and category are required");
                }
                if ((columns.containsKey("jewelleryid") || columns.containsKey("jewelryid")
                        || columns.containsKey("id")) && item.jewelleryId == null) {
                    throw new IllegalArgumentException("Jewellery_ID is required when that column is present");
                }
                if (item.jewelleryId != null && !seenJewelleryIds.add(item.jewelleryId)) {
                    throw new IllegalArgumentException("Jewellery ID is duplicated in this file");
                }
                if (!seenSkus.add(item.sku)) {
                    throw new IllegalArgumentException("SKU is duplicated in this file");
                }
                if (item.epc != null && !seenEpcs.add(item.epc)) {
                    throw new IllegalArgumentException("EPC is duplicated in this file");
                }
                item.createdAt = System.currentTimeMillis();
                preview.validItems.add(item);
                if (!photoUri.isEmpty()) {
                    preview.photoUrisBySku.put(item.sku, photoUri);
                }
            } catch (IllegalArgumentException exception) {
                preview.errors.add("Line " + csvLine + ": " + safeMessage(exception));
            }
        }
        if (hasPhotoColumns) {
            preview.warnings.add("A photo filename is only a match key, not an image. Accessible Photo_URI values "
                    + "will be copied when permission allows; use Import Photo ZIP for bundled image files.");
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

    private static String firstCell(List<String> row, Map<String, Integer> columns, String... names) {
        for (String name : names) {
            if (columns.containsKey(name)) {
                return cell(row, columns, name);
            }
        }
        return "";
    }

    private static String normalizeHeader(String header) {
        return header.trim().toLowerCase(Locale.ROOT).replace("\uFEFF", "")
                .replace("_", "").replace("-", "").replace(" ", "");
    }

    private static String photoFilename(String value) {
        String normalized = value.replace('\\', '/');
        return normalized.substring(normalized.lastIndexOf('/') + 1);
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
        public final Map<String, String> photoUrisBySku = new HashMap<>();
    }
}
