package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.ImageRepository;
import com.chida.benchmate.db.InventoryRepository;
import com.chida.benchmate.db.LocationRepository;
import com.chida.benchmate.db.UnitRepository;
import com.chida.benchmate.model.InventoryItem;
import com.chida.benchmate.model.Unit;
import com.chida.benchmate.printer.LabelLayoutBuilder;
import com.chida.benchmate.scanner.CameraPreview;
import com.chida.benchmate.util.BarcodeLookupHelper;
import com.chida.benchmate.util.FormatHelper;
import com.chida.benchmate.util.PermissionHelper;

import java.io.File;
import java.util.List;

/**
 * ScanAuditActivity provides camera barcode/QR scanning and interactive physical stock auditing.
 * Maintains API 19 and Android 16 compatibility.
 */
public class ScanAuditActivity extends Activity implements CameraPreview.ScanCallback {

    private static final int REQUEST_CAMERA_PERM = 3001;

    private CameraPreview cameraPreview;
    private TextView txtScanBanner;
    private Button btnToggleTorch;
    private Button btnManualInput;

    private TextView txtStandbyPrompt;
    private LinearLayout cardItemDetails;
    private ImageView imgItemThumb;
    private TextView txtItemName;
    private TextView txtItemIdentifier;
    private TextView txtItemLocation;
    private TextView txtCurrentStock;
    private Button btnAuditStepMinus;
    private Button btnAuditStepPlus;
    private EditText editCountedQty;
    private TextView txtDifference;
    private Button btnViewDetails;
    private Button btnConfirmAudit;
    private Button btnScanNext;

    private InventoryRepository inventoryRepo;
    private UnitRepository unitRepo;
    private LocationRepository locationRepo;
    private ImageRepository imageRepo;

