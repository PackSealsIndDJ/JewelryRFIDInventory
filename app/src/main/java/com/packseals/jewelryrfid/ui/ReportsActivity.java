package com.packseals.jewelryrfid.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.packseals.jewelryrfid.R;
import com.packseals.jewelryrfid.data.InventorySession;
import com.packseals.jewelryrfid.data.InventoryRepository;
import com.packseals.jewelryrfid.data.InventoryObservation;
import com.packseals.jewelryrfid.data.JewelryItem;
import com.packseals.jewelryrfid.data.SaleRecord;
import com.packseals.jewelryrfid.data.StockMovement;
import com.packseals.jewelryrfid.util.CsvCodec;
import com.packseals.jewelryrfid.util.UserSession;
import java.io.OutputStream;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;

public class ReportsActivity extends AppCompatActivity {
    private InventoryRepository repository;
    private TextView summary;
    private TextView message;
    private MaterialButton shareExportButton;
    private Uri lastExportUri;
    private String lastExportMime;
    private CsvExport pendingCsvExport = CsvExport.CATALOG;
    private PdfExport pendingPdfExport = PdfExport.CATALOG;
    private final ActivityResultLauncher<String> csvLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("text/csv"),
                    this::exportCsv);
    private final ActivityResultLauncher<String> pdfLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/pdf"),
                    this::exportPdf);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!UserSession.requireAdmin(this)) {
            return;
        }
        setContentView(R.layout.activity_reports);
        repository = InventoryRepository.getInstance(this);
        summary = findViewById(R.id.reportSummary);
        message = findViewById(R.id.exportMessage);
        shareExportButton = findViewById(R.id.shareLastExport);
        shareExportButton.setOnClickListener(v -> shareLastExport());
        MaterialButton csv = findViewById(R.id.exportCsv);
        MaterialButton pdf = findViewById(R.id.exportPdf);
        MaterialButton sales = findViewById(R.id.exportSales);
        MaterialButton movements = findViewById(R.id.exportMovements);
        MaterialButton sessions = findViewById(R.id.exportInventorySessions);
        MaterialButton inventoryDetailsCsv = findViewById(R.id.exportInventoryDetailsCsv);
        MaterialButton inventoryDetailsPdf = findViewById(R.id.exportInventoryDetailsPdf);
        csv.setOnClickListener(v -> {
            pendingCsvExport = CsvExport.CATALOG;
            csvLauncher.launch("jewelry-catalog.csv");
        });
        pdf.setOnClickListener(v -> {
            pendingPdfExport = PdfExport.CATALOG;
            pdfLauncher.launch("jewelry-catalog.pdf");
        });
        sales.setOnClickListener(v -> {
            pendingCsvExport = CsvExport.SALES;
            csvLauncher.launch("jewelry-sales.csv");
        });
        movements.setOnClickListener(v -> {
            pendingCsvExport = CsvExport.MOVEMENTS;
            csvLauncher.launch("jewelry-stock-movements.csv");
        });
        sessions.setOnClickListener(v -> {
            pendingCsvExport = CsvExport.SESSIONS;
            csvLauncher.launch("jewelry-inventory-sessions.csv");
        });
        inventoryDetailsCsv.setOnClickListener(v -> {
            pendingCsvExport = CsvExport.INVENTORY_DETAILS;
            csvLauncher.launch("latest-inventory-details.csv");
        });
        inventoryDetailsPdf.setOnClickListener(v -> {
            pendingPdfExport = PdfExport.INVENTORY_DETAILS;
            pdfLauncher.launch("latest-inventory-report.pdf");
        });
        repository.execute(() -> {
            List<JewelryItem> items = repository.jewelryDao().getItems();
            int tagged = 0;
            int inStock = 0;
            int sold = 0;
            for (JewelryItem item : items) {
                if (item.epc != null && !item.epc.isEmpty()) {
                    tagged++;
                }
                if ("IN_STOCK".equals(item.stockStatus)) {
                    inStock++;
                } else if ("SOLD".equals(item.stockStatus)) {
                    sold++;
                }
            }
            int taggedCount = tagged;
            int inStockCount = inStock;
            int soldCount = sold;
            runOnUiThread(() -> summary.setText("Local catalog\n"
                    + items.size() + " items · " + taggedCount + " with EPC recorded\n"
                    + inStockCount + " in stock · " + soldCount + " sold\n\n"
                    + "Export files are created only after you choose a save location."));
        });
    }

    private void exportPdf(Uri uri) {
        if (uri == null) {
            return;
        }
        PdfExport exportKind = pendingPdfExport;
        message.setText("Preparing export…");
        repository.execute(() -> {
            try {
                List<JewelryItem> items = repository.jewelryDao().getItems();
                try (OutputStream output = getContentResolver().openOutputStream(uri, "wt")) {
                    if (output == null) {
                        throw new IllegalStateException("The selected destination could not be opened.");
                    }
                    if (exportKind == PdfExport.INVENTORY_DETAILS) {
                        InventorySession session = latestClosedSession(
                                repository.jewelryDao().getAllSessions());
                        writeInventoryPdf(output, session,
                                repository.jewelryDao().getObservations(session.id), items);
                    } else {
                        writePdf(output, items);
                    }
                }
                runOnUiThread(() -> {
                    lastExportUri = uri;
                    lastExportMime = "application/pdf";
                    shareExportButton.setEnabled(true);
                    message.setText("Export saved.");
                });
            } catch (Exception exception) {
                runOnUiThread(() -> message.setText("Export failed: "
                        + (exception.getMessage() == null ? "unable to write file" : exception.getMessage())));
            }
        });
    }

    private void exportCsv(Uri uri) {
        if (uri == null) {
            return;
        }
        CsvExport exportKind = pendingCsvExport;
        message.setText("Preparing CSV…");
        repository.execute(() -> {
            try (OutputStream output = getContentResolver().openOutputStream(uri, "wt")) {
                if (output == null) {
                    throw new IllegalStateException("The selected destination could not be opened.");
                }
                if (exportKind == CsvExport.CATALOG) {
                    writeCsv(output, repository.jewelryDao().getItems());
                } else if (exportKind == CsvExport.SALES) {
                    writeSalesCsv(output, repository.jewelryDao().getAllSales());
                } else if (exportKind == CsvExport.MOVEMENTS) {
                    writeMovementCsv(output, repository.jewelryDao().getAllMovements());
                } else if (exportKind == CsvExport.INVENTORY_DETAILS) {
                    InventorySession session = latestClosedSession(
                            repository.jewelryDao().getAllSessions());
                    writeInventoryDetailsCsv(output, session,
                            repository.jewelryDao().getObservations(session.id),
                            repository.jewelryDao().getItems());
                } else {
                    writeSessionCsv(output, repository.jewelryDao().getAllSessions());
                }
                runOnUiThread(() -> {
                    lastExportUri = uri;
                    lastExportMime = "text/csv";
                    shareExportButton.setEnabled(true);
                    message.setText("CSV export saved.");
                });
            } catch (Exception exception) {
                runOnUiThread(() -> message.setText("Export failed: "
                        + (exception.getMessage() == null ? "unable to write file" : exception.getMessage())));
            }
        });
    }

    private void shareLastExport() {
        if (lastExportUri == null || lastExportMime == null) {
            message.setText("Export a file before sharing it.");
            return;
        }
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType(lastExportMime);
        share.putExtra(Intent.EXTRA_STREAM, lastExportUri);
        share.setClipData(ClipData.newUri(getContentResolver(), "Exported report", lastExportUri));
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(Intent.createChooser(share, "Share exported file"));
        } catch (ActivityNotFoundException exception) {
            message.setText("No compatible app is available to share this export.");
        }
    }

    private void writeCsv(OutputStream output, List<JewelryItem> items) throws Exception {
        StringBuilder csv = new StringBuilder(
                "Jewellery_ID,Jewellery_Name,SKU,Category,Metal_Type,Purity,Gross_Weight,"
                        + "Net_Weight,Stone_Weight,Price,EPC,TID,Photo_File_Name,Photo_URI,"
                        + "Location,Description\n");
        for (JewelryItem item : items) {
            csv.append(CsvCodec.encodeCell(item.jewelleryId)).append(',')
                    .append(CsvCodec.encodeCell(item.name)).append(',')
                    .append(CsvCodec.encodeCell(item.sku)).append(',')
                    .append(CsvCodec.encodeCell(item.category)).append(',')
                    .append(CsvCodec.encodeCell(item.metalType)).append(',')
                    .append(CsvCodec.encodeCell(item.purity)).append(',')
                    .append(CsvCodec.encodeCell(String.format(Locale.US, "%.3f", item.grossWeightGrams))).append(',')
                    .append(CsvCodec.encodeCell(String.format(Locale.US, "%.3f",
                            item.netWeightGrams == 0d ? item.weightGrams : item.netWeightGrams))).append(',')
                    .append(CsvCodec.encodeCell(String.format(Locale.US, "%.3f", item.stoneWeightGrams))).append(',')
                    .append(CsvCodec.encodeCell(String.format(Locale.US, "%.2f", item.price))).append(',')
                    .append(CsvCodec.encodeCell(item.epc)).append(',')
                    .append(CsvCodec.encodeCell(item.tid)).append(',')
                    .append(CsvCodec.encodeCell(item.photoFileName)).append(',')
                    .append(CsvCodec.encodeCell("")).append(',')
                    .append(CsvCodec.encodeCell(item.location)).append(',')
                    .append(CsvCodec.encodeCell(item.description)).append('\n');
        }
        output.write(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private void writeSalesCsv(OutputStream output, List<SaleRecord> sales) throws Exception {
        StringBuilder csv = new StringBuilder("sku,customer,amount,soldAt\n");
        for (SaleRecord sale : sales) {
            csv.append(CsvCodec.encodeCell(sale.sku)).append(',')
                    .append(CsvCodec.encodeCell(sale.customer)).append(',')
                    .append(CsvCodec.encodeCell(String.format(Locale.US, "%.2f", sale.amount))).append(',')
                    .append(CsvCodec.encodeCell(Long.toString(sale.soldAt))).append('\n');
        }
        output.write(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private void writeMovementCsv(OutputStream output, List<StockMovement> movements) throws Exception {
        StringBuilder csv = new StringBuilder("sku,action,note,movedAt\n");
        for (StockMovement movement : movements) {
            csv.append(CsvCodec.encodeCell(movement.sku)).append(',')
                    .append(CsvCodec.encodeCell(movement.action)).append(',')
                    .append(CsvCodec.encodeCell(movement.note)).append(',')
                    .append(CsvCodec.encodeCell(Long.toString(movement.movedAt))).append('\n');
        }
        output.write(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private void writeSessionCsv(OutputStream output, List<InventorySession> sessions) throws Exception {
        StringBuilder csv = new StringBuilder(
                "sessionId,status,startedAt,endedAt,found,missing,unexpected,uniqueEpcs,totalReads\n");
        for (InventorySession session : sessions) {
            csv.append(CsvCodec.encodeCell(Long.toString(session.id))).append(',')
                    .append(CsvCodec.encodeCell(session.status)).append(',')
                    .append(CsvCodec.encodeCell(Long.toString(session.startedAt))).append(',')
                    .append(CsvCodec.encodeCell(Long.toString(session.endedAt))).append(',')
                    .append(CsvCodec.encodeCell(Integer.toString(session.foundCount))).append(',')
                    .append(CsvCodec.encodeCell(Integer.toString(session.missingCount))).append(',')
                    .append(CsvCodec.encodeCell(Integer.toString(session.unexpectedCount))).append(',')
                    .append(CsvCodec.encodeCell(Integer.toString(session.uniqueEpcCount))).append(',')
                    .append(CsvCodec.encodeCell(Integer.toString(session.totalReadCount))).append('\n');
        }
        output.write(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private InventorySession latestClosedSession(List<InventorySession> sessions) {
        for (InventorySession session : sessions) {
            if ("CLOSED".equals(session.status)) {
                return session;
            }
        }
        throw new IllegalStateException("No finalized inventory session is available to export.");
    }

    private void writeInventoryDetailsCsv(OutputStream output, InventorySession session,
                                          List<InventoryObservation> observations,
                                          List<JewelryItem> items) throws Exception {
        Map<String, JewelryItem> itemsByEpc = itemsByEpc(items);
        StringBuilder csv = new StringBuilder("session_id,session_date,category_filter,location_filter,"
                + "total_expected,found,missing,unexpected,jewellery_id,sku,jewellery_name,category,"
                + "weight_grams,location,epc,tid,"
                + "status,rssi,antenna,read_count\n");
        int expected = session.foundCount + session.missingCount;
        csv.append(CsvCodec.encodeCell(Long.toString(session.id))).append(',')
                .append(CsvCodec.encodeCell(Long.toString(session.startedAt))).append(',')
                .append(CsvCodec.encodeCell(session.categoryFilter)).append(',')
                .append(CsvCodec.encodeCell(session.locationFilter)).append(',')
                .append(CsvCodec.encodeCell(Integer.toString(expected))).append(',')
                .append(CsvCodec.encodeCell(Integer.toString(session.foundCount))).append(',')
                .append(CsvCodec.encodeCell(Integer.toString(session.missingCount))).append(',')
                .append(CsvCodec.encodeCell(Integer.toString(session.unexpectedCount))).append(',')
                .append(",,,,,,,,SESSION SUMMARY,,,").append('\n');
        for (InventoryObservation observation : observations) {
            JewelryItem item = itemsByEpc.get(normalizeEpc(observation.epc));
            csv.append(CsvCodec.encodeCell(Long.toString(session.id))).append(',')
                    .append(CsvCodec.encodeCell(Long.toString(session.startedAt))).append(',')
                    .append(CsvCodec.encodeCell(session.categoryFilter)).append(',')
                    .append(CsvCodec.encodeCell(session.locationFilter)).append(',')
                    .append(CsvCodec.encodeCell(Integer.toString(expected))).append(',')
                    .append(CsvCodec.encodeCell(Integer.toString(session.foundCount))).append(',')
                    .append(CsvCodec.encodeCell(Integer.toString(session.missingCount))).append(',')
                    .append(CsvCodec.encodeCell(Integer.toString(session.unexpectedCount))).append(',')
                    .append(CsvCodec.encodeCell(item == null ? "" : item.jewelleryId)).append(',')
                    .append(CsvCodec.encodeCell(item == null ? "" : item.sku)).append(',')
                    .append(CsvCodec.encodeCell(item == null ? "" : item.name)).append(',')
                    .append(CsvCodec.encodeCell(item == null ? "" : item.category)).append(',')
                    .append(CsvCodec.encodeCell(item == null ? ""
                            : String.format(Locale.US, "%.3f",
                            item.netWeightGrams == 0d ? item.weightGrams : item.netWeightGrams))).append(',')
                    .append(CsvCodec.encodeCell(item == null ? "" : item.location)).append(',')
                    .append(CsvCodec.encodeCell(observation.epc)).append(',')
                    .append(CsvCodec.encodeCell(observation.tid)).append(',')
                    .append(CsvCodec.encodeCell(observation.result)).append(',')
                    .append(CsvCodec.encodeCell(observation.rssi == null
                            ? "" : Integer.toString(observation.rssi))).append(',')
                    .append(CsvCodec.encodeCell(observation.antennaId == null
                            ? "" : Integer.toString(observation.antennaId))).append(',')
                    .append(CsvCodec.encodeCell(Integer.toString(observation.readCount))).append('\n');
        }
        output.write(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private void writeInventoryPdf(OutputStream output, InventorySession session,
                                   List<InventoryObservation> observations,
                                   List<JewelryItem> items) throws Exception {
        PdfDocument document = new PdfDocument();
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Map<String, JewelryItem> itemsByEpc = itemsByEpc(items);
        int pageNumber = 1;
        PdfDocument.Page page = newPage(document, pageNumber);
        Canvas canvas = page.getCanvas();
        paint.setTextSize(17);
        paint.setFakeBoldText(true);
        canvas.drawText("Inventory verification report", 40, 48, paint);
        paint.setFakeBoldText(false);
        paint.setTextSize(10);
        canvas.drawText("Session #" + session.id + " · "
                + android.text.format.DateFormat.format("MMM d, yyyy HH:mm", session.startedAt), 40, 68, paint);
        canvas.drawText("Expected " + (session.foundCount + session.missingCount)
                + " · Found " + session.foundCount + " · Missing " + session.missingCount
                + " · Unexpected " + session.unexpectedCount, 40, 84, paint);
        int y = 110;
        for (InventoryObservation observation : observations) {
            if (y > 790) {
                document.finishPage(page);
                page = newPage(document, ++pageNumber);
                canvas = page.getCanvas();
                y = 48;
            }
            JewelryItem item = itemsByEpc.get(normalizeEpc(observation.epc));
            String product = item == null ? "Unregistered tag"
                    : safe(item.jewelleryId) + " · " + item.sku + " · " + item.name
                    + " · " + item.category + " · "
                    + String.format(Locale.US, "%.3f g",
                    item.netWeightGrams == 0d ? item.weightGrams : item.netWeightGrams);
            String detail = product + " · " + observation.epc + " · " + observation.result;
            canvas.drawText(detail.length() > 105 ? detail.substring(0, 105) : detail, 40, y, paint);
            y += 18;
        }
        document.finishPage(page);
        try {
            document.writeTo(output);
        } finally {
            document.close();
        }
    }

    private Map<String, JewelryItem> itemsByEpc(List<JewelryItem> items) {
        Map<String, JewelryItem> byEpc = new HashMap<>();
        for (JewelryItem item : items) {
            if (item.epc != null && !item.epc.isEmpty()) {
                byEpc.put(normalizeEpc(item.epc), item);
            }
        }
        return byEpc;
    }

    private String normalizeEpc(String epc) {
        return epc == null ? "" : epc.toUpperCase(Locale.ROOT);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void writePdf(OutputStream output, List<JewelryItem> items) throws Exception {
        PdfDocument document = new PdfDocument();
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int pageNumber = 1;
        PdfDocument.Page page = newPage(document, pageNumber);
        Canvas canvas = page.getCanvas();
        paint.setTextSize(18);
        paint.setFakeBoldText(true);
        canvas.drawText("Jewelry inventory catalog", 40, 48, paint);
        paint.setFakeBoldText(false);
        paint.setTextSize(10);
        canvas.drawText(items.size() + " items · offline catalog export", 40, 68, paint);
        int y = 96;
        for (JewelryItem item : items) {
            if (y > 790) {
                document.finishPage(page);
                page = newPage(document, ++pageNumber);
                canvas = page.getCanvas();
                y = 48;
            }
            String line = item.sku + " | " + item.name + " | " + item.category
                    + " | " + item.location + " | " + item.stockStatus
                    + " | EPC " + (item.epc == null ? "—" : item.epc);
            canvas.drawText(line, 40, y, paint);
            y += 22;
        }
        document.finishPage(page);
        try {
            document.writeTo(output);
        } finally {
            document.close();
        }
    }

    private PdfDocument.Page newPage(PdfDocument document, int number) {
        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(595, 842, number).create();
        return document.startPage(info);
    }

    private enum CsvExport {
        CATALOG,
        SALES,
        MOVEMENTS,
        SESSIONS,
        INVENTORY_DETAILS
    }

    private enum PdfExport {
        CATALOG,
        INVENTORY_DETAILS
    }
}
