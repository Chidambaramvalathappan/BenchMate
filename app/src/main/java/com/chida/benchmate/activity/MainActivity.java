package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.chida.benchmate.R;
import com.chida.benchmate.sync.SyncManager;
import android.content.ActivityNotFoundException;
import android.widget.Toast;
import com.chida.benchmate.db.InventoryRepository;
import com.chida.benchmate.model.InventoryItem;
import java.util.List;

public class MainActivity extends Activity {

    private TextView txtSyncStatus;
    private SyncManager syncManager;
    private Button btnSettings;
    private Button btnOperationsDashboard;
    private static final int REQUEST_CODE_SCAN = 1001;
    private InventoryRepository inventoryRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        syncManager = new SyncManager(this);
        inventoryRepository = new InventoryRepository(this);
        txtSyncStatus = (TextView) findViewById(R.id.txtSyncStatus);

        // INVENTORY
        Button btnInventory = (Button) findViewById(R.id.btnInventory);
        if (btnInventory != null) {
            btnInventory.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, InventoryActivity.class);
                    startActivity(intent);
                }
            });
        }
        
        // WORKSHOP QUICK ACTIONS
        Button btnScanItem = (Button) findViewById(R.id.btnScanItem);
        if (btnScanItem != null) {
            btnScanItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    try {
                        Intent intent = new Intent("com.google.zxing.client.android.SCAN");
                        intent.putExtra("SCAN_MODE", "PRODUCT_MODE");
                        startActivityForResult(intent, REQUEST_CODE_SCAN);
                    } catch (ActivityNotFoundException e) {
                        showManualBarcodeDialog();
                    }
                }
            });
        }

        Button btnQuickStock = (Button) findViewById(R.id.btnQuickStock);
        if (btnQuickStock != null) {
            btnQuickStock.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, QuickStockActivity.class);
                    startActivity(intent);
                }
            });
        }

        btnOperationsDashboard = (Button) findViewById(R.id.btnOperationsDashboard);
        if (btnOperationsDashboard != null) {
            btnOperationsDashboard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, OperationsDashboardActivity.class);
                    startActivity(intent);
                }
            });
        }

        Button btnReorderPlan = (Button) findViewById(R.id.btnReorderPlan);
        if (btnReorderPlan != null) {
            btnReorderPlan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, ReorderActivity.class);
                    startActivity(intent);
                }
            });
        }
        
        Button btnPurchaseOrders = (Button) findViewById(R.id.btnPurchaseOrders);
        if (btnPurchaseOrders != null) {
            btnPurchaseOrders.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, PurchaseOrdersActivity.class);
                    startActivity(intent);
                }
            });
        }

        // INVENTORY
        Button btnProjects = (Button) findViewById(R.id.btnProjects);
        if (btnProjects != null) {
            btnProjects.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, ProjectsActivity.class);
                    startActivity(intent);
                }
            });
        }

        Button btnCircuitNotes = (Button) findViewById(R.id.btnCircuitNotes);
        if (btnCircuitNotes != null) {
            btnCircuitNotes.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, CircuitNotesActivity.class);
                    startActivity(intent);
                }
            });
        }

        // SENSORS
        Button btnIrTest = (Button) findViewById(R.id.btnIrTest);
        if (btnIrTest != null) {
            // Check IR availability
            ConsumerIrManager irManager = (ConsumerIrManager) getSystemService(Context.CONSUMER_IR_SERVICE);
            if (irManager != null && irManager.hasIrEmitter()) {
                btnIrTest.setVisibility(View.VISIBLE);
                btnIrTest.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(MainActivity.this, IrTestActivity.class);
                        startActivity(intent);
                    }
                });
            } else {
                // Hide completely if no IR hardware
                btnIrTest.setVisibility(View.GONE);
            }
        }

        Button btnDiagnostics = (Button) findViewById(R.id.btnDiagnostics);
        if (btnDiagnostics != null) {
            btnDiagnostics.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, DiagnosticsActivity.class);
                    startActivity(intent);
                }
            });
        }

        // TRAVEL
        Button btnGpsLocation = (Button) findViewById(R.id.btnGpsLocation);
        if (btnGpsLocation != null) {
            btnGpsLocation.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, LocationActivity.class);
                    startActivity(intent);
                }
            });
        }

        Button btnTrip = (Button) findViewById(R.id.btnTrip);
        if (btnTrip != null) {
            btnTrip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, TripActivity.class);
                    startActivity(intent);
                }
            });
        }

        Button btnCompass = (Button) findViewById(R.id.btnCompass);
        if (btnCompass != null) {
            btnCompass.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, CompassActivity.class);
                    startActivity(intent);
                }
            });
        }

        Button btnBeachNotes = (Button) findViewById(R.id.btnBeachNotes);
        if (btnBeachNotes != null) {
            btnBeachNotes.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, OutdoorNotesActivity.class);
                    startActivity(intent);
                }
            });
        }

        Button btnWalk = (Button) findViewById(R.id.btnWalk);
        if (btnWalk != null) {
            btnWalk.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    // Reuse TripActivity as instructed
                    Intent intent = new Intent(MainActivity.this, TripActivity.class);
                    startActivity(intent);
                }
            });
        }

        // GENERAL
        Button btnMasterData = (Button) findViewById(R.id.btnMasterData);
        if (btnMasterData != null) {
            btnMasterData.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, MasterDataActivity.class);
                    startActivity(intent);
                }
            });
        }

        // TOOLS
        Button btnLabCalculators = (Button) findViewById(R.id.btnLabCalculators);
        if (btnLabCalculators != null) {
            btnLabCalculators.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, LabCalculatorsActivity.class);
                    startActivity(intent);
                }
            });
        }
        Button btnResistorCalculator = (Button) findViewById(R.id.btnResistorCalculator);
        if (btnResistorCalculator != null) {
            btnResistorCalculator.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, ResistorCalculatorActivity.class);
                    startActivity(intent);
                }
            });
        }

        Button btnSpiritLevel = (Button) findViewById(R.id.btnSpiritLevel);
        if (btnSpiritLevel != null) {
            btnSpiritLevel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, SpiritLevelActivity.class);
                    startActivity(intent);
                }
            });
        }

        Button btnMotion = (Button) findViewById(R.id.btnMotion);
        if (btnMotion != null) {
            btnMotion.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, MotionIndicatorActivity.class);
                    startActivity(intent);
                }
            });
        }

        btnSettings = (Button) findViewById(R.id.btnSettings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                    startActivity(intent);
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (txtSyncStatus != null) {
            syncManager.resetProcessingItems();
            String status = syncManager.getSyncStatusText();
            txtSyncStatus.setText("Sync: " + status);
        }
    }

    private void showManualBarcodeDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Manual Barcode Entry");
        builder.setMessage("Scanner app not found. Please type the barcode:");

        final android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        builder.setView(input);

        builder.setPositiveButton("OK", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                String barcode = input.getText().toString().trim();
                if (!barcode.isEmpty()) {
                    processScannedBarcode(barcode);
                }
            }
        });
        builder.setNegativeButton("Cancel", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }

    private void processScannedBarcode(String barcode) {
        List<InventoryItem> items = inventoryRepository.getAllItems();
        InventoryItem foundItem = null;
        if (items != null) {
            for (InventoryItem item : items) {
                if (barcode.equalsIgnoreCase(item.barcode)) {
                    foundItem = item;
                    break;
                }
            }
        }

        if (foundItem != null) {
            Intent intent = new Intent(MainActivity.this, InventoryEditActivity.class);
            intent.putExtra("inventory_id", foundItem.id);
            startActivity(intent);
        } else {
            Toast.makeText(MainActivity.this, "Item not found, create new.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, InventoryEditActivity.class);
            intent.putExtra("scanned_barcode", barcode);
            startActivity(intent);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_SCAN) {
            if (resultCode == RESULT_OK) {
                String barcode = data.getStringExtra("SCAN_RESULT");
                if (barcode != null && !barcode.isEmpty()) {
                    processScannedBarcode(barcode);
                }
            }
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            Intent intent = new Intent(this, InventoryEditActivity.class);
            startActivity(intent);
            return true;
        } else if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
