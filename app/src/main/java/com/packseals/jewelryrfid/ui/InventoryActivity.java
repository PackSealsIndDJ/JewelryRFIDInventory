package com.packseals.jewelryrfid.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.packseals.jewelryrfid.R;
import com.packseals.jewelryrfid.data.InventoryObservation;
import com.packseals.jewelryrfid.data.InventoryRepository;
import com.packseals.jewelryrfid.data.InventorySession;
import com.packseals.jewelryrfid.data.JewelryItem;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class InventoryActivity extends AppCompatActivity {
    private InventoryRepository repository;
    private MaterialButton startButton;
    private MaterialButton recordButton;
    private MaterialButton finishButton;
    private TextInputEditText epcInput;
    private TextView summary;
    private TextView notice;
    private LinearLayout observations;
    private LinearLayout sessionHistory;
    private long activeSessionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);
        repository = InventoryRepository.getInstance(this);
        startButton = findViewById(R.id.startInventory);
        recordButton = findViewById(R.id.recordObservation);
        finishButton = findViewById(R.id.finishInventory);
        epcInput = findViewById(R.id.observedEpc);
        summary = findViewById(R.id.inventorySummary);
        notice = findViewById(R.id.inventoryNotice);
        observations = findViewById(R.id.observationList);
        sessionHistory = findViewById(R.id.sessionHistory);
        startButton.setOnClickListener(v -> startSession());
        recordButton.setOnClickListener(v -> recordObservation());
        finishButton.setOnClickListener(v -> finishSession());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshActiveSession();
    }

    private void refreshActiveSession() {
        repository.execute(() -> {
            InventorySession session = repository.jewelryDao().findOpenSession();
            List<InventorySession> history = repository.jewelryDao().getRecentSessions();
            runOnUiThread(() -> {
                showSession(session);
                renderSessionHistory(history);
            });
        });
    }

    private void startSession() {
        startButton.setEnabled(false);
        repository.execute(() -> {
            InventorySession session = repository.jewelryDao().findOpenSession();
            if (session == null) {
                session = new InventorySession();
                session.startedAt = System.currentTimeMillis();
                session.id = repository.jewelryDao().insertSession(session);
            }
            InventorySession current = session;
            runOnUiThread(() -> {
                showSession(current);
                notice.setText("Session open. Record EPCs you read from actual tags; entries are manual.");
                startButton.setEnabled(true);
            });
        });
    }

    private void recordObservation() {
        String epc = text(epcInput).trim().toUpperCase(Locale.ROOT);
        if (epc.isEmpty()) {
            notice.setText("Enter the EPC read from a physical tag.");
            return;
        }
        if (activeSessionId == 0) {
            notice.setText("Start an inventory session first.");
            return;
        }
        recordButton.setEnabled(false);
        repository.execute(() -> {
            try {
                if (repository.jewelryDao().countObservation(activeSessionId, epc) > 0) {
                    runOnUiThread(() -> {
                        notice.setText("This EPC was already recorded in this session.");
                        recordButton.setEnabled(true);
                    });
                    return;
                }
                JewelryItem item = repository.jewelryDao().findByEpc(epc);
                InventoryObservation observation = new InventoryObservation();
                observation.sessionId = activeSessionId;
                observation.epc = epc;
                observation.result = item == null || !"IN_STOCK".equals(item.stockStatus)
                        ? "UNEXPECTED" : "FOUND";
                observation.observedAt = System.currentTimeMillis();
                repository.jewelryDao().insertObservation(observation);
                List<InventoryObservation> items =
                        repository.jewelryDao().getObservations(activeSessionId);
                runOnUiThread(() -> {
                    epcInput.setText("");
                    notice.setText(item == null
                            ? "Recorded as unexpected: EPC is not registered in the catalog."
                            : ("FOUND".equals(observation.result)
                            ? "Recorded as found: " + item.name + "."
                            : "Unexpected stock state for " + item.name + ": "
                            + item.stockStatus.replace('_', ' ') + "."));
                    renderObservations(items);
                    recordButton.setEnabled(true);
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    notice.setText("Could not record observation: " + safeMessage(exception));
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
        repository.execute(() -> {
            try {
                InventorySession session = repository.jewelryDao().findOpenSession();
                if (session == null || session.id != activeSessionId) {
                    throw new IllegalStateException("The active inventory session could not be found.");
                }
                Set<String> expected = new HashSet<>();
                for (JewelryItem item : repository.jewelryDao().getItems()) {
                    if ("IN_STOCK".equals(item.stockStatus)
                            && item.epc != null && !item.epc.trim().isEmpty()) {
                        expected.add(item.epc);
                    }
                }
                Set<String> seen = new HashSet<>(
                        repository.jewelryDao().getObservedEpcs(session.id));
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
                session.endedAt = System.currentTimeMillis();
                session.status = "CLOSED";
                repository.jewelryDao().closeSession(session, missing);
                List<InventoryObservation> rows =
                        repository.jewelryDao().getObservations(session.id);
                List<InventorySession> sessions = repository.jewelryDao().getRecentSessions();
                runOnUiThread(() -> {
                    activeSessionId = 0;
                    showSession(null);
                    summary.setText("Session complete\nFound: " + session.foundCount
                            + "    Missing: " + session.missingCount
                            + "    Unexpected: " + session.unexpectedCount);
                    notice.setText("Comparison used the current catalog EPC list and manual observations.");
                    renderObservations(rows);
                    renderSessionHistory(sessions);
                    finishButton.setEnabled(true);
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    notice.setText("Could not finish session: " + safeMessage(exception));
                    finishButton.setEnabled(true);
                });
            }
        });
    }

    private void showSession(InventorySession session) {
        activeSessionId = session == null ? 0 : session.id;
        boolean active = session != null;
        startButton.setText(active ? "Inventory session in progress" : "Start inventory session");
        startButton.setEnabled(!active);
        recordButton.setEnabled(active);
        finishButton.setEnabled(active);
        if (active) {
            summary.setText("Session #" + session.id + " · started "
                    + android.text.format.DateFormat.format("MMM d, HH:mm", session.startedAt));
            repository.execute(() -> {
                List<InventoryObservation> rows =
                        repository.jewelryDao().getObservations(session.id);
                runOnUiThread(() -> renderObservations(rows));
            });
        }
    }

    private void renderObservations(List<InventoryObservation> rows) {
        observations.removeAllViews();
        for (InventoryObservation row : rows) {
            TextView line = new TextView(this);
            line.setText(row.result + "  ·  " + row.epc);
            line.setTextColor("FOUND".equals(row.result) ? 0xFF276749 : 0xFF9B2C2C);
            line.setTextSize(14);
            line.setPadding(4, 12, 4, 12);
            observations.addView(line);
            View divider = new View(this);
            divider.setBackgroundColor(0xFFE4D9CC);
            observations.addView(divider, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
        }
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
                    + " · Unexpected " + session.unexpectedCount;
            addSessionHistoryRow("#" + session.id + " · " + started + "\n" + status);
        }
    }

    private void addSessionHistoryRow(String text) {
        TextView row = new TextView(this);
        row.setText(text);
        row.setTextColor(getColor(R.color.ink));
        row.setTextSize(14);
        row.setPadding(4, 12, 4, 12);
        sessionHistory.addView(row);
        View divider = new View(this);
        divider.setBackgroundColor(0xFFE4D9CC);
        sessionHistory.addView(divider, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1));
    }

    private String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private String safeMessage(Exception exception) {
        return exception.getMessage() == null ? "database operation failed" : exception.getMessage();
    }
}