    private InventoryItem currentItem;
    private String currentUnitName = "pcs";
    private boolean isUpdatingQty = false;
    private boolean isCommitting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_audit);

        inventoryRepo = new InventoryRepository(this);
        unitRepo = new UnitRepository(this);
        locationRepo = new LocationRepository(this);
        imageRepo = new ImageRepository(this);

        initViews();
        setupListeners();

        checkCameraPermission();
    }

    private void initViews() {
        cameraPreview = (CameraPreview) findViewById(R.id.cameraPreview);
        txtScanBanner = (TextView) findViewById(R.id.txtScanBanner);
        btnToggleTorch = (Button) findViewById(R.id.btnToggleTorch);
        btnManualInput = (Button) findViewById(R.id.btnManualInput);

        txtStandbyPrompt = (TextView) findViewById(R.id.txtStandbyPrompt);
        cardItemDetails = (LinearLayout) findViewById(R.id.cardItemDetails);
        imgItemThumb = (ImageView) findViewById(R.id.imgItemThumb);
        txtItemName = (TextView) findViewById(R.id.txtItemName);
        txtItemIdentifier = (TextView) findViewById(R.id.txtItemIdentifier);
        txtItemLocation = (TextView) findViewById(R.id.txtItemLocation);
        txtCurrentStock = (TextView) findViewById(R.id.txtCurrentStock);
        btnAuditStepMinus = (Button) findViewById(R.id.btnAuditStepMinus);
        btnAuditStepPlus = (Button) findViewById(R.id.btnAuditStepPlus);
        editCountedQty = (EditText) findViewById(R.id.editCountedQty);
        txtDifference = (TextView) findViewById(R.id.txtDifference);
        btnViewDetails = (Button) findViewById(R.id.btnViewDetails);
        btnConfirmAudit = (Button) findViewById(R.id.btnConfirmAudit);
        btnScanNext = (Button) findViewById(R.id.btnScanNext);

        cameraPreview.setScanCallback(this);
    }

    private void setupListeners() {
        btnToggleTorch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean on = cameraPreview.toggleTorch();
                btnToggleTorch.setText(on ? "Torch: ON" : "Torch: OFF");
            }
        });

        btnManualInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showManualInputDialog();
            }
        });

        btnAuditStepMinus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stepCountedQty(-1.0);
            }
        });

        btnAuditStepPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stepCountedQty(1.0);
            }
        });

        editCountedQty.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isUpdatingQty) {
                    updateDifferenceDisplay();
                }
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnConfirmAudit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                commitStockAudit();
            }
        });

        btnViewDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentItem != null) {
                    Intent intent = new Intent(ScanAuditActivity.this, InventoryEditActivity.class);
                    intent.putExtra("inventory_id", currentItem.id);
                    startActivity(intent);
                }
            }
        });

        btnScanNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetForNextScan();
            }
        });
    }

    private void checkCameraPermission() {
        if (!PermissionHelper.hasCameraPermission(this)) {
            if (android.os.Build.VERSION.SDK_INT >= 23) {
                requestPermissions(new String[]{android.Manifest.permission.CAMERA}, REQUEST_CAMERA_PERM);
            } else {
                Toast.makeText(this, "Camera permission not granted.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_CAMERA_PERM) {
            if (grantResults != null && grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                cameraPreview.openCamera();
                txtScanBanner.setText("Aim camera at label QR code or 1D barcode");
            } else {
                txtScanBanner.setText("Camera permission denied. Use Manual entry.");
                Toast.makeText(this, "Camera permission is required for scanning.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (PermissionHelper.hasCameraPermission(this)) {
            cameraPreview.setScanning(true);
            cameraPreview.openCamera();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        cameraPreview.setScanning(false);
        cameraPreview.releaseCamera();
    }

    @Override
    public void onBarcodeScanned(final String result, final String formatName) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                handleScannedIdentifier(result);
            }
        });
    }

    private void handleScannedIdentifier(String rawCode) {
        if (rawCode == null || rawCode.trim().isEmpty()) {
            return;
        }

        txtScanBanner.setText("Scanned: " + rawCode);
        List<InventoryItem> allItems = inventoryRepo.getAllItems();
        List<InventoryItem> matches = BarcodeLookupHelper.findMatchingItems(rawCode, allItems);

        if (matches.isEmpty()) {
            txtScanBanner.setText("No item found for: " + rawCode);
            showNotFoundDialog(rawCode);
            return;
        }

        if (matches.size() == 1) {
            displayMatchedItem(matches.get(0));
        } else {
            // Ambiguous multiple matches
            showMultipleMatchesDialog(matches);
        }
    }

    private void displayMatchedItem(InventoryItem item) {
        this.currentItem = item;
        cameraPreview.setScanning(false); // Pause scanner while auditing

        txtStandbyPrompt.setVisibility(View.GONE);
        cardItemDetails.setVisibility(View.VISIBLE);

        txtItemName.setText(item.name != null ? item.name : "Unnamed Item");
        txtItemIdentifier.setText("ID: " + LabelLayoutBuilder.resolveItemIdentifier(item));

        // Location path
        String locPath = LabelLayoutBuilder.resolveLocation(this, item);
        txtItemLocation.setText(locPath.isEmpty() ? "Location: Not specified" : "Loc: " + locPath);

        // Unit
        currentUnitName = LabelLayoutBuilder.resolveUnit(this, item);
        if (currentUnitName.isEmpty()) {
            currentUnitName = "pcs";
        }

        txtCurrentStock.setText(FormatHelper.formatQuantity(item.quantity) + " " + currentUnitName);

        // Step buttons label
        if (currentUnitName.equalsIgnoreCase("m") || currentUnitName.equalsIgnoreCase("kg") || currentUnitName.equalsIgnoreCase("l")) {
            btnAuditStepMinus.setText("-0.1");
            btnAuditStepPlus.setText("+0.1");
        } else {
            btnAuditStepMinus.setText("-1");
            btnAuditStepPlus.setText("+1");
        }

        // Initialize counted quantity with current quantity
        isUpdatingQty = true;
        editCountedQty.setText(FormatHelper.formatQuantity(item.quantity));
        isUpdatingQty = false;

        updateDifferenceDisplay();

        // Load thumbnail if available
        loadItemThumbnail(item.id);

        txtScanBanner.setText("Item found. Review count and apply.");
    }

    private void loadItemThumbnail(long inventoryId) {
        try {
            List<String> images = imageRepo.getInventoryImages(inventoryId);
            if (images != null && !images.isEmpty()) {
                String firstUri = images.get(0);
                File file = new File(firstUri);
                if (file.exists()) {
                    imgItemThumb.setImageURI(Uri.fromFile(file));
                    imgItemThumb.setVisibility(View.VISIBLE);
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        imgItemThumb.setVisibility(View.GONE);
    }

    private void stepCountedQty(double delta) {
        if (currentItem == null) return;
        double currentCount = parseCountedQty();
        double step = delta;
        if (currentUnitName.equalsIgnoreCase("m") || currentUnitName.equalsIgnoreCase("kg") || currentUnitName.equalsIgnoreCase("l")) {
            step = delta * 0.1;
        }
        double newCount = Math.max(0.0, currentCount + step);
        newCount = Math.round(newCount * 1000.0) / 1000.0;

        isUpdatingQty = true;
        editCountedQty.setText(FormatHelper.formatQuantity(newCount));
        isUpdatingQty = false;

        updateDifferenceDisplay();
    }

    private double parseCountedQty() {
        String text = editCountedQty.getText().toString().trim();
        if (text.isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void updateDifferenceDisplay() {
        if (currentItem == null) return;
        double counted = parseCountedQty();
        double diff = BarcodeLookupHelper.calculateDifference(currentItem.quantity, counted);
        txtDifference.setText(BarcodeLookupHelper.formatDifference(diff, currentUnitName));

        if (Math.abs(diff) < 0.00001) {
            txtDifference.setTextColor(Color.parseColor("#424242"));
        } else if (diff > 0) {
            txtDifference.setTextColor(Color.parseColor("#2E7D32")); // Green add
        } else {
            txtDifference.setTextColor(Color.parseColor("#C62828")); // Red remove
        }
    }

    private void commitStockAudit() {
        if (currentItem == null || isCommitting) return;

        final double counted = parseCountedQty();
        if (!BarcodeLookupHelper.isValidCountedQuantity(counted)) {
            Toast.makeText(this, "Please enter a valid positive quantity.", Toast.LENGTH_SHORT).show();
            return;
        }

        final double difference = BarcodeLookupHelper.calculateDifference(currentItem.quantity, counted);
        if (Math.abs(difference) < 0.00001) {
            Toast.makeText(this, "Stock is already " + FormatHelper.formatQuantity(counted) + " " + currentUnitName + ". No change made.", Toast.LENGTH_SHORT).show();
            return;
        }

        String sign = difference > 0 ? "+" : "";
        String msg = "Are you sure you want to adjust stock for '" + currentItem.name + "'?\n\n" +
                "Current: " + FormatHelper.formatQuantity(currentItem.quantity) + " " + currentUnitName + "\n" +
                "Physical Count: " + FormatHelper.formatQuantity(counted) + " " + currentUnitName + "\n" +
                "Adjustment: " + sign + FormatHelper.formatQuantity(difference) + " " + currentUnitName;

        new AlertDialog.Builder(this)
                .setTitle("Confirm Stock Audit")
                .setMessage(msg)
                .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        applyStockAdjustment(difference, counted);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void applyStockAdjustment(double difference, double newCountedQty) {
        isCommitting = true;
        btnConfirmAudit.setEnabled(false);

        String reason = "Stock Audit (" + (difference > 0 ? "+" : "") + FormatHelper.formatQuantity(difference) + ")";
        boolean success = inventoryRepo.adjustStock(currentItem.id, difference, reason);

        isCommitting = false;
        btnConfirmAudit.setEnabled(true);

        if (success) {
            Toast.makeText(this, "Stock updated successfully!", Toast.LENGTH_SHORT).show();
            // Refresh current item
            InventoryItem updated = inventoryRepo.getItem(currentItem.id);
            if (updated != null) {
                displayMatchedItem(updated);
            }
            txtScanBanner.setText("Stock adjusted successfully. Tap 'Scan Next' for next item.");
        } else {
            Toast.makeText(this, "Failed to update stock in database.", Toast.LENGTH_LONG).show();
        }
    }

    private void resetForNextScan() {
        currentItem = null;
        cardItemDetails.setVisibility(View.GONE);
        txtStandbyPrompt.setVisibility(View.VISIBLE);
        txtScanBanner.setText("Aim camera at label QR code or 1D barcode");
        cameraPreview.resetCooldown();
        cameraPreview.setScanning(true);
    }

    private void showManualInputDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Manual Barcode / ID Entry");
        builder.setMessage("Enter serverId, manufacturer barcode, QR code, or BM-{id}:");

        final EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("e.g. BM-1002 or 890123456");
        builder.setView(input);

        builder.setPositiveButton("Lookup", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String val = input.getText().toString().trim();
                if (!val.isEmpty()) {
                    handleScannedIdentifier(val);
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showNotFoundDialog(final String scannedCode) {
        new AlertDialog.Builder(this)
                .setTitle("Item Not Found")
                .setMessage("No inventory item found matching:\n\n'" + scannedCode + "'\n\nWould you like to create a new item with this barcode?")
                .setPositiveButton("Create New Item", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(ScanAuditActivity.this, InventoryEditActivity.class);
                        intent.putExtra("scanned_barcode", scannedCode);
                        startActivity(intent);
                    }
                })
                .setNegativeButton("Scan Again", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        resetForNextScan();
                    }
                })
                .show();
    }

    private void showMultipleMatchesDialog(final List<InventoryItem> candidates) {
        String[] titles = new String[candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            InventoryItem it = candidates.get(i);
            titles[i] = it.name + " (" + LabelLayoutBuilder.resolveItemIdentifier(it) + ")";
        }

        new AlertDialog.Builder(this)
                .setTitle("Multiple Items Found (" + candidates.size() + ")")
                .setItems(titles, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        displayMatchedItem(candidates.get(which));
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        resetForNextScan();
                    }
                })
                .show();
    }
}

