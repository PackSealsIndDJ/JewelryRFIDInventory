package com.packseals.jewelryrfid.ui;

import android.net.Uri;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.Gravity;
import android.view.KeyEvent;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.packseals.jewelryrfid.R;
import com.packseals.jewelryrfid.data.InventoryRepository;
import com.packseals.jewelryrfid.data.InventoryViewModel;
import com.packseals.jewelryrfid.data.JewelryItem;
import com.packseals.jewelryrfid.rfid.NationG2RfidReader;
import com.packseals.jewelryrfid.util.CatalogCsvParser;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class JewelryActivity extends AppCompatActivity {
    private InventoryRepository repository;
    private TextInputEditText nameInput;
    private TextInputEditText jewelleryIdInput;
    private TextInputEditText skuInput;
    private TextInputEditText categoryInput;
    private TextInputEditText metalTypeInput;
    private TextInputEditText purityInput;
    private TextInputEditText locationInput;
    private TextInputEditText weightInput;
    private TextInputEditText grossWeightInput;
    private TextInputEditText stoneWeightInput;
    private TextInputEditText priceInput;
    private TextInputEditText epcInput;
    private TextInputEditText tidInput;
    private TextInputEditText descriptionInput;
    private TextInputEditText searchInput;
    private MaterialAutoCompleteTextView categoryFilter;
    private MaterialAutoCompleteTextView locationFilter;
    private ImageView photoPreview;
    private TextView message;
    private LinearLayout list;
    private MaterialButton saveButton;
    private MaterialButton cancelEditButton;
    private MaterialButton choosePhotoButton;
    private MaterialButton scanRfidButton;
    private MaterialButton removePhotoButton;
    private String selectedPhotoPath = "";
    private String originalPhotoPath = "";
    private String selectedCategory = "All categories";
    private String selectedLocation = "All locations";
    private long editingItemId;
    private final NationG2RfidReader reader = NationG2RfidReader.getInstance();
    private final NationG2RfidReader.Listener bindingListener = new NationG2RfidReader.Listener() {
        @Override
        public void onTagRead(NationG2RfidReader.TagRead tag) {
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                epcInput.setText(tag.epc);
                tidInput.setText(tag.tid == null ? "" : tag.tid);
                message.setText("Tag captured · RSSI " + tag.rssi + " dBm · antenna " + tag.antennaId);
            });
        }

        @Override
        public void onStateChanged(String status, boolean connected, boolean scanning) {
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    message.setText(status);
                    scanRfidButton.setText(scanning ? "Scanning for one RFID tag…" : "Scan RFID tag");
                }
            });
        }
    };
    private List<JewelryItem> currentItems = new ArrayList<>();
    private final ActivityResultLauncher<String[]> importLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::importCsv);
    private final ActivityResultLauncher<String[]> photoZipLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::importPhotoZip);
    private final ActivityResultLauncher<String> photoLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::choosePhoto);
    private final ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), this::finishCameraCapture);
    private String pendingCameraPath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jewelry);
        repository = InventoryRepository.getInstance(this);
        nameInput = findViewById(R.id.itemName);
        jewelleryIdInput = findViewById(R.id.itemJewelleryId);
        skuInput = findViewById(R.id.itemSku);
        categoryInput = findViewById(R.id.itemCategory);
        metalTypeInput = findViewById(R.id.itemMetalType);
        purityInput = findViewById(R.id.itemPurity);
        locationInput = findViewById(R.id.itemLocation);
        weightInput = findViewById(R.id.itemWeight);
        grossWeightInput = findViewById(R.id.itemGrossWeight);
        stoneWeightInput = findViewById(R.id.itemStoneWeight);
        priceInput = findViewById(R.id.itemPrice);
        epcInput = findViewById(R.id.itemEpc);
        tidInput = findViewById(R.id.itemTid);
        descriptionInput = findViewById(R.id.itemDescription);
        searchInput = findViewById(R.id.catalogSearch);
        categoryFilter = findViewById(R.id.categoryFilter);
        locationFilter = findViewById(R.id.locationFilter);
        photoPreview = findViewById(R.id.photoPreview);
        message = findViewById(R.id.catalogMessage);
        list = findViewById(R.id.catalogList);
        saveButton = findViewById(R.id.saveItem);
        cancelEditButton = findViewById(R.id.cancelEdit);
        choosePhotoButton = findViewById(R.id.choosePhoto);
        scanRfidButton = findViewById(R.id.scanRfidTag);
        removePhotoButton = findViewById(R.id.removePhoto);

        InventoryViewModel viewModel = new ViewModelProvider(this).get(InventoryViewModel.class);
        viewModel.items().observe(this, this::renderItems);
        saveButton.setOnClickListener(v -> saveItem());
        cancelEditButton.setOnClickListener(v -> clearForm());
        findViewById(R.id.importCsv).setOnClickListener(v ->
                importLauncher.launch(new String[]{"text/*", "application/csv", "application/vnd.ms-excel"}));
        findViewById(R.id.importPhotoZip).setOnClickListener(v ->
                photoZipLauncher.launch(new String[]{"application/zip", "application/x-zip-compressed",
                        "application/octet-stream"}));
        choosePhotoButton.setOnClickListener(v -> showPhotoSourceOptions());
        scanRfidButton.setOnClickListener(v -> scanTagForBinding());
        if (savedInstanceState != null) {
            pendingCameraPath = savedInstanceState.getString("pendingCameraPath", "");
        }
        removePhotoButton.setOnClickListener(v -> {
            if (!selectedPhotoPath.equals(originalPhotoPath)) {
                deletePhotoFile(selectedPhotoPath);
            }
            selectedPhotoPath = "";
            updatePhotoPreview();
        });
        photoPreview.setOnClickListener(v -> showPhoto(selectedPhotoPath));
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderItems(currentItems);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
        categoryFilter.setOnItemClickListener((parent, view, position, id) -> {
            selectedCategory = (String) parent.getItemAtPosition(position);
            renderItems(currentItems);
        });
        locationFilter.setOnItemClickListener((parent, view, position, id) -> {
            selectedLocation = (String) parent.getItemAtPosition(position);
            renderItems(currentItems);
        });
    }

    @Override
    protected void onStop() {
        reader.close(null);
        super.onStop();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == 619 && event.getRepeatCount() == 0) {
            scanTagForBinding();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void scanTagForBinding() {
        if (reader.isScanning()) {
            reader.stopInventory(error -> {
                if (error != null) {
                    runOnUiThread(() -> message.setText("Could not stop reader: " + safeMessage(error)));
                }
            });
            return;
        }
        reader.startInventory(bindingListener, true, error -> {
            if (error != null) {
                runOnUiThread(() -> message.setText("RFID scan failed: " + safeMessage(error)));
            }
        });
    }

    private void saveItem() {
        String name = value(nameInput).trim();
        String jewelleryId = value(jewelleryIdInput).trim().toUpperCase(Locale.ROOT);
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
            item.jewelleryId = jewelleryId.isEmpty() ? null : jewelleryId;
            item.sku = sku;
            item.category = category;
            item.metalType = value(metalTypeInput).trim();
            item.purity = value(purityInput).trim();
            item.location = value(locationInput).trim();
            item.grossWeightGrams = optionalNumber(value(grossWeightInput), "Gross weight");
            item.netWeightGrams = optionalNumber(value(weightInput), "Net weight");
            item.weightGrams = item.netWeightGrams;
            item.stoneWeightGrams = optionalNumber(value(stoneWeightInput), "Stone weight");
            item.price = optionalNumber(value(priceInput), "Price");
            item.epc = epc.isEmpty() ? null : epc;
            String tid = value(tidInput).trim().toUpperCase(Locale.ROOT);
            item.tid = tid.isEmpty() ? null : tid;
            item.description = value(descriptionInput).trim();
            String photoPath = selectedPhotoPath;
            String previousPhotoPath = originalPhotoPath;
            long itemId = editingItemId;
            item.photoPath = photoPath;
            boolean editing = itemId != 0;
            item.id = itemId;
            item.createdAt = System.currentTimeMillis();
            saveButton.setEnabled(false);
            cancelEditButton.setEnabled(false);
            choosePhotoButton.setEnabled(false);
            removePhotoButton.setEnabled(false);
            repository.execute(() -> {
                try {
                    if (editing) {
                        JewelryItem existing = null;
                        for (JewelryItem candidate : repository.jewelryDao().getItems()) {
                            if (candidate.id == itemId) {
                                existing = candidate;
                                break;
                            }
                        }
                        if (existing == null) {
                            throw new IllegalStateException("The selected catalog item no longer exists.");
                        }
                        item.stockStatus = existing.stockStatus;
                        item.createdAt = existing.createdAt;
                        item.photoFileName = existing.photoFileName;
                        repository.jewelryDao().updateItem(item);
                    } else {
                        repository.jewelryDao().insertItem(item);
                    }
                    runOnUiThread(() -> {
                        boolean oldPhotoRemoved = true;
                        if (!previousPhotoPath.isEmpty()
                                && !previousPhotoPath.equals(photoPath)) {
                            oldPhotoRemoved = deletePhotoFile(previousPhotoPath);
                        }
                        selectedPhotoPath = "";
                        originalPhotoPath = "";
                        clearForm();
                        message.setText((editing
                                ? "Catalog item updated." : "Item saved to the offline catalog.")
                                + (oldPhotoRemoved ? "" : " Old photo cleanup failed."));
                        saveButton.setEnabled(true);
                        cancelEditButton.setEnabled(true);
                        choosePhotoButton.setEnabled(true);
                        removePhotoButton.setEnabled(true);
                    });
                } catch (Exception exception) {
                    runOnUiThread(() -> {
                        message.setText("Could not save item: " + safeMessage(exception)
                                + ". Check that its Jewellery ID, EPC, and SKU are unique.");
                        saveButton.setEnabled(true);
                        cancelEditButton.setEnabled(true);
                        choosePhotoButton.setEnabled(true);
                        removePhotoButton.setEnabled(true);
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
                CatalogCsvParser.Preview preview =
                        CatalogCsvParser.parse(output.toString(StandardCharsets.UTF_8.name()));
                validateAgainstCatalog(preview);
                runOnUiThread(() -> showImportPreview(preview));
            } catch (Exception exception) {
                runOnUiThread(() -> message.setText("CSV import failed: " + safeMessage(exception)));
            }
        });
    }

    private void importPhotoZip(Uri uri) {
        if (uri == null) {
            return;
        }
        message.setText("Matching ZIP images to catalog records…");
        repository.execute(() -> {
            int attached = 0;
            int unmatched = 0;
            int ambiguous = 0;
            int failed = 0;
            long totalPhotoBytes = 0;
            try {
                Map<String, List<JewelryItem>> targets = new HashMap<>();
                for (JewelryItem item : repository.jewelryDao().getItems()) {
                    if (item.photoFileName == null || item.photoFileName.trim().isEmpty()) {
                        continue;
                    }
                    String key = photoFileKey(item.photoFileName);
                    targets.computeIfAbsent(key, ignored -> new ArrayList<>()).add(item);
                }
                Set<String> handled = new HashSet<>();
                try (InputStream source = getContentResolver().openInputStream(uri)) {
                    if (source == null) {
                        throw new IllegalStateException("The selected ZIP file could not be opened.");
                    }
                    try (ZipInputStream zip = new ZipInputStream(source)) {
                        ZipEntry entry;
                        int entryCount = 0;
                        int matchedEntries = 0;
                        while ((entry = zip.getNextEntry()) != null) {
                            entryCount++;
                            if (entryCount > 10000) {
                                throw new IllegalArgumentException("The ZIP contains too many entries.");
                            }
                            if (entry.isDirectory()) {
                                zip.closeEntry();
                                continue;
                            }
                            String filename = new File(entry.getName()).getName();
                            String key = photoFileKey(filename);
                            List<JewelryItem> matches = targets.get(key);
                            if (matches == null || matches.isEmpty()) {
                                unmatched++;
                            } else if (matches.size() != 1 || !handled.add(key)) {
                                ambiguous++;
                            } else {
                                matchedEntries++;
                                if (matchedEntries > 500) {
                                    throw new PhotoImportLimitException(
                                            "ZIP import is limited to 500 matched images.");
                                }
                                String newPath = null;
                                try {
                                    newPath = storeImportedPhoto(zip);
                                    long photoBytes = new File(newPath).length();
                                    if (totalPhotoBytes + photoBytes > 250L * 1024L * 1024L) {
                                        throw new PhotoImportLimitException(
                                                "ZIP import exceeded the 250 MiB total image limit.");
                                    }
                                    JewelryItem item = matches.get(0);
                                    String previousPath = item.photoPath;
                                    item.photoPath = newPath;
                                    repository.jewelryDao().updateItem(item);
                                    if (!previousPath.isEmpty() && !previousPath.equals(newPath)) {
                                        deletePhotoFile(previousPath);
                                    }
                                    attached++;
                                    totalPhotoBytes += photoBytes;
                                } catch (Exception imageException) {
                                    if (newPath != null) {
                                        deletePhotoFile(newPath);
                                    }
                                    if (imageException instanceof PhotoImportLimitException) {
                                        throw imageException;
                                    }
                                    failed++;
                                }
                            }
                            zip.closeEntry();
                        }
                    }
                }
                int attachedCount = attached;
                int unmatchedCount = unmatched;
                int ambiguousCount = ambiguous;
                int failedCount = failed;
                runOnUiThread(() -> message.setText("ZIP photo import complete: " + attachedCount
                        + " attached, " + unmatchedCount + " unmatched, " + ambiguousCount
                        + " ambiguous, " + failedCount + " invalid or inaccessible."));
            } catch (Exception exception) {
                runOnUiThread(() -> message.setText("Photo ZIP import failed: " + safeMessage(exception)));
            }
        });
    }

    private String photoFileKey(String filename) {
        return new File(filename.replace('\\', '/')).getName().trim().toLowerCase(Locale.ROOT);
    }

    private String storeImportedPhoto(InputStream input) throws Exception {
        File directory = new File(getFilesDir(), "jewelry_photos");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IllegalStateException("Could not create the private photo folder.");
        }
        File raw = File.createTempFile("jewelry-import-", ".image", directory);
        File photo = null;
        try {
            long totalBytes = 0;
            try (FileOutputStream output = new FileOutputStream(raw)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    totalBytes += count;
                    if (totalBytes > 25L * 1024L * 1024L) {
                        throw new PhotoImportLimitException(
                                "Image exceeds the 25 MiB import limit.");
                    }
                    output.write(buffer, 0, count);
                }
            }

            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(raw.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                throw new IllegalArgumentException("The source file is not a supported image.");
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            while (bounds.outWidth / options.inSampleSize > 1600
                    || bounds.outHeight / options.inSampleSize > 1600) {
                options.inSampleSize *= 2;
            }
            Bitmap bitmap = BitmapFactory.decodeFile(raw.getAbsolutePath(), options);
            if (bitmap == null) {
                throw new IllegalArgumentException("The image could not be decoded.");
            }
            photo = new File(directory, UUID.randomUUID().toString() + ".jpg");
            try (FileOutputStream output = new FileOutputStream(photo)) {
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 86, output)) {
                    throw new IllegalStateException("Could not encode the imported image.");
                }
            } finally {
                bitmap.recycle();
            }
            return photo.getAbsolutePath();
        } catch (Exception exception) {
            if (photo != null) {
                deletePhotoFile(photo.getAbsolutePath());
            }
            throw exception;
        } finally {
            if (raw.exists() && !raw.delete()) {
                Log.w("JewelryCatalog", "Could not remove a temporary imported image.");
            }
        }
    }

    private static final class PhotoImportLimitException extends Exception {
        private PhotoImportLimitException(String message) {
            super(message);
        }
    }

    private void validateAgainstCatalog(CatalogCsvParser.Preview preview) {
        List<JewelryItem> accepted = new ArrayList<>();
        Set<String> acceptedSkus = new HashSet<>();
        for (JewelryItem item : preview.validItems) {
            if (repository.jewelryDao().findBySku(item.sku) != null) {
                preview.errors.add("SKU " + item.sku + " already exists.");
            } else if (item.jewelleryId != null
                    && repository.jewelryDao().findByJewelleryId(item.jewelleryId) != null) {
                preview.errors.add("Jewellery ID " + item.jewelleryId + " already exists.");
            } else if (item.epc != null && repository.jewelryDao().findByEpc(item.epc) != null) {
                preview.errors.add("EPC " + item.epc + " is already assigned.");
            } else {
                accepted.add(item);
                acceptedSkus.add(item.sku);
            }
        }
        preview.validItems.clear();
        preview.validItems.addAll(accepted);
        preview.photoUrisBySku.keySet().retainAll(acceptedSkus);
    }

    private void showImportPreview(CatalogCsvParser.Preview preview) {
        StringBuilder details = new StringBuilder();
        details.append(preview.validItems.size()).append(" valid row(s) ready to import.");
        if (!preview.errors.isEmpty()) {
            details.append("\n\n").append(preview.errors.size()).append(" row(s) will be skipped:");
            int shown = Math.min(12, preview.errors.size());
            for (int i = 0; i < shown; i++) {
                details.append("\n• ").append(preview.errors.get(i));
            }
            if (shown < preview.errors.size()) {
                details.append("\n… and ").append(preview.errors.size() - shown).append(" more.");
            }
        }
        for (String warning : preview.warnings) {
            details.append("\n\n").append(warning);
        }
        MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Review catalog import")
                .setMessage(details.toString())
                .setNegativeButton("Cancel", null);
        if (!preview.validItems.isEmpty()) {
            dialog.setPositiveButton("Import " + preview.validItems.size() + " valid", (d, which) -> {
                List<JewelryItem> toImport = new ArrayList<>(preview.validItems);
                repository.execute(() -> {
                    List<String> copiedPhotoPaths = new ArrayList<>();
                    List<String> photoErrors = new ArrayList<>();
                    try {
                        for (JewelryItem item : toImport) {
                            String source = preview.photoUrisBySku.get(item.sku);
                            if (source == null || source.trim().isEmpty()) {
                                continue;
                            }
                            try {
                                Uri photoUri = Uri.parse(source);
                                try (InputStream input = getContentResolver().openInputStream(photoUri)) {
                                    if (input == null) {
                                        throw new IllegalStateException("photo URI could not be opened");
                                    }
                                    item.photoPath = storeImportedPhoto(input);
                                }
                                copiedPhotoPaths.add(item.photoPath);
                                if (item.photoFileName == null || item.photoFileName.trim().isEmpty()) {
                                    item.photoFileName = photoUri.getLastPathSegment();
                                }
                            } catch (Exception photoException) {
                                photoErrors.add("Photo for SKU " + item.sku + " was not copied: "
                                        + safeMessage(photoException));
                            }
                        }
                        repository.jewelryDao().insertItems(toImport);
                        String photoErrorSummary = photoErrors.isEmpty() ? ""
                                : " Photo issues: " + photoErrors.size() + " ("
                                + photoErrors.get(0) + ").";
                        runOnUiThread(() -> message.setText(toImport.size()
                                + " item(s) imported; " + preview.errors.size() + " row(s) skipped."
                                + photoErrorSummary));
                    } catch (Exception exception) {
                        for (String photoPath : copiedPhotoPaths) {
                            deletePhotoFile(photoPath);
                        }
                        runOnUiThread(() -> message.setText("Import failed; no rows were imported: "
                                + safeMessage(exception)));
                    }
                });
            });
        } else {
            dialog.setPositiveButton("Close", null);
        }
        dialog.show();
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
        currentItems = items == null ? new ArrayList<>() : new ArrayList<>(items);
        updateCategoryOptions(currentItems);
        list.removeAllViews();
        String query = value(searchInput).trim().toLowerCase(Locale.ROOT);
        int shown = 0;
        for (JewelryItem item : currentItems) {
            if (!"All categories".equals(selectedCategory)
                    && !selectedCategory.equals(item.category)) {
                continue;
            }
            if (!"All locations".equals(selectedLocation)
                    && !selectedLocation.equals(item.location)) {
                continue;
            }
            String searchable = (item.name + " " + item.sku + " " + item.category + " "
                    + item.epc + " " + item.location).toLowerCase(Locale.ROOT);
            if (!query.isEmpty() && !searchable.contains(query)) {
                continue;
            }
            addItemCard(item);
            shown++;
        }
        if (currentItems.isEmpty()) {
            addRow("No catalog items yet. Add a piece above or import a CSV.");
        } else if (shown == 0) {
            addRow("No items match the current search and filters.");
        }
    }

    private void updateCategoryOptions(List<JewelryItem> items) {
        Set<String> categories = new HashSet<>();
        Set<String> locations = new HashSet<>();
        for (JewelryItem item : items) {
            if (!item.category.trim().isEmpty()) {
                categories.add(item.category);
            }
            if (item.location != null && !item.location.trim().isEmpty()) {
                locations.add(item.location);
            }
        }
        List<String> options = new ArrayList<>();
        options.add("All categories");
        options.addAll(categories);
        if (!options.contains(selectedCategory)) {
            selectedCategory = "All categories";
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, options);
        categoryFilter.setAdapter(adapter);
        categoryFilter.setText(selectedCategory, false);
        List<String> locationOptions = new ArrayList<>();
        locationOptions.add("All locations");
        locationOptions.addAll(locations);
        if (!locationOptions.contains(selectedLocation)) {
            selectedLocation = "All locations";
        }
        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, locationOptions);
        locationFilter.setAdapter(locationAdapter);
        locationFilter.setText(selectedLocation, false);
    }

    private void addItemCard(JewelryItem item) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(10);
        card.setLayoutParams(cardParams);
        card.setRadius(dp(14));
        card.setCardElevation(dp(1));
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setPadding(dp(10), dp(10), dp(10), dp(10));

        if (!item.photoPath.isEmpty()) {
            ImageView thumbnail = new ImageView(this);
            thumbnail.setLayoutParams(new LinearLayout.LayoutParams(dp(82), dp(82)));
            thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Bitmap bitmap = decodePhoto(item.photoPath, 300);
            if (bitmap != null) {
                thumbnail.setImageBitmap(bitmap);
            }
            thumbnail.setOnClickListener(v -> showPhoto(item.photoPath));
            content.addView(thumbnail);
        }
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        detailsParams.leftMargin = dp(10);
        details.setLayoutParams(detailsParams);

        TextView title = new TextView(this);
        title.setText(item.name + "  ·  " + item.sku);
        title.setTextColor(getColor(R.color.ink));
        title.setTextSize(16);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        details.addView(title);
        String epc = item.epc == null ? "Not assigned" : item.epc;
        String subtitle = "ID: " + safe(item.jewelleryId) + "  ·  " + item.category
                + (safe(item.metalType).isEmpty() ? "" : "  ·  " + item.metalType)
                + (safe(item.purity).isEmpty() ? "" : "  ·  " + item.purity)
                + (item.location.isEmpty() ? "" : "  ·  " + item.location)
                + "\nEPC: " + epc + "\nStock: " + item.stockStatus.replace('_', ' ')
                + "  ·  Net weight: " + String.format(Locale.ROOT, "%.3f g",
                item.netWeightGrams == 0d ? item.weightGrams : item.netWeightGrams)
                + "  ·  Price: " + String.format(Locale.ROOT, "%.2f", item.price)
                + (item.photoPath.isEmpty() ? "\nNo photo" : "\nPhoto saved on device");
        TextView metadata = new TextView(this);
        metadata.setText(subtitle);
        metadata.setTextColor(getColor(R.color.muted));
        metadata.setTextSize(13);
        details.addView(metadata);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.END);
        MaterialButton edit = new MaterialButton(this, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        MaterialButton detailsButton = new MaterialButton(this, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        detailsButton.setText("Details");
        detailsButton.setOnClickListener(v -> showItemDetails(item));
        edit.setText("Edit");
        edit.setOnClickListener(v -> beginEdit(item));
        MaterialButton delete = new MaterialButton(this, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        delete.setText("Delete");
        delete.setOnClickListener(v -> confirmDelete(item));
        actions.addView(detailsButton);
        actions.addView(edit);
        actions.addView(delete);
        details.addView(actions);
        content.addView(details);
        card.addView(content);
        list.addView(card);
    }

    private void showItemDetails(JewelryItem item) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(18);
        content.setPadding(padding, padding, padding, padding);
        boolean photoUnavailable = false;
        if (!item.photoPath.isEmpty()) {
            ImageView image = new ImageView(this);
            image.setAdjustViewBounds(true);
            image.setMaxHeight(getResources().getDisplayMetrics().heightPixels / 3);
            Bitmap bitmap = decodePhoto(item.photoPath, 1200);
            if (bitmap != null) {
                image.setImageBitmap(bitmap);
            } else {
                image.setContentDescription("Jewellery photo unavailable");
                photoUnavailable = true;
            }
            content.addView(image);
        }
        TextView details = new TextView(this);
        details.setText("Jewellery ID: " + safe(item.jewelleryId)
                + "\nName: " + item.name
                + "\nSKU: " + item.sku
                + "\nEPC: " + safe(item.epc)
                + "\nTID: " + safe(item.tid)
                + "\nCategory: " + item.category
                + "\nMetal: " + safe(item.metalType)
                + "\nPurity: " + safe(item.purity)
                + "\nGross weight: " + String.format(Locale.ROOT, "%.3f g", item.grossWeightGrams)
                + "\nNet weight: " + String.format(Locale.ROOT, "%.3f g",
                item.netWeightGrams == 0d ? item.weightGrams : item.netWeightGrams)
                + "\nStone weight: " + String.format(Locale.ROOT, "%.3f g", item.stoneWeightGrams)
                + "\nPrice: " + String.format(Locale.ROOT, "%.2f", item.price)
                + "\nLocation: " + safe(item.location)
                + "\nStatus: " + item.stockStatus.replace('_', ' ')
                + (safe(item.description).isEmpty() ? "" : "\nDescription: " + item.description)
                + (photoUnavailable ? "\nPhoto file is unavailable." : ""));
        details.setTextColor(getColor(R.color.ink));
        content.addView(details);
        new MaterialAlertDialogBuilder(this).setTitle("Jewellery details")
                .setView(content).setPositiveButton("Close", null).show();
    }

    private void beginEdit(JewelryItem item) {
        nameInput.setText(item.name);
        jewelleryIdInput.setText(safe(item.jewelleryId));
        skuInput.setText(item.sku);
        categoryInput.setText(item.category);
        metalTypeInput.setText(safe(item.metalType));
        purityInput.setText(safe(item.purity));
        locationInput.setText(safe(item.location));
        grossWeightInput.setText(item.grossWeightGrams == 0d ? "" : Double.toString(item.grossWeightGrams));
        weightInput.setText(item.netWeightGrams == 0d
                ? (item.weightGrams == 0d ? "" : Double.toString(item.weightGrams))
                : Double.toString(item.netWeightGrams));
        stoneWeightInput.setText(item.stoneWeightGrams == 0d ? "" : Double.toString(item.stoneWeightGrams));
        priceInput.setText(item.price == 0d ? "" : Double.toString(item.price));
        epcInput.setText(item.epc == null ? "" : item.epc);
        tidInput.setText(safe(item.tid));
        descriptionInput.setText(safe(item.description));
        editingItemId = item.id;
        originalPhotoPath = item.photoPath;
        selectedPhotoPath = item.photoPath;
        saveButton.setText("Save changes");
        cancelEditButton.setVisibility(View.VISIBLE);
        updatePhotoPreview();
        message.setText("Editing " + item.sku + ".");
    }

    private void confirmDelete(JewelryItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete " + item.name + "?")
                .setMessage("This removes the catalog record and its locally stored photo. It does not erase existing inventory history.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> deleteItem(item))
                .show();
    }

    private void deleteItem(JewelryItem item) {
        repository.execute(() -> {
            try {
                repository.jewelryDao().deleteItem(item);
                boolean photoRemoved = deletePhotoFile(item.photoPath);
                runOnUiThread(() -> {
                    if (editingItemId == item.id) {
                        clearForm();
                    }
                    message.setText(photoRemoved
                            ? "Catalog item deleted."
                            : "Catalog item deleted; its photo could not be removed.");
                });
            } catch (Exception exception) {
                runOnUiThread(() -> message.setText("Delete failed: " + safeMessage(exception)));
            }
        });
    }

    private void choosePhoto(Uri uri) {
        if (uri == null) {
            return;
        }
        message.setText("Saving photo privately on this device…");
        repository.execute(() -> {
            try {
                File directory = new File(getFilesDir(), "jewelry_photos");
                if (!directory.exists() && !directory.mkdirs()) {
                    throw new IllegalStateException("Could not create the private photo folder.");
                }
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                try (InputStream input = getContentResolver().openInputStream(uri)) {
                    if (input == null) {
                        throw new IllegalStateException("The selected photo could not be opened.");
                    }
                    BitmapFactory.decodeStream(input, null, bounds);
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                    throw new IllegalArgumentException("The selected file is not a supported image.");
                }
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 1;
                while (bounds.outWidth / options.inSampleSize > 1600
                        || bounds.outHeight / options.inSampleSize > 1600) {
                    options.inSampleSize *= 2;
                }
                Bitmap bitmap;
                try (InputStream input = getContentResolver().openInputStream(uri)) {
                    if (input == null) {
                        throw new IllegalStateException("The selected photo could not be read.");
                    }
                    bitmap = BitmapFactory.decodeStream(input, null, options);
                }
                if (bitmap == null) {
                    throw new IllegalArgumentException("The selected photo could not be decoded.");
                }
                File photo = new File(directory, UUID.randomUUID().toString() + ".jpg");
                try (FileOutputStream output = new FileOutputStream(photo)) {
                    if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 86, output)) {
                        throw new IllegalStateException("Could not encode the selected photo.");
                    }
                } finally {
                    bitmap.recycle();
                }
                String newPath = photo.getAbsolutePath();
                String previousSelection = selectedPhotoPath;
                if (!previousSelection.isEmpty() && !previousSelection.equals(originalPhotoPath)) {
                    deletePhotoFile(previousSelection);
                }
                runOnUiThread(() -> {
                    selectedPhotoPath = newPath;
                    updatePhotoPreview();
                    message.setText("Photo ready. It is stored privately in this app on this device.");
                });
            } catch (Exception exception) {
                runOnUiThread(() -> message.setText("Photo could not be added: " + safeMessage(exception)));
            }
        });
    }

    private void showPhotoSourceOptions() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Add jewellery photo")
                .setItems(new String[]{"Take a photo", "Choose from gallery"}, (dialog, which) -> {
                    if (which == 0) {
                        capturePhoto();
                    } else {
                        photoLauncher.launch("image/*");
                    }
                })
                .show();
    }

    private void capturePhoto() {
        try {
            File directory = new File(getFilesDir(), "jewelry_photos");
            if (!directory.exists() && !directory.mkdirs()) {
                throw new IllegalStateException("Could not create the private photo folder.");
            }
            File photo = File.createTempFile("jewelry-camera-", ".jpg", directory);
            pendingCameraPath = photo.getAbsolutePath();
            Uri photoUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photo);
            cameraLauncher.launch(photoUri);
        } catch (Exception exception) {
            deletePhotoFile(pendingCameraPath);
            pendingCameraPath = "";
            message.setText("Camera could not be opened: " + safeMessage(exception));
        }
    }

    private void finishCameraCapture(Boolean captured) {
        String capturedPath = pendingCameraPath;
        pendingCameraPath = "";
        if (capturedPath.isEmpty()) {
            return;
        }
        if (!Boolean.TRUE.equals(captured)) {
            deletePhotoFile(capturedPath);
            message.setText("Photo capture was cancelled.");
            return;
        }
        if (!isReadableImage(capturedPath)) {
            deletePhotoFile(capturedPath);
            message.setText("The captured photo could not be read.");
            return;
        }
        String previousSelection = selectedPhotoPath;
        if (!previousSelection.isEmpty() && !previousSelection.equals(originalPhotoPath)) {
            deletePhotoFile(previousSelection);
        }
        selectedPhotoPath = capturedPath;
        updatePhotoPreview();
        message.setText("Photo ready. It is stored privately in this app on this device.");
    }

    private boolean isReadableImage(String path) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        return bounds.outWidth > 0 && bounds.outHeight > 0;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString("pendingCameraPath", pendingCameraPath);
        super.onSaveInstanceState(outState);
    }

    private void updatePhotoPreview() {
        if (selectedPhotoPath.isEmpty()) {
            photoPreview.setImageDrawable(null);
            photoPreview.setVisibility(View.GONE);
            return;
        }
        Bitmap bitmap = decodePhoto(selectedPhotoPath, 1200);
        if (bitmap == null) {
            photoPreview.setImageDrawable(null);
            photoPreview.setVisibility(View.GONE);
            message.setText("Saved photo file is unavailable; choose it again.");
            return;
        }
        photoPreview.setImageBitmap(bitmap);
        photoPreview.setVisibility(View.VISIBLE);
    }

    private void showPhoto(String path) {
        Bitmap bitmap = decodePhoto(path, 1600);
        if (bitmap == null) {
            message.setText("Photo file is unavailable.");
            return;
        }
        ImageView image = new ImageView(this);
        image.setImageBitmap(bitmap);
        image.setAdjustViewBounds(true);
        image.setMaxHeight(getResources().getDisplayMetrics().heightPixels * 2 / 3);
        new MaterialAlertDialogBuilder(this).setView(image).setPositiveButton("Close", null).show();
    }

    private Bitmap decodePhoto(String path, int maxDimension) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        while (bounds.outWidth / options.inSampleSize > maxDimension
                || bounds.outHeight / options.inSampleSize > maxDimension) {
            options.inSampleSize *= 2;
        }
        return BitmapFactory.decodeFile(path, options);
    }

    private boolean deletePhotoFile(String path) {
        if (path == null || path.isEmpty()) {
            return true;
        }
        try {
            File photoDirectory = new File(getFilesDir(), "jewelry_photos").getCanonicalFile();
            File photo = new File(path).getCanonicalFile();
            String permittedPrefix = photoDirectory.getPath() + File.separator;
            if (photo.getPath().startsWith(permittedPrefix)) {
                return !photo.exists() || photo.delete();
            }
            Log.w("JewelryCatalog", "Refused to delete a photo outside the app photo folder.");
        } catch (Exception exception) {
            Log.w("JewelryCatalog", "Could not delete a stored catalog photo.", exception);
        }
        return false;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void addRow(String text) {
        TextView row = new TextView(this);
        row.setText(text);
        row.setTextColor(getColor(R.color.muted));
        row.setTextSize(14);
        row.setPadding(4, 14, 4, 14);
        list.addView(row);
    }

    private void clearForm() {
        if (!selectedPhotoPath.isEmpty() && !selectedPhotoPath.equals(originalPhotoPath)) {
            deletePhotoFile(selectedPhotoPath);
        }
        nameInput.setText("");
        jewelleryIdInput.setText("");
        skuInput.setText("");
        categoryInput.setText("");
        metalTypeInput.setText("");
        purityInput.setText("");
        locationInput.setText("");
        weightInput.setText("");
        grossWeightInput.setText("");
        stoneWeightInput.setText("");
        priceInput.setText("");
        epcInput.setText("");
        tidInput.setText("");
        descriptionInput.setText("");
        editingItemId = 0;
        selectedPhotoPath = "";
        originalPhotoPath = "";
        saveButton.setText("Save jewelry item");
        cancelEditButton.setVisibility(View.GONE);
        updatePhotoPreview();
    }

    private String value(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String safeMessage(Exception exception) {
        String detail = exception.getMessage();
        return detail == null || detail.isEmpty() ? "unexpected file or database error" : detail;
    }
}
