package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.InventoryRepository;
import com.chida.benchmate.model.InventoryItem;
import com.chida.benchmate.printer.BoxLabelLayoutBuilder;
import com.chida.benchmate.printer.LabelLayoutBuilder;
import com.chida.benchmate.printer.PrinterManager;
import com.chida.benchmate.printer.PrinterProtocolHelper;
import com.chida.benchmate.util.PermissionHelper;
import android.content.pm.PackageManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LabelPrintActivity extends Activity {

    public static final String EXTRA_ITEM_ID = "extra_item_id";
    public static final String EXTRA_BOX_ID = "extra_box_id";
    public static final String EXTRA_BOX_TITLE = "extra_box_title";
    public static final String EXTRA_BOX_CATEGORY = "extra_box_category";
    public static final String EXTRA_BOX_DESC = "extra_box_desc";
    public static final String EXTRA_BOX_COUNT = "extra_box_count";
    public static final String EXTRA_BOX_LOC_PATH = "extra_box_loc_path";

    private static final int REQUEST_CODE_BT_PERMS = 2001;

    private ImageView imgLabelPreview;
    private Spinner spinPrinterDevices;
    private Button btnRefreshPrinters;
    private Spinner spinPrinterProtocol;
    private Button btnMinusCopy;
    private Button btnPlusCopy;
    private EditText editCopies;
    private TextView txtPrintStatus;
    private Button btnPrintLabel;
    private Button btnClose;

    private InventoryRepository inventoryRepository;
    private PrinterManager printerManager;
    private InventoryItem currentItem;
    private Bitmap labelBitmap;

    private List<BluetoothDevice> pairedDevices = new ArrayList<BluetoothDevice>();
    private List<String> deviceLabels = new ArrayList<String>();
    private ArrayAdapter<String> deviceAdapter;

    private boolean isPrinting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_label_print);

        inventoryRepository = new InventoryRepository(this);
        printerManager = PrinterManager.getInstance(this);

        imgLabelPreview = (ImageView) findViewById(R.id.imgLabelPreview);
        spinPrinterDevices = (Spinner) findViewById(R.id.spinPrinterDevices);
        btnRefreshPrinters = (Button) findViewById(R.id.btnRefreshPrinters);
        spinPrinterProtocol = (Spinner) findViewById(R.id.spinPrinterProtocol);
        btnMinusCopy = (Button) findViewById(R.id.btnMinusCopy);
        btnPlusCopy = (Button) findViewById(R.id.btnPlusCopy);
        editCopies = (EditText) findViewById(R.id.editCopies);
        txtPrintStatus = (TextView) findViewById(R.id.txtPrintStatus);
        btnPrintLabel = (Button) findViewById(R.id.btnPrintLabel);
        btnClose = (Button) findViewById(R.id.btnClose);

        // Check if printing box label or item label
        String boxId = getIntent().getStringExtra(EXTRA_BOX_ID);
        if (boxId != null && !boxId.trim().isEmpty()) {
            BoxLabelLayoutBuilder.BoxLabelModel boxModel = new BoxLabelLayoutBuilder.BoxLabelModel();
            boxModel.boxIdentifier = boxId;
            boxModel.boxTitle = getIntent().getStringExtra(EXTRA_BOX_TITLE);
            boxModel.category = getIntent().getStringExtra(EXTRA_BOX_CATEGORY);
            boxModel.description = getIntent().getStringExtra(EXTRA_BOX_DESC);
            boxModel.itemCount = getIntent().getIntExtra(EXTRA_BOX_COUNT, -1);
            boxModel.locationPath = getIntent().getStringExtra(EXTRA_BOX_LOC_PATH);

            labelBitmap = BoxLabelLayoutBuilder.buildBoxLabelBitmap(this, boxModel);
            if (labelBitmap != null) {
                imgLabelPreview.setImageBitmap(labelBitmap);
            }
        } else {
            // Load item
            long itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, -1);
            if (itemId <= 0) {
                Toast.makeText(this, "Invalid item or box parameters.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            currentItem = inventoryRepository.getItem(itemId);
            if (currentItem == null) {
                Toast.makeText(this, "Item not found.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // Render label preview
            labelBitmap = LabelLayoutBuilder.buildLabelBitmap(this, currentItem);
            if (labelBitmap != null) {
                imgLabelPreview.setImageBitmap(labelBitmap);
            }
        }

        setupProtocolSpinner();
        setupCopiesControls();
        setupDeviceSpinner();

        btnRefreshPrinters.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                refreshPairedPrinters();
            }
        });

        btnPrintLabel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startPrintJob();
            }
        });

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void setupProtocolSpinner() {
        final String[] protocols = new String[]{
                PrinterProtocolHelper.PROTOCOL_ESCPOS + " (Recommended for SEZNIK Tej)",
                PrinterProtocolHelper.PROTOCOL_TSPL + " (Alternative TSPL Mode)"
        };
        ArrayAdapter<String> protocolAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, protocols);
        protocolAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinPrinterProtocol.setAdapter(protocolAdapter);

        String saved = printerManager.getSavedProtocol();
        if (PrinterProtocolHelper.PROTOCOL_TSPL.equals(saved)) {
            spinPrinterProtocol.setSelection(1);
        } else {
            spinPrinterProtocol.setSelection(0);
        }

        spinPrinterProtocol.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 1) {
                    printerManager.setSavedProtocol(PrinterProtocolHelper.PROTOCOL_TSPL);
                } else {
                    printerManager.setSavedProtocol(PrinterProtocolHelper.PROTOCOL_ESCPOS);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupCopiesControls() {
        btnMinusCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int count = getCopies();
                if (count > 1) {
                    editCopies.setText(String.valueOf(count - 1));
                }
            }
        });

        btnPlusCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int count = getCopies();
                if (count < 99) {
                    editCopies.setText(String.valueOf(count + 1));
                }
            }
        });

        editCopies.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                // Ensure non-empty
            }
        });
    }

    private int getCopies() {
        try {
            String text = editCopies.getText().toString().trim();
            int val = Integer.parseInt(text);
            return Math.max(1, Math.min(99, val));
        } catch (Exception e) {
            return 1;
        }
    }

    private void setupDeviceSpinner() {
        deviceAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, deviceLabels);
        deviceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinPrinterDevices.setAdapter(deviceAdapter);

        refreshPairedPrinters();
    }

    private void refreshPairedPrinters() {
        pairedDevices.clear();
        deviceLabels.clear();

        if (!PermissionHelper.hasBluetoothConnectPermission(this)) {
            deviceLabels.add("Bluetooth permission required (Tap to request)");
            deviceAdapter.notifyDataSetChanged();
            txtPrintStatus.setText("Bluetooth permission needed on Android 12+");
            txtPrintStatus.setTextColor(Color.parseColor("#E65100"));
            requestBluetoothPermissions();
            return;
        }

        if (!printerManager.isBluetoothSupported()) {
            deviceLabels.add("Bluetooth not supported on device");
            deviceAdapter.notifyDataSetChanged();
            txtPrintStatus.setText("Bluetooth unavailable");
            txtPrintStatus.setTextColor(Color.parseColor("#CC0000"));
            return;
        }

        if (!printerManager.isBluetoothEnabled()) {
            deviceLabels.add("Bluetooth is OFF - Tap to Enable");
            deviceAdapter.notifyDataSetChanged();
            showBluetoothDisabledDialog();
            return;
        }

        List<BluetoothDevice> bonded = printerManager.getPairedPrinters();
        String lastAddress = printerManager.getLastPrinterAddress();
        int selectedIndex = 0;

        if (bonded.isEmpty()) {
            deviceLabels.add("No paired Bluetooth devices found");
            txtPrintStatus.setText("Pair SEZNIK printer in Android BT Settings first");
            txtPrintStatus.setTextColor(Color.parseColor("#E65100"));
        } else {
            for (int i = 0; i < bonded.size(); i++) {
                BluetoothDevice dev = bonded.get(i);
                pairedDevices.add(dev);
                String name = dev.getName() != null ? dev.getName() : "Unknown Device";
                deviceLabels.add(name + " (" + dev.getAddress() + ")");
                if (lastAddress != null && lastAddress.equalsIgnoreCase(dev.getAddress())) {
                    selectedIndex = i;
                }
            }
            txtPrintStatus.setText("Ready to print");
            txtPrintStatus.setTextColor(Color.parseColor("#00796B"));
        }

        deviceAdapter.notifyDataSetChanged();
        if (!pairedDevices.isEmpty()) {
            spinPrinterDevices.setSelection(selectedIndex);
        }
    }

    private void requestBluetoothPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            String[] perms = PermissionHelper.getRequiredBluetoothPermissions();
            requestPermissions(perms, REQUEST_CODE_BT_PERMS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_BT_PERMS) {
            boolean allGranted = true;
            for (int res : grantResults) {
                if (res != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                Toast.makeText(this, "Bluetooth permissions granted.", Toast.LENGTH_SHORT).show();
                refreshPairedPrinters();
            } else {
                Toast.makeText(this, "Bluetooth permissions denied. Cannot connect to printer.", Toast.LENGTH_LONG).show();
                txtPrintStatus.setText("Bluetooth permission denied");
                txtPrintStatus.setTextColor(Color.parseColor("#CC0000"));
            }
        }
    }

    private void showBluetoothDisabledDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Bluetooth Disabled")
                .setMessage("Bluetooth is required to connect to the thermal printer. Would you like to enable it?")
                .setPositiveButton("Turn ON", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
                        if (adapter != null) {
                            adapter.enable();
                            Toast.makeText(LabelPrintActivity.this, "Enabling Bluetooth...", Toast.LENGTH_SHORT).show();
                            // Refresh after delay
                            spinPrinterDevices.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    refreshPairedPrinters();
                                }
                            }, 1500);
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void startPrintJob() {
        if (!PermissionHelper.hasBluetoothConnectPermission(this)) {
            requestBluetoothPermissions();
            return;
        }

        if (isPrinting) {
            Toast.makeText(this, "Print job is already in progress...", Toast.LENGTH_SHORT).show();
            return;
        }

        if (labelBitmap == null) {
            Toast.makeText(this, "Label preview bitmap is not available.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pairedDevices.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("No Paired Printer")
                    .setMessage("No paired Bluetooth printers found. Please pair your SEZNIK Tej printer in Android Bluetooth Settings.")
                    .setPositiveButton("Open Settings", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return;
        }

        int sel = spinPrinterDevices.getSelectedItemPosition();
        if (sel < 0 || sel >= pairedDevices.size()) {
            Toast.makeText(this, "Please select a valid paired printer.", Toast.LENGTH_SHORT).show();
            return;
        }

        final BluetoothDevice targetDevice = pairedDevices.get(sel);
        final int copies = getCopies();
        final String protocol = spinPrinterProtocol.getSelectedItemPosition() == 0
                ? PrinterProtocolHelper.PROTOCOL_ESCPOS
                : PrinterProtocolHelper.PROTOCOL_TSPL;

        // Build single-label command payload
        final byte[] singlePayload;
        try {
            if (PrinterProtocolHelper.PROTOCOL_ESCPOS.equals(protocol)) {
                singlePayload = PrinterProtocolHelper.buildEscPosLabel(labelBitmap, 1);
            } else {
                singlePayload = PrinterProtocolHelper.buildTsplLabel(labelBitmap, 1);
            }
        } catch (IOException e) {
            Toast.makeText(this, "Error building print payload: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        isPrinting = true;
        btnPrintLabel.setEnabled(false);
        txtPrintStatus.setText("Starting print...");
        txtPrintStatus.setTextColor(Color.parseColor("#0288D1"));

        // Dispatch label printing sequentially with individual connections per label
        printBatchSequentially(targetDevice, singlePayload, 1, copies);
    }

    private void printBatchSequentially(final BluetoothDevice device, final byte[] singlePayload, final int currentCopy, final int totalCopies) {
        txtPrintStatus.setText("Printing label " + currentCopy + " of " + totalCopies + "...");
        txtPrintStatus.setTextColor(Color.parseColor("#0288D1"));

        printerManager.printAsync(device, singlePayload, 1, new PrinterManager.PrintCallback() {
            @Override
            public void onProgress(String message) {
                txtPrintStatus.setText("[" + currentCopy + "/" + totalCopies + "] " + message);
            }

            @Override
            public void onSuccess() {
                if (currentCopy < totalCopies) {
                    // Brief pause between sequential jobs to let the printer settle
                    txtPrintStatus.setText("Label " + currentCopy + " printed. Preparing next label...");
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            printBatchSequentially(device, singlePayload, currentCopy + 1, totalCopies);
                        }
                    }, 800);
                } else {
                    isPrinting = false;
                    btnPrintLabel.setEnabled(true);
                    txtPrintStatus.setText("Printed " + totalCopies + " label(s) successfully!");
                    txtPrintStatus.setTextColor(Color.parseColor("#388E3C"));
                    Toast.makeText(LabelPrintActivity.this, "All " + totalCopies + " labels printed!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                isPrinting = false;
                btnPrintLabel.setEnabled(true);
                txtPrintStatus.setText("Print failed at label " + currentCopy + "/" + totalCopies + ": " + error);
                txtPrintStatus.setTextColor(Color.parseColor("#D32F2F"));

                new AlertDialog.Builder(LabelPrintActivity.this)
                        .setTitle("Print Failed")
                        .setMessage("Failed at label " + currentCopy + " of " + totalCopies + " on " + device.getName() + ":\n\n" + error + "\n\nWould you like to retry?")
                        .setPositiveButton("Retry", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                printBatchSequentially(device, singlePayload, currentCopy, totalCopies);
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
    }
}

