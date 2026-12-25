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
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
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
import com.packseals.jewelryrfid.util.CatalogCsvParser;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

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
    private TextInputEditText searchInput;
    private MaterialAutoCompleteTextView categoryFilter;
    private ImageView photoPreview;
    private TextView message;
    private LinearLayout list;
    private MaterialButton saveButton;
    private MaterialButton cancelEditButton;
    private MaterialButton choosePhotoButton;
    private MaterialButton removePhotoButton;
    private String selectedPhotoPath = "";
    private String originalPhotoPath = "";
    private String selectedCategory = "All categories";
    private long editingItemId;
    private List<JewelryItem> currentItems = new ArrayList<>();
    private final ActivityResultLauncher<String[]> importLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::importCsv);
    private final ActivityResultLauncher<String> photoLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::choosePhoto);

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
        searchInput = findViewById(R.id.catalogSearch);
        categoryFilter = findViewById(R.id.categoryFilter);
        photoPreview = findViewById(R.id.photoPreview);
        message = findViewById(R.id.catalogMessage);
        list = findViewById(R.id.catalogList);
        saveButton = findViewById(R.id.saveItem);
        cancelEditButton = findViewById(R.id.cancelEdit);
        choosePhotoButton = findViewById(R.id.choosePhoto);
        removePhotoButton = findViewById(R.id.removePhoto);

        InventoryViewModel viewModel = new ViewModelProvider(this).get(InventoryViewModel.class);
        viewModel.items().observe(this, this::renderItems);
        saveButton.setOnClickListener(v -> saveItem());
        cancelEditButton.setOnClickListener(v -> clearForm());
        findViewById(R.id.importCsv).setOnClickListener(v ->
                importLauncher.launch(new String[]{"text/*", "application/csv", "application/vnd.ms-excel"}));
        choosePhotoButton.setOnClickListener(v -> photoLauncher.launch("image/*"));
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
                                + ". Check that its EPC and SKU are unique.");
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

    private void validateAgainstCatalog(CatalogCsvParser.Preview preview) {
        List<JewelryItem> accepted = new ArrayList<>();
        for (JewelryItem item : preview.validItems) {
            if (repository.jewelryDao().findBySku(item.sku) != null) {
                preview.errors.add("SKU " + item.sku + " already exists.");
            } else if (item.epc != null && repository.jewelryDao().findByEpc(item.epc) != null) {
                preview.errors.add("EPC " + item.epc + " is already assigned.");
            } else {
                accepted.add(item);
            }
        }
        preview.validItems.clear();
        preview.validItems.addAll(accepted);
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
                    try {
                        repository.jewelryDao().insertItems(toImport);
                        runOnUiThread(() -> message.setText(toImport.size()
                                + " item(s) imported; " + preview.errors.size() + " row(s) skipped."));
                    } catch (Exception exception) {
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
            addRow("No items match the current search and category filter.");
        }
    }

    private void updateCategoryOptions(List<JewelryItem> items) {
        Set<String> categories = new HashSet<>();
        for (JewelryItem item : items) {
            if (!item.category.trim().isEmpty()) {
                categories.add(item.category);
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
        String subtitle = item.category
                + (item.purity.isEmpty() ? "" : "  ·  " + item.purity)
                + (item.location.isEmpty() ? "" : "  ·  " + item.location)
                + "\nEPC: " + epc + "\nStock: " + item.stockStatus.replace('_', ' ')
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
        edit.setText("Edit");
        edit.setOnClickListener(v -> beginEdit(item));
        MaterialButton delete = new MaterialButton(this, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        delete.setText("Delete");
        delete.setOnClickListener(v -> confirmDelete(item));
        actions.addView(edit);
        actions.addView(delete);
        details.addView(actions);
        content.addView(details);
        card.addView(content);
        list.addView(card);
    }

    private void beginEdit(JewelryItem item) {
        nameInput.setText(item.name);
        skuInput.setText(item.sku);
        categoryInput.setText(item.category);
        purityInput.setText(item.purity);
        locationInput.setText(item.location);
        weightInput.setText(item.weightGrams == 0d ? "" : Double.toString(item.weightGrams));
        priceInput.setText(item.price == 0d ? "" : Double.toString(item.price));
        epcInput.setText(item.epc == null ? "" : item.epc);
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
        skuInput.setText("");
        categoryInput.setText("");
        purityInput.setText("");
        locationInput.setText("");
        weightInput.setText("");
        priceInput.setText("");
        epcInput.setText("");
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

    private String safeMessage(Exception exception) {
        String detail = exception.getMessage();
        return detail == null || detail.isEmpty() ? "unexpected file or database error" : detail;
    }
}
