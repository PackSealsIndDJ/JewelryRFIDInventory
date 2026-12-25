package com.packseals.jewelryrfid.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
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
import com.packseals.jewelryrfid.data.JewelryItem;
import com.packseals.jewelryrfid.data.SaleRecord;
import com.packseals.jewelryrfid.data.StockMovement;
import com.packseals.jewelryrfid.util.CsvCodec;
import com.packseals.jewelryrfid.util.UserSession;
import java.io.OutputStream;
import java.util.List;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {
    private InventoryRepository repository;
    private TextView summary;
    private TextView message;
    private CsvExport pendingCsvExport = CsvExport.CATALOG;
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
        MaterialButton csv = findViewById(R.id.exportCsv);
        MaterialButton pdf = findViewById(R.id.exportPdf);
        MaterialButton sales = findViewById(R.id.exportSales);
        MaterialButton movements = findViewById(R.id.exportMovements);
        MaterialButton sessions = findViewById(R.id.exportInventorySessions);
        csv.setOnClickListener(v -> {
            pendingCsvExport = CsvExport.CATALOG;
            csvLauncher.launch("jewelry-catalog.csv");
        });
        pdf.setOnClickListener(v -> pdfLauncher.launch("jewelry-catalog.pdf"));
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
        message.setText("Preparing export…");
        repository.execute(() -> {
            try {
                List<JewelryItem> items = repository.jewelryDao().getItems();
                try (OutputStream output = getContentResolver().openOutputStream(uri, "wt")) {
                    if (output == null) {
                        throw new IllegalStateException("The selected destination could not be opened.");
                    }
                    writePdf(output, items);
                }
                runOnUiThread(() -> message.setText("Export saved."));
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
        message.setText("Preparing CSV…");
        repository.execute(() -> {
            try (OutputStream output = getContentResolver().openOutputStream(uri, "wt")) {
                if (output == null) {
                    throw new IllegalStateException("The selected destination could not be opened.");
                }
                if (pendingCsvExport == CsvExport.CATALOG) {
                    writeCsv(output, repository.jewelryDao().getItems());
                } else if (pendingCsvExport == CsvExport.SALES) {
                    writeSalesCsv(output, repository.jewelryDao().getAllSales());
                } else if (pendingCsvExport == CsvExport.MOVEMENTS) {
                    writeMovementCsv(output, repository.jewelryDao().getAllMovements());
                } else {
                    writeSessionCsv(output, repository.jewelryDao().getAllSessions());
                }
                runOnUiThread(() -> message.setText("CSV export saved."));
            } catch (Exception exception) {
                runOnUiThread(() -> message.setText("Export failed: "
                        + (exception.getMessage() == null ? "unable to write file" : exception.getMessage())));
            }
        });
    }

    private void writeCsv(OutputStream output, List<JewelryItem> items) throws Exception {
        StringBuilder csv = new StringBuilder(
                "name,sku,category,purity,location,weightGrams,price,epc,stockStatus,photoStatus\n");
        for (JewelryItem item : items) {
            csv.append(CsvCodec.encodeCell(item.name)).append(',')
                    .append(CsvCodec.encodeCell(item.sku)).append(',')
                    .append(CsvCodec.encodeCell(item.category)).append(',')
                    .append(CsvCodec.encodeCell(item.purity)).append(',')
                    .append(CsvCodec.encodeCell(item.location)).append(',')
                    .append(CsvCodec.encodeCell(String.format(Locale.US, "%.3f", item.weightGrams))).append(',')
                    .append(CsvCodec.encodeCell(String.format(Locale.US, "%.2f", item.price))).append(',')
                    .append(CsvCodec.encodeCell(item.epc)).append(',')
                    .append(CsvCodec.encodeCell(item.stockStatus)).append(',')
                    .append(CsvCodec.encodeCell(item.photoPath.isEmpty()
                            ? "No photo" : "Stored locally; image not embedded")).append('\n');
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
        SESSIONS
    }
}
