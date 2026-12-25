package com.packseals.jewelryrfid.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.packseals.jewelryrfid.R;
import com.packseals.jewelryrfid.data.InventoryRepository;
import com.packseals.jewelryrfid.data.InventoryViewModel;
import com.packseals.jewelryrfid.util.UserSession;

public class MainActivity extends AppCompatActivity {
    private InventoryRepository repository;
    private TextView itemCount;
    private TextView taggedCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!getSharedPreferences("session", MODE_PRIVATE).contains("username")) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);
        repository = InventoryRepository.getInstance(this);
        itemCount = findViewById(R.id.itemCount);
        taggedCount = findViewById(R.id.taggedCount);
        String username = getSharedPreferences("session", MODE_PRIVATE)
                .getString("username", "User");
        ((TextView) findViewById(R.id.welcomeText)).setText("Welcome, " + username);
        ((TextView) findViewById(R.id.readerStatus)).setText(
                "RFID functions are unavailable: the supplied ScanManager is for barcode decoding, "
                        + "and the supplied device manager has no RFID APIs. No scan data is generated.");

        InventoryViewModel viewModel = new ViewModelProvider(this).get(InventoryViewModel.class);
        viewModel.itemCount().observe(this, count ->
                itemCount.setText((count == null ? 0 : count) + " pieces"));
        viewModel.taggedCount().observe(this, count ->
                taggedCount.setText((count == null ? 0 : count) + " with EPC recorded"));

        findViewById(R.id.openCatalog).setOnClickListener(v ->
                startActivity(new Intent(this, JewelryActivity.class)));
        findViewById(R.id.openInventory).setOnClickListener(v ->
                startActivity(new Intent(this, InventoryActivity.class)));
        findViewById(R.id.openOperations).setOnClickListener(v ->
                startActivity(new Intent(this, OperationsActivity.class)));
        findViewById(R.id.openReports).setOnClickListener(v ->
                startActivity(new Intent(this, ReportsActivity.class)));
        findViewById(R.id.openSettings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
        if (!UserSession.isAdmin(this)) {
            findViewById(R.id.openOperations).setVisibility(View.GONE);
            findViewById(R.id.openReports).setVisibility(View.GONE);
            findViewById(R.id.openSettings).setVisibility(View.GONE);
        }
        MaterialButton signOut = findViewById(R.id.signOut);
        signOut.setOnClickListener(v -> {
            getSharedPreferences("session", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
