package com.packseals.jewelryrfid.ui;

import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.packseals.jewelryrfid.R;
import com.packseals.jewelryrfid.data.InventoryObservation;
import com.packseals.jewelryrfid.data.InventoryRepository;
import com.packseals.jewelryrfid.data.InventorySession;
import com.packseals.jewelryrfid.data.JewelryItem;
import com.packseals.jewelryrfid.rfid.NationG2RfidReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class InventoryActivity extends AppCompatActivity {
    private InventoryRepository repository;
    private MaterialButton startButton;
    private MaterialButton recordButton;
    private MaterialButton finishButton;
    private MaterialButton scanButton;
    private MaterialButton clearScanButton;
    private TextInputEditText epcInput;
    private MaterialAutoCompleteTextView categoryFilter;
    private MaterialAutoCompleteTextView locationFilter;
    private MaterialButtonToggleGroup resultFilters;
    private TextInputEditText resultSearch;
    private TextView summary;
    private TextView notice;
    private LinearLayout observations;
    private LinearLayout sessionHistory;
    private long activeSessionId;
    private String selectedCategory = "All categories";
    private String selectedLocation = "All locations";
    private String selectedResultFilter = "ALL";
    private List<InventoryObservation> currentObservations = new ArrayList<>();
    private List<JewelryItem> currentCatalog = new ArrayList<>();
    private final NationG2RfidReader reader = NationG2RfidReader.getInstance();
    private final NationG2RfidReader.Listener readerListener = new NationG2RfidReader.Listener() {
        @Override
        public void onTagRead(NationG2RfidReader.TagRead tag) {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed() && activeSessionId != 0) {
                    recordObservation(tag.epc, tag.tid, tag.rssi, tag.antennaId,
                            tag.readCount, false);
                }
            });
        }

        @Override
        public void onStateChanged(String status, boolean connected, boolean scanning) {
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                notice.setText(status);
                scanButton.setText(scanning ? "Stop RFID scan" : "Start RFID scan");
                scanButton.setEnabled(activeSessionId != 0);
            });
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);
        repository = InventoryRepository.getInstance(this);
        startButton = findViewById(R.id.startInventory);
        recordButton = findViewById(R.id.recordObservation);
        finishButton = findViewById(R.id.finishInventory);
        scanButton = findViewById(R.id.toggleRfidScan);
        clearScanButton = findViewById(R.id.clearInventoryScan);
        epcInput = findViewById(R.id.observedEpc);
        categoryFilter = findViewById(R.id.inventoryCategoryFilter);
        locationFilter = findViewById(R.id.inventoryLocationFilter);
        resultFilters = findViewById(R.id.inventoryResultFilters);
        resultSearch = findViewById(R.id.inventoryResultSearch);
        summary = findViewById(R.id.inventorySummary);
        notice = findViewById(R.id.inventoryNotice);
        observations = findViewById(R.id.observationList);
        sessionHistory = findViewById(R.id.sessionHistory);
        startButton.setOnClickListener(v -> startSession());
        recordButton.setOnClickListener(v -> recordObservation());
        finishButton.setOnClickListener(v -> finishSession());
        scanButton.setOnClickListener(v -> toggleRfidScan());
        clearScanButton.setOnClickListener(v -> clearCurrentScan());
        categoryFilter.setOnItemClickListener((parent, view, position, id) ->
                selectedCategory = (String) parent.getItemAtPosition(position));
        locationFilter.setOnItemClickListener((parent, view, position, id) ->
                selectedLocation = (String) parent.getItemAtPosition(position));
        resultFilters.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            if (checkedId == R.id.inventoryFilterFound) {
                selectedResultFilter = "FOUND";
            } else if (checkedId == R.id.inventoryFilterMissing) {
                selectedResultFilter = "MISSING";
            } else if (checkedId == R.id.inventoryFilterUnexpected) {
                selectedResultFilter = "UNEXPECTED";
            } else {
                selectedResultFilter = "ALL";
            }
            renderFilteredObservations();
        });
        resultSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderFilteredObservations();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshActiveSession();
    }

    @Override
    protected void onStop() {
        reader.close(null);
        super.onStop();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == 619 && event.getRepeatCount() == 0) {
            toggleRfidScan();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void refreshActiveSession() {
        repository.execute(() -> {
            InventorySession session = repository.jewelryDao().findOpenSession();
            List<InventorySession> history = repository.jewelryDao().getRecentSessions();
            List<JewelryItem> catalog = repository.jewelryDao().getItems();
            runOnUiThread(() -> {
                if (session != null) {
                    selectedCategory = filterSelection(session.categoryFilter, "All categories");
                    selectedLocation = filterSelection(session.locationFilter, "All locations");
                }
                updateInventoryFilterOptions(catalog);
                showSession(session);
                renderSessionHistory(history);
            });
        });
    }

    private void startSession() {
        startButton.setEnabled(false);
        String category = "All categories".equals(selectedCategory) ? null : selectedCategory;
        String location = "All locations".equals(selectedLocation) ? null : selectedLocation;
        repository.execute(() -> {
            InventorySession session = repository.jewelryDao().findOpenSession();
            if (session == null) {
                session = new InventorySession();
                session.startedAt = System.currentTimeMillis();
                session.categoryFilter = category;
                session.locationFilter = location;
                session.id = repository.jewelryDao().insertSession(session);
            }
            InventorySession current = session;
            runOnUiThread(() -> {
                showSession(current);
                notice.setText("Session open. RFID inventory is starting; manual EPC entry is also available.");
                startButton.setEnabled(true);
            });
        });
    }

    private void toggleRfidScan() {
        if (activeSessionId == 0) {
            notice.setText("Start an inventory session before scanning.");
            return;
        }
        if (reader.isScanning()) {
            reader.stopInventory(error -> {
                if (error != null) {
                    runOnUiThread(() -> notice.setText("Could not stop reader: " + safeMessage(error)));
                }
            });
        } else {
            startReaderScan();
        }
    }

    private void startReaderScan() {
        if (activeSessionId == 0 || reader.isScanning()) {
            return;
        }
        reader.startInventory(readerListener, false, error -> {
            if (error != null) {
                runOnUiThread(() -> notice.setText("RFID scan unavailable: " + safeMessage(error)
                        + ". You can still enter EPCs manually."));
            }
        });
    }

    private void clearCurrentScan() {
        if (activeSessionId == 0) {
            notice.setText("Start an inventory session before clearing a scan.");
            return;
        }
        clearScanButton.setEnabled(false);
        long sessionId = activeSessionId;
        reader.stopInventory(error -> {
            if (error != null) {
                runOnUiThread(() -> {
                    notice.setText("Could not stop the reader before clearing: " + safeMessage(error));
                    clearScanButton.setEnabled(true);
                });
                return;
            }
            repository.execute(() -> {
                try {
                    InventorySession open = repository.jewelryDao().findOpenSession();
                    if (open == null || open.id != sessionId) {
                        throw new IllegalStateException("The active inventory session changed.");
                    }
                    repository.jewelryDao().clearObservations(sessionId);
                    runOnUiThread(() -> {
                        notice.setText("Current scan cleared; expected inventory is unchanged.");
                        clearScanButton.setEnabled(true);
                        refreshActiveSession();
                    });
                } catch (Exception exception) {
                    runOnUiThread(() -> {
                        notice.setText("Could not clear scan: " + safeMessage(exception));
                        clearScanButton.setEnabled(true);
                    });
                }
            });
        });
    }

    private void recordObservation() {
        recordObservation(text(epcInput), null, null, null, true);
    }

    private void recordObservation(String epcValue, String tid, Integer rssi,
                                   Integer antennaId, boolean manual) {
        recordObservation(epcValue, tid, rssi, antennaId, 1, manual);
    }

    private void recordObservation(String epcValue, String tid, Integer rssi,
                                   Integer antennaId, int readCount, boolean manual) {
        String epc = epcValue.trim().toUpperCase(Locale.ROOT);
        if (epc.isEmpty()) {
            if (manual) {
                notice.setText("Enter the EPC read from a physical tag.");
            }
            return;
        }
        if (activeSessionId == 0) {
            notice.setText("Start an inventory session first.");
            return;
        }
        long sessionId = activeSessionId;
        recordButton.setEnabled(false);
        repository.execute(() -> {
            try {
                InventorySession openSession = repository.jewelryDao().findOpenSession();
                String category = openSession == null ? null : openSession.categoryFilter;
                String location = openSession == null ? null : openSession.locationFilter;
                InventoryObservation observation =
                        repository.jewelryDao().findObservation(sessionId, epc);
                boolean repeatedRead = observation != null;
                JewelryItem item = null;
                if (repeatedRead) {
                    observation.readCount += readCount;
                    observation.observedAt = System.currentTimeMillis();
                    if (tid != null && !tid.trim().isEmpty()) {
                        observation.tid = tid;
                    }
                    if (rssi != null) {
                        observation.rssi = rssi;
                    }
                    if (antennaId != null) {
                        observation.antennaId = antennaId;
                    }
                    repository.jewelryDao().updateObservation(observation);
                } else {
                    item = repository.jewelryDao().findByEpc(epc);
                    observation = new InventoryObservation();
                    observation.sessionId = sessionId;
                    observation.epc = epc;
                    observation.result = !matchesExpected(item, category, location)
                            ? "UNEXPECTED" : "FOUND";
                    observation.tid = tid;
                    observation.rssi = rssi;
                    observation.antennaId = antennaId;
                    observation.readCount = readCount;
                    observation.observedAt = System.currentTimeMillis();
                    repository.jewelryDao().insertObservation(observation);
                }
                List<InventoryObservation> items =
                        repository.jewelryDao().getObservations(sessionId);
                List<JewelryItem> catalog = repository.jewelryDao().getItems();
                int uniqueEpcs = repository.jewelryDao().countUniqueEpcsRead(sessionId);
                int totalReads = repository.jewelryDao().countTotalReads(sessionId);
                int found = repository.jewelryDao().countFound(sessionId);
                int unexpected = repository.jewelryDao().countUnexpected(sessionId);
                Set<String> seen = new HashSet<>(repository.jewelryDao().getObservedEpcs(sessionId));
                int expectedCount = countExpected(catalog, category, location);
                int provisionalMissing = 0;
                for (JewelryItem catalogItem : catalog) {
                    if (matchesExpected(catalogItem, category, location)
                            && !seen.contains(catalogItem.epc)) {
                        provisionalMissing++;
                    }
                }
                List<InventoryObservation> liveRows =
                        withProvisionalItems(items, catalog, seen, sessionId, category, location);
                String resultText = observation.result;
                int unseenCount = provisionalMissing;
                int completion = expectedCount == 0 ? 0 : Math.round(found * 100f / expectedCount);
                runOnUiThread(() -> {
                    if (manual) {
                        epcInput.setText("");
                        notice.setText((repeatedRead ? "Repeated manual read counted. " : "Manual EPC recorded. ")
                                + ("FOUND".equals(resultText) ? "Found." : "Unexpected."));
                    }
                    summary.setText("Unique EPCs read: " + uniqueEpcs + " · total reads: " + totalReads
                            + "\nExpected: " + expectedCount + " · Found: " + found
                            + " · Missing (provisional): "
                            + unseenCount + " · Unexpected: " + unexpected);
                    summary.append("\nCompletion: " + completion + "%");
                    renderObservations(liveRows, catalog);
                    recordButton.setEnabled(true);
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    if (manual) {
                        notice.setText("Could not record observation: " + safeMessage(exception));
                    }
                    recordButton.setEnabled(true);
                });
            }
        });
    }

    private void finishSession() {
        if (activeSessionId == 0) {
            notice.setText("There is no active session to finish.");
            return;
        }
        finishButton.setEnabled(false);
        long sessionId = activeSessionId;
        scanButton.setEnabled(false);
        reader.stopInventory(stopError -> {
            if (stopError != null) {
                runOnUiThread(() -> {
                    notice.setText("Could not stop RFID scan: " + safeMessage(stopError));
                    finishButton.setEnabled(true);
                    scanButton.setEnabled(true);
                });
                return;
            }
            repository.execute(() -> {
                try {
                    InventorySession session = repository.jewelryDao().findOpenSession();
                    if (session == null || session.id != sessionId) {
                        throw new IllegalStateException("The active inventory session could not be found.");
                    }
                    List<JewelryItem> catalog = repository.jewelryDao().getItems();
                    Set<String> expected = new HashSet<>();
                    for (JewelryItem item : catalog) {
                        if (matchesExpected(item, session.categoryFilter, session.locationFilter)) {
                            expected.add(item.epc);
                        }
                    }
                    Set<String> seen = new HashSet<>(
                            repository.jewelryDao().getObservedEpcs(session.id));
                    int uniqueEpcs = repository.jewelryDao().countUniqueEpcsRead(session.id);
                    int totalReads = repository.jewelryDao().countTotalReads(session.id);
                    expected.removeAll(seen);
                    List<InventoryObservation> missing = new ArrayList<>();
                    for (String epc : expected) {
                        InventoryObservation observation = new InventoryObservation();
                        observation.sessionId = session.id;
                        observation.epc = epc;
                        observation.result = "MISSING";
                        observation.observedAt = System.currentTimeMillis();
                        missing.add(observation);
                    }
                    session.foundCount = repository.jewelryDao().countFound(session.id);
                    session.unexpectedCount = repository.jewelryDao().countUnexpected(session.id);
                    session.missingCount = expected.size();
                    session.uniqueEpcCount = uniqueEpcs;
                    session.totalReadCount = totalReads;
                    session.endedAt = System.currentTimeMillis();
                    session.status = "CLOSED";
                    repository.jewelryDao().closeSession(session, missing);
                    List<InventoryObservation> rows =
                            repository.jewelryDao().getObservations(session.id);
                    List<InventorySession> sessions = repository.jewelryDao().getRecentSessions();
                    runOnUiThread(() -> {
                        activeSessionId = 0;
                        showSession(null);
                        summary.setText("Session complete · Unique EPCs read: " + uniqueEpcs
                                + " · total reads: " + totalReads + "\nExpected: "
                                + (session.foundCount + session.missingCount) + " · Found: "
                                + session.foundCount + " · Missing: " + session.missingCount
                                + " · Unexpected: " + session.unexpectedCount);
                        notice.setText("Verification finalized from the current catalog and recorded RFID reads.");
                        renderObservations(rows, catalog);
                        renderSessionHistory(sessions);
                        finishButton.setEnabled(true);
                    });
                } catch (Exception exception) {
                    runOnUiThread(() -> {
                        notice.setText("Could not finish session: " + safeMessage(exception));
                        finishButton.setEnabled(true);
                        scanButton.setEnabled(true);
                    });
                }
            });
        });
    }

    private void showSession(InventorySession session) {
        activeSessionId = session == null ? 0 : session.id;
        boolean active = session != null;
        if (active) {
            selectedCategory = filterSelection(session.categoryFilter, "All categories");
            selectedLocation = filterSelection(session.locationFilter, "All locations");
        }
        categoryFilter.setText(selectedCategory, false);
        locationFilter.setText(selectedLocation, false);
        categoryFilter.setEnabled(!active);
        locationFilter.setEnabled(!active);
        startButton.setText(active ? "Inventory session in progress" : "Start inventory session");
        startButton.setEnabled(!active);
        recordButton.setEnabled(active);
        finishButton.setEnabled(active);
        clearScanButton.setEnabled(active);
        scanButton.setText(reader.isScanning() ? "Stop RFID scan" : "Start RFID scan");
        scanButton.setEnabled(active);
        if (active) {
            summary.setText("Session #" + session.id + " · started "
                    + android.text.format.DateFormat.format("MMM d, HH:mm", session.startedAt));
            if (!reader.isScanning()) {
                startReaderScan();
            }
            repository.execute(() -> {
                List<InventoryObservation> rows =
                        repository.jewelryDao().getObservations(session.id);
                List<JewelryItem> catalog = repository.jewelryDao().getItems();
                Set<String> seen = new HashSet<>(repository.jewelryDao().getObservedEpcs(session.id));
                int uniqueEpcs = repository.jewelryDao().countUniqueEpcsRead(session.id);
                int totalReads = repository.jewelryDao().countTotalReads(session.id);
                int found = repository.jewelryDao().countFound(session.id);
                int unexpected = repository.jewelryDao().countUnexpected(session.id);
                int expectedCount = countExpected(
                        catalog, session.categoryFilter, session.locationFilter);
                int provisionalMissing = 0;
                for (JewelryItem item : catalog) {
                    if (matchesExpected(item, session.categoryFilter, session.locationFilter)
                            && !seen.contains(item.epc)) {
                        provisionalMissing++;
                    }
                }
                List<InventoryObservation> displayRows =
                        withProvisionalItems(rows, catalog, seen, session.id,
                                session.categoryFilter, session.locationFilter);
                int unseenCount = provisionalMissing;
                int completion = expectedCount == 0 ? 0 : Math.round(found * 100f / expectedCount);
                runOnUiThread(() -> {
                    summary.setText("Unique EPCs read: " + uniqueEpcs + " · total reads: " + totalReads
                            + "\nExpected: " + expectedCount + " · Found: " + found
                            + " · Missing (provisional): " + unseenCount
                            + " · Unexpected: " + unexpected + "\nCompletion: " + completion + "%");
                    renderObservations(displayRows, catalog);
                });
            });
        }
    }

    private List<InventoryObservation> withProvisionalItems(
            List<InventoryObservation> observed, List<JewelryItem> catalog,
            Set<String> seen, long sessionId, String category, String location) {
        List<InventoryObservation> display = new ArrayList<>(observed);
        for (JewelryItem item : catalog) {
            if (matchesExpected(item, category, location) && !seen.contains(item.epc)) {
                InventoryObservation provisional = new InventoryObservation();
                provisional.sessionId = sessionId;
                provisional.epc = item.epc;
                provisional.result = "NOT YET OBSERVED";
                provisional.readCount = 0;
                display.add(provisional);
            }
        }
        return display;
    }

    private int countExpected(List<JewelryItem> catalog, String category, String location) {
        int expected = 0;
        for (JewelryItem item : catalog) {
            if (matchesExpected(item, category, location)) {
                expected++;
            }
        }
        return expected;
    }

    private boolean matchesExpected(JewelryItem item, String category, String location) {
        return item != null && "IN_STOCK".equals(item.stockStatus)
                && item.epc != null && !item.epc.trim().isEmpty()
                && (category == null || category.isEmpty() || category.equals(item.category))
                && (location == null || location.isEmpty() || location.equals(item.location));
    }

    private String filterSelection(String value, String allLabel) {
        return value == null || value.trim().isEmpty() ? allLabel : value;
    }

    private void updateInventoryFilterOptions(List<JewelryItem> catalog) {
        Set<String> categories = new java.util.TreeSet<>();
        Set<String> locations = new java.util.TreeSet<>();
        categories.add("All categories");
        locations.add("All locations");
        for (JewelryItem item : catalog) {
            if (item.category != null && !item.category.trim().isEmpty()) {
                categories.add(item.category.trim());
            }
            if (item.location != null && !item.location.trim().isEmpty()) {
                locations.add(item.location.trim());
            }
        }
        categoryFilter.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, new ArrayList<>(categories)));
        locationFilter.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, new ArrayList<>(locations)));
        categoryFilter.setText(selectedCategory, false);
        locationFilter.setText(selectedLocation, false);
    }

    private void renderObservations(List<InventoryObservation> rows, List<JewelryItem> catalog) {
        currentObservations = new ArrayList<>(rows);
        currentCatalog = new ArrayList<>(catalog);
        renderFilteredObservations();
    }

    private void renderFilteredObservations() {
        observations.removeAllViews();
        Map<String, JewelryItem> itemsByEpc = new HashMap<>();
        for (JewelryItem item : currentCatalog) {
            if (item.epc != null && !item.epc.isEmpty()) {
                itemsByEpc.put(item.epc.toUpperCase(Locale.ROOT), item);
            }
        }
        String query = text(resultSearch).trim().toLowerCase(Locale.ROOT);
        int serialNumber = 1;
        for (InventoryObservation row : currentObservations) {
            if (!matchesSelectedResult(row.result)) {
                continue;
            }
            JewelryItem item = itemsByEpc.get(row.epc == null ? "" : row.epc.toUpperCase(Locale.ROOT));
            String searchable = row.epc + " " + (item == null ? "" : item.name + " "
                    + item.sku + " " + safe(item.jewelleryId));
            if (!query.isEmpty() && !searchable.toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = dp(8);
            card.setLayoutParams(cardParams);
            card.setRadius(dp(12));
            card.setCardElevation(dp(1));
            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.HORIZONTAL);
            content.setPadding(dp(10), dp(10), dp(10), dp(10));
            if (item != null && item.photoPath != null && !item.photoPath.isEmpty()) {
                ImageView photo = new ImageView(this);
                photo.setLayoutParams(new LinearLayout.LayoutParams(dp(72), dp(72)));
                photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Bitmap bitmap = decodeInventoryPhoto(item.photoPath);
                if (bitmap != null) {
                    photo.setImageBitmap(bitmap);
                } else {
                    photo.setContentDescription("Jewellery photo unavailable");
                }
                content.addView(photo);
            }
            TextView line = new TextView(this);
            String productDetails = item == null ? "Unregistered tag"
                    : item.name + "\nJewellery ID: " + safe(item.jewelleryId)
                    + " · SKU: " + item.sku + "\nCategory: " + item.category
                    + " · Weight: " + String.format(Locale.ROOT, "%.3f g",
                    item.netWeightGrams == 0d ? item.weightGrams : item.netWeightGrams);
            line.setText(serialNumber++ + ". " + row.result + "\n" + productDetails
                    + "\nEPC: " + row.epc
                    + (row.tid == null || row.tid.isEmpty() ? "" : "\nTID: " + row.tid)
                    + (row.rssi == null ? "" : " · RSSI: " + row.rssi + " dBm")
                    + (row.antennaId == null ? "" : " · Antenna: " + row.antennaId)
                    + (row.readCount > 0 ? "\nReads: " + row.readCount : ""));
            line.setTextColor("FOUND".equals(row.result) ? 0xFF276749
                    : ("UNEXPECTED".equals(row.result) ? 0xFFB05D00
                    : ("NOT YET OBSERVED".equals(row.result) ? 0xFF716A64 : 0xFF9B2C2C)));
            line.setTextSize(14);
            line.setPadding(dp(10), dp(4), dp(4), dp(4));
            content.addView(line, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(content);
            observations.addView(card);
        }
    }

    private boolean matchesSelectedResult(String result) {
        if ("ALL".equals(selectedResultFilter)) {
            return true;
        }
        if ("MISSING".equals(selectedResultFilter)) {
            return "MISSING".equals(result) || "NOT YET OBSERVED".equals(result);
        }
        return selectedResultFilter.equals(result);
    }

    private String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private Bitmap decodeInventoryPhoto(String path) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        while (bounds.outWidth / options.inSampleSize > 300
                || bounds.outHeight / options.inSampleSize > 300) {
            options.inSampleSize *= 2;
        }
        return BitmapFactory.decodeFile(path, options);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void renderSessionHistory(List<InventorySession> sessions) {
        sessionHistory.removeAllViews();
        if (sessions.isEmpty()) {
            addSessionHistoryRow("No inventory sessions recorded yet.");
            return;
        }
        for (InventorySession session : sessions) {
            String started = android.text.format.DateFormat.format(
                    "MMM d, yyyy HH:mm", session.startedAt).toString();
            String status = "OPEN".equals(session.status) ? "In progress"
                    : "Found " + session.foundCount + " · Missing " + session.missingCount
                    + " · Unexpected " + session.unexpectedCount + " · Unique "
                    + session.uniqueEpcCount + " / reads " + session.totalReadCount;
            addSessionHistoryRow("#" + session.id + " · " + started + "\n" + status,
                    () -> showHistoricalSession(session.id));
        }
    }

    private void addSessionHistoryRow(String text) {
        addSessionHistoryRow(text, null);
    }

    private void addSessionHistoryRow(String text, Runnable onClick) {
        TextView row = new TextView(this);
        row.setText(text);
        row.setTextColor(getColor(R.color.ink));
        row.setTextSize(14);
        row.setPadding(4, 12, 4, 12);
        if (onClick != null) {
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(view -> onClick.run());
        }
        sessionHistory.addView(row);
        View divider = new View(this);
        divider.setBackgroundColor(0xFFE4D9CC);
        sessionHistory.addView(divider, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1));
    }

    private void showHistoricalSession(long sessionId) {
        if (activeSessionId != 0) {
            notice.setText("Finish the active session before opening a previous report.");
            return;
        }
        repository.execute(() -> {
            InventorySession selected = null;
            for (InventorySession candidate : repository.jewelryDao().getAllSessions()) {
                if (candidate.id == sessionId) {
                    selected = candidate;
                    break;
                }
            }
            if (selected == null) {
                runOnUiThread(() -> notice.setText("That inventory session is no longer available."));
                return;
            }
            List<InventoryObservation> rows = repository.jewelryDao().getObservations(sessionId);
            List<JewelryItem> catalog = repository.jewelryDao().getItems();
            InventorySession report = selected;
            runOnUiThread(() -> {
                summary.setText("Previous session #" + report.id + " · Expected: "
                        + (report.foundCount + report.missingCount) + " · Found: "
                        + report.foundCount + " · Missing: " + report.missingCount
                        + " · Unexpected: " + report.unexpectedCount
                        + " · Unique EPCs: " + report.uniqueEpcCount
                        + " · Reads: " + report.totalReadCount);
                notice.setText("Showing saved results. Select another session below or start a new verification.");
                renderObservations(rows, catalog);
            });
        });
    }

    private String safeMessage(Exception exception) {
        return exception.getMessage() == null ? "database operation failed" : exception.getMessage();
    }
}
