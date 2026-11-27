package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.DatabaseHelper;
import com.chida.benchmate.db.InventoryRepository;
import com.chida.benchmate.db.CategoryRepository;
import com.chida.benchmate.db.LocationRepository;
import com.chida.benchmate.db.ProjectPartRepository;
import com.chida.benchmate.db.StockHistoryRepository;
import com.chida.benchmate.model.Unit;
import com.chida.benchmate.db.UnitRepository;
import com.chida.benchmate.model.InventoryItem;
import com.chida.benchmate.model.ProjectPart;
import com.chida.benchmate.model.StockHistory;
import com.chida.benchmate.db.PurchaseSourceRepository;
import com.chida.benchmate.model.PurchaseSource;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.graphics.BitmapFactory;
import com.chida.benchmate.util.ImageHelper;
import com.chida.benchmate.db.ImageRepository;
import android.widget.Spinner;
import java.util.ArrayList;

public class InventoryEditActivity extends Activity {

    private EditText editName;
    private Spinner spinCategory;
    private Spinner spinLocation;
    private EditText editBarcode;
    private EditText editDescription;
    private EditText editNotes;
    private EditText editMoq;
    private EditText editMinimumStock;
    private Button btnSave;
    private Button btnDelete;
    private Button btnPrintLabel;
    
    private LinearLayout containerNewQuantity;
    private EditText editQuantity;
    
    private LinearLayout containerStockManagement;
    private LinearLayout containerStockHistory;
    private LinearLayout containerStockHistoryWrapper;
    private TextView txtCurrentStock;
    private Button btnStockMinus1;
    private Button btnStockMinus5;
    private Button btnStockMinus10;
    private Button btnStockPlus1;
    private Button btnStockPlus5;
    private Button btnStockPlus10;
    private Button btnAdjustStock;
    private TextView txtPurchaseSource;
    private EditText editPurchaseUrl;
    private Button btnOpenPurchaseUrl;
    private PurchaseSourceRepository purchaseSourceRepo;
    private Long selectedPurchaseSourceId = null;
    private Long selectedUnitId = null;
    private Long selectedLocationId = null;
    private String selectedPurchaseSourceName = "Not Set";
    private List<PurchaseSource> purchaseSourcesList = new ArrayList<>();
    
    
    private LinearLayout containerImagesWrapper;
    private LinearLayout containerImages;
    private Button btnCaptureImage;
    private Button btnPickImage;
    private ImageRepository imageRepo;

    private LinearLayout containerProjectUsageWrapper;
    private LinearLayout containerProjectUsage;
    private TextView txtProjectSummary;

    private InventoryRepository repository;
    private ProjectPartRepository projectPartRepo;
    private StockHistoryRepository stockHistoryRepo;
    private CategoryRepository categoryRepo;
    private LocationRepository locationRepo;
    private DatabaseHelper dbHelper;
    private long inventoryId = -1;
    
    private List<String> categoriesList = new ArrayList<>();
    private ArrayAdapter<String> categoryAdapter;
    
    private List<String> locationsList = new ArrayList<>();
    private ArrayAdapter<String> locationAdapter;
    
    private boolean hasProjects = false;
    private double currentStockValue = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_edit);

        repository = new InventoryRepository(this);
        projectPartRepo = new ProjectPartRepository(this);
        stockHistoryRepo = new StockHistoryRepository(this);
        categoryRepo = new CategoryRepository(this);
        locationRepo = new LocationRepository(this);
        dbHelper = new DatabaseHelper(this);

        editName = (EditText) findViewById(R.id.editName);
        spinCategory = (Spinner) findViewById(R.id.spinCategory);
        spinLocation = (Spinner) findViewById(R.id.spinLocation);
        editBarcode = (EditText) findViewById(R.id.editBarcode);
        editDescription = (EditText) findViewById(R.id.editDescription);
        editNotes = (EditText) findViewById(R.id.editNotes);
        editMoq = (EditText) findViewById(R.id.editMoq);
        editMinimumStock = (EditText) findViewById(R.id.editMinimumStock);
        btnSave = (Button) findViewById(R.id.btnSave);
        btnDelete = (Button) findViewById(R.id.btnDelete);
        btnPrintLabel = (Button) findViewById(R.id.btnPrintLabel);
        
        containerNewQuantity = (LinearLayout) findViewById(R.id.containerNewQuantity);
        editQuantity = (EditText) findViewById(R.id.editQuantity);
        
        containerStockManagement = (LinearLayout) findViewById(R.id.containerStockManagement);
        txtCurrentStock = (TextView) findViewById(R.id.txtCurrentStock);
        btnStockMinus1 = (Button) findViewById(R.id.btnStockMinus1);
        btnStockMinus5 = (Button) findViewById(R.id.btnStockMinus5);
        btnStockMinus10 = (Button) findViewById(R.id.btnStockMinus10);
        btnStockPlus1 = (Button) findViewById(R.id.btnStockPlus1);
        btnStockPlus5 = (Button) findViewById(R.id.btnStockPlus5);
        btnStockPlus10 = (Button) findViewById(R.id.btnStockPlus10);
        btnAdjustStock = (Button) findViewById(R.id.btnAdjustStock);
        containerStockHistory = (LinearLayout) findViewById(R.id.containerStockHistory);
        containerStockHistoryWrapper = (LinearLayout) findViewById(R.id.containerStockHistoryWrapper);
        
        
        imageRepo = new ImageRepository(this);
        containerImagesWrapper = (LinearLayout) findViewById(R.id.containerImagesWrapper);
        containerImages = (LinearLayout) findViewById(R.id.containerImages);
        btnCaptureImage = (Button) findViewById(R.id.btnCaptureImage);
        btnPickImage = (Button) findViewById(R.id.btnPickImage);
        
        btnCaptureImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ImageHelper.dispatchTakePictureIntent(InventoryEditActivity.this);
            }
        });
        
        btnPickImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ImageHelper.dispatchPickImageIntent(InventoryEditActivity.this);
            }
        });

        containerProjectUsageWrapper = (LinearLayout) findViewById(R.id.containerProjectUsageWrapper);
        containerProjectUsage = (LinearLayout) findViewById(R.id.containerProjectUsage);
        txtProjectSummary = (TextView) findViewById(R.id.txtProjectSummary);

        setupSpinners();
        purchaseSourceRepo = new PurchaseSourceRepository(this);
        txtPurchaseSource = (TextView) findViewById(R.id.txtPurchaseSource);
        editPurchaseUrl = (EditText) findViewById(R.id.editPurchaseUrl);
        btnOpenPurchaseUrl = (Button) findViewById(R.id.btnOpenPurchaseUrl);
        
        txtPurchaseSource.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPurchaseSourceDialog();
            }
        });

        btnOpenPurchaseUrl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openPurchaseUrl();
            }
        });


        Intent intent = getIntent();
        if (intent != null) {
            inventoryId = intent.getLongExtra("inventory_id", -1);
            String scannedBarcode = intent.getStringExtra("scanned_barcode");
            if (scannedBarcode != null && !scannedBarcode.isEmpty()) {
                editBarcode.setText(scannedBarcode);
            }
        }

        if (inventoryId != -1) {
            containerNewQuantity.setVisibility(View.GONE);
            containerStockManagement.setVisibility(View.VISIBLE);
            if (containerStockHistoryWrapper != null) {
                containerStockHistoryWrapper.setVisibility(View.VISIBLE);
            }
            btnDelete.setVisibility(View.VISIBLE);
            if (btnPrintLabel != null) btnPrintLabel.setVisibility(View.VISIBLE);
            containerProjectUsageWrapper.setVisibility(View.VISIBLE);
            if (containerImagesWrapper != null) containerImagesWrapper.setVisibility(View.VISIBLE);
            loadItem();
            loadStockHistory();
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveItem();
            }
        });

        if (btnPrintLabel != null) {
            btnPrintLabel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (inventoryId != -1) {
                        Intent printIntent = new Intent(InventoryEditActivity.this, LabelPrintActivity.class);
                        printIntent.putExtra(LabelPrintActivity.EXTRA_ITEM_ID, inventoryId);
                        startActivity(printIntent);
                    }
                }
            });
        }

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete();
            }
        });
        
        btnStockPlus1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performStockAdjustment(1, "Quick Stock Add");
            }
        });
        
        btnStockPlus5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performStockAdjustment(5, "Quick Stock Add");
            }
        });

        btnStockPlus10.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performStockAdjustment(10, "Quick Stock Add");
            }
        });
        
        btnStockMinus1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentStockValue - 1 < 0) {
                    Toast.makeText(InventoryEditActivity.this, "Insufficient stock", Toast.LENGTH_SHORT).show();
                } else {
                    performStockAdjustment(-1, "Quick Stock Remove");
                }
            }
        });
        
        btnStockMinus5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentStockValue - 5 < 0) {
                    Toast.makeText(InventoryEditActivity.this, "Insufficient stock", Toast.LENGTH_SHORT).show();
                } else {
                    performStockAdjustment(-5, "Quick Stock Remove");
                }
            }
        });

        btnStockMinus10.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentStockValue - 10 < 0) {
                    Toast.makeText(InventoryEditActivity.this, "Insufficient stock", Toast.LENGTH_SHORT).show();
                } else {
                    performStockAdjustment(-10, "Quick Stock Remove");
                }
            }
        });
        
        btnAdjustStock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSetStockDialog();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (inventoryId != -1) {
            loadItem(); // this will also refresh spinners if master data changed
            loadStockHistory();
            loadProjectUsage();
            loadImages();
        } else {
            // For new item, just refresh the spinner master data
            setupSpinners();
        purchaseSourceRepo = new PurchaseSourceRepository(this);
        txtPurchaseSource = (TextView) findViewById(R.id.txtPurchaseSource);
        editPurchaseUrl = (EditText) findViewById(R.id.editPurchaseUrl);
        btnOpenPurchaseUrl = (Button) findViewById(R.id.btnOpenPurchaseUrl);
        
        txtPurchaseSource.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPurchaseSourceDialog();
            }
        });

        btnOpenPurchaseUrl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openPurchaseUrl();
            }
        });

        }
    }

    private void setupSpinners() {
        java.util.Set<String> uniqueCategories = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        // 1. Categories from master table (inventory_categories)
        List<com.chida.benchmate.model.Category> cats = categoryRepo.getAll();
        for (com.chida.benchmate.model.Category c : cats) {
            if (c.getName() != null && !c.getName().trim().isEmpty()) {
                uniqueCategories.add(c.getName().trim());
            }
        }

        // 2. Categories in use across existing inventory items
        List<String> inUseCats = repository.getDistinctCategories();
        for (String c : inUseCats) {
            if (c != null && !c.trim().isEmpty()) {
                uniqueCategories.add(c.trim());
            }
        }

        categoriesList.clear();
        categoriesList.add("Select Category");
        categoriesList.addAll(uniqueCategories);

        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoriesList);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinCategory.setAdapter(categoryAdapter);

        locationsList.clear();
        locationsList.add("Select Location");
        // Autocomplete removed for locations as it uses a selector now.
        locationAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, locationsList);
        locationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinLocation.setAdapter(locationAdapter);
    }

    private void loadItem() {
        InventoryItem item = repository.getItem(inventoryId);
        if (item != null) {
            editName.setText(item.name);
            
            // Reload base master data first to ensure no stale data
            setupSpinners();
        purchaseSourceRepo = new PurchaseSourceRepository(this);
        txtPurchaseSource = (TextView) findViewById(R.id.txtPurchaseSource);
        editPurchaseUrl = (EditText) findViewById(R.id.editPurchaseUrl);
        btnOpenPurchaseUrl = (Button) findViewById(R.id.btnOpenPurchaseUrl);
        
        txtPurchaseSource.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPurchaseSourceDialog();
            }
        });

        btnOpenPurchaseUrl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openPurchaseUrl();
            }
        });

            
            // Handle Category Selection
            if (item.category != null && !item.category.trim().isEmpty()) {
                String cat = item.category.trim();
                int catIndex = -1;
                for (int i = 0; i < categoriesList.size(); i++) {
                    if (categoriesList.get(i).equalsIgnoreCase(cat)) {
                        catIndex = i;
                        break;
                    }
                }
                if (catIndex == -1) {
                    // Legacy value not in master list
                    categoriesList.add(cat);
                    categoryAdapter.notifyDataSetChanged();
                    spinCategory.setSelection(categoriesList.size() - 1);
                } else {
                    spinCategory.setSelection(catIndex);
                }
            } else {
                spinCategory.setSelection(0);
            }
            
            // Handle Location Selection
            if (item.location != null && !item.location.trim().isEmpty()) {
                String loc = item.location.trim();
                int locIndex = -1;
                for (int i = 0; i < locationsList.size(); i++) {
                    if (locationsList.get(i).equalsIgnoreCase(loc)) {
                        locIndex = i;
                        break;
                    }
                }
                if (locIndex == -1) {
                    locationsList.add(loc);
                    locationAdapter.notifyDataSetChanged();
                    spinLocation.setSelection(locationsList.size() - 1);
                } else {
                    spinLocation.setSelection(locIndex);
                }
            } else {
                spinLocation.setSelection(0);
            }
            
            editBarcode.setText(item.barcode);
            editDescription.setText(item.description);
            editNotes.setText(item.notes);
            if (editMoq != null) {
                editMoq.setText(String.valueOf(item.moq));
            }
            if (editMinimumStock != null) {
                editMinimumStock.setText(String.valueOf(item.minimumStockQuantity));
            }
            
            currentStockValue = item.quantity;
            txtCurrentStock.setText(String.valueOf(currentStockValue));

            selectedPurchaseSourceId = item.purchaseSourceId;
            if (selectedPurchaseSourceId != null) {
                PurchaseSource source = purchaseSourceRepo.getById(selectedPurchaseSourceId);
                if (source != null) {
                    selectedPurchaseSourceName = source.getName();
                } else {
                    selectedPurchaseSourceName = "Unknown Source";
                }
            } else {
                selectedPurchaseSourceName = "Not Set";
            }
            txtPurchaseSource.setText(selectedPurchaseSourceName);
            editPurchaseUrl.setText(item.purchaseUrl);
        } else {
            Toast.makeText(this, "Unable to load inventory", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void loadStockHistory() {
        if (containerStockHistory == null) return;
        containerStockHistory.removeAllViews();
        
        List<StockHistory> historyList = stockHistoryRepo.getHistoryForInventory(inventoryId);
        
        if (historyList.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No stock history yet.");
            emptyText.setPadding(0, 8, 0, 8);
            containerStockHistory.addView(emptyText);
            return;
        }
        
        LayoutInflater inflater = LayoutInflater.from(this);
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.US);
        
        for (StockHistory h : historyList) {
            View view = inflater.inflate(R.layout.item_stock_history, containerStockHistory, false);
            TextView txtHistoryChange = (TextView) view.findViewById(R.id.txtHistoryChange);
            TextView txtHistoryReason = (TextView) view.findViewById(R.id.txtHistoryReason);
            TextView txtHistoryDate = (TextView) view.findViewById(R.id.txtHistoryDate);
            
            if (h.getQuantityChange() > 0) {
                txtHistoryChange.setText("+" + h.getQuantityChange());
                txtHistoryChange.setTextColor(Color.parseColor("#388E3C")); // Green
            } else {
                txtHistoryChange.setText(String.valueOf(h.getQuantityChange()));
                txtHistoryChange.setTextColor(Color.parseColor("#D32F2F")); // Red
            }
            
            txtHistoryReason.setText(h.getReason() == null || h.getReason().isEmpty() ? "No reason provided" : h.getReason());
            txtHistoryDate.setText(sdf.format(new Date(h.getCreatedAt())));
            
            containerStockHistory.addView(view);
        }
    }

    private void showStockDialog(final String title, String hint, final boolean isAdd) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText inputQty = new EditText(this);
        inputQty.setHint(hint);
        inputQty.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(inputQty);

        final EditText inputReason = new EditText(this);
        inputReason.setHint("Reason (optional)");
        inputReason.setInputType(InputType.TYPE_CLASS_TEXT);
        layout.addView(inputReason);

        builder.setView(layout);

        builder.setPositiveButton(isAdd ? "Add" : "Remove", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String qtyStr = inputQty.getText().toString().trim();
                if (qtyStr.isEmpty()) return;
                
                try {
                    int qty = Integer.parseInt(qtyStr);
                    if (qty <= 0) {
                        Toast.makeText(InventoryEditActivity.this, "Quantity must be > 0", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (!isAdd && qty > currentStockValue) {
                        Toast.makeText(InventoryEditActivity.this, "Insufficient stock", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    int change = isAdd ? qty : -qty;
                    performStockAdjustment(change, inputReason.getText().toString().trim());
                    
                } catch (NumberFormatException e) {
                    Toast.makeText(InventoryEditActivity.this, "Invalid quantity", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    
    private void showSetStockDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Set Stock Level");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText inputQty = new EditText(this);
        inputQty.setHint("New Stock Quantity");
        inputQty.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputQty.setText(String.valueOf(currentStockValue));
        layout.addView(inputQty);

        final EditText inputReason = new EditText(this);
        inputReason.setHint("Reason (optional)");
        inputReason.setInputType(InputType.TYPE_CLASS_TEXT);
        layout.addView(inputReason);

        builder.setView(layout);

        builder.setPositiveButton("Set", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String qtyStr = inputQty.getText().toString().trim();
                if (qtyStr.isEmpty()) return;
                
                try {
                    int newQty = Integer.parseInt(qtyStr);
                    if (newQty < 0) {
                        Toast.makeText(InventoryEditActivity.this, "Quantity cannot be negative", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    double change = newQty - currentStockValue;
                    performStockAdjustment(change, inputReason.getText().toString().trim());
                    
                } catch (NumberFormatException e) {
                    Toast.makeText(InventoryEditActivity.this, "Invalid quantity", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void performStockAdjustment(double quantityChange, String reason) {
        if (quantityChange == 0) {
            Toast.makeText(this, "No stock change required.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = repository.adjustStock(inventoryId, quantityChange, reason);

        if (success) {
            loadItem();
            loadStockHistory();
            loadProjectUsage();
            loadImages();
        } else {
            Toast.makeText(this, "Error adjusting stock or insufficient quantity", Toast.LENGTH_SHORT).show();
        }
    }

    
    private void loadImages() {
        if (containerImages == null || imageRepo == null) return;
        containerImages.removeAllViews();
        List<String> images = imageRepo.getInventoryImages(inventoryId);
        
        if (images.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No images attached.");
            emptyText.setPadding(0, 8, 0, 8);
            containerImages.addView(emptyText);
            return;
        }
        
        for (String uri : images) {
            ImageView imageView = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 400);
            params.setMargins(0, 8, 0, 8);
            imageView.setLayoutParams(params);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setImageBitmap(BitmapFactory.decodeFile(uri));
            containerImages.addView(imageView);
        }
    }

    private void loadProjectUsage() {
        if (containerProjectUsage == null || projectPartRepo == null) return;
        
        containerProjectUsage.removeAllViews();
        List<ProjectPart> parts = projectPartRepo.getProjectsForInventoryItem(inventoryId);
        
        hasProjects = !parts.isEmpty();
        
        if (parts.isEmpty()) {
            TextView txtNoProjects = new TextView(this);
            txtNoProjects.setText("This item is not currently assigned to any project.");
            txtNoProjects.setPadding(0, 8, 0, 8);
            containerProjectUsage.addView(txtNoProjects);
            
            String summaryText = "Projects: 0\nTotal Required: 0\nTotal Used: 0\nTotal Remaining: 0\nCurrent Stock: " + currentStockValue + "\nOverall Status: Not assigned";
            txtProjectSummary.setText(summaryText);
            return;
        }
        
        int totalProjects = parts.size();
        int totalRequired = 0;
        int totalUsed = 0;
        int totalRemaining = 0;
        
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        LayoutInflater inflater = LayoutInflater.from(this);
        
        for (final ProjectPart part : parts) {
            View usageView = inflater.inflate(R.layout.item_inventory_project_usage, containerProjectUsage, false);
            
            TextView txtProjectName = (TextView) usageView.findViewById(R.id.txtProjectName);
            TextView txtUsageDetails = (TextView) usageView.findViewById(R.id.txtUsageDetails);
            TextView txtStatus = (TextView) usageView.findViewById(R.id.txtStatus);
            TextView txtNote = (TextView) usageView.findViewById(R.id.txtNote);
            
            String projectName = "Unknown Project";
            String projectStatus = "Planning";
            boolean isReady = true;

            Cursor projCursor = db.query("projects", new String[]{"name", "status"}, "id=?", new String[]{String.valueOf(part.getProjectId())}, null, null, null);
            if (projCursor != null && projCursor.moveToFirst()) {
                projectName = projCursor.getString(0);
                projectStatus = projCursor.getString(1);
                projCursor.close();
            } else if (projCursor != null) {
                projCursor.close();
            }
            
            // Check project readiness
            Cursor partsCursor = db.query("project_parts", new String[]{"quantityRequired", "quantityUsed", "inventoryId"}, "projectId=?", new String[]{String.valueOf(part.getProjectId())}, null, null, null);
            if (partsCursor != null) {
                while (partsCursor.moveToNext()) {
                    int req = partsCursor.getInt(0);
                    int us = partsCursor.getInt(1);
                    long invId = partsCursor.getLong(2);
                    int rem = req - us;
                    if (rem > 0) {
                        Cursor invCursor = db.query("inventory", new String[]{"quantity"}, "id=?", new String[]{String.valueOf(invId)}, null, null, null);
                        if (invCursor != null && invCursor.moveToFirst()) {
                            double stock = invCursor.getDouble(0);
                            if (stock < rem) {
                                isReady = false;
                            }
                            invCursor.close();
                        } else {
                            isReady = false;
                            if (invCursor != null) invCursor.close();
                        }
                    }
                }
                partsCursor.close();
            }
            
            double required = part.getQuantityRequired();
            double used = part.getQuantityUsed();
            double remaining = required - used;
            if (remaining < 0) remaining = 0;
            
            totalRequired += required;
            totalUsed += used;
            totalRemaining += remaining;
            
            txtProjectName.setText(projectName);
            if (txtUsageDetails != null) {
                txtUsageDetails.setText(required + " required / " + used + " used / " + remaining + " remaining");
            }
            
            if (remaining <= 0) {
                txtStatus.setText("COMPLETE (" + projectStatus + ")");
                txtStatus.setTextColor(Color.parseColor("#388E3C")); // Green
            } else if (currentStockValue >= remaining) {
                txtStatus.setText((isReady ? "READY" : "WAITING FOR PARTS") + " (" + projectStatus + ")");
                txtStatus.setTextColor(Color.parseColor(isReady ? "#388E3C" : "#F57C00"));
            } else {
                txtStatus.setText("INSUFFICIENT STOCK (" + projectStatus + ")");
                txtStatus.setTextColor(Color.parseColor("#D32F2F")); // Red
            }
            
            if (part.getNotes() != null && !part.getNotes().isEmpty()) {
                txtNote.setText("Note: " + part.getNotes());
                txtNote.setVisibility(View.VISIBLE);
            } else {
                txtNote.setVisibility(View.GONE);
            }
            
            usageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(InventoryEditActivity.this, ProjectEditActivity.class);
                    intent.putExtra("PROJECT_ID", part.getProjectId());
                    startActivity(intent);
                }
            });
            
            containerProjectUsage.addView(usageView);
        }
        
        String overallStatus;
        if (totalRemaining <= 0) {
            overallStatus = "Complete";
        } else if (currentStockValue >= totalRemaining) {
            overallStatus = "Available";
        } else {
            overallStatus = "Insufficient Stock";
        }
        
        String summaryText = "Projects: " + totalProjects + "\n" +
                             "Total Required: " + totalRequired + "\n" +
                             "Total Used: " + totalUsed + "\n" +
                             "Total Remaining: " + totalRemaining + "\n" +
                             "Current Stock: " + currentStockValue + "\n" +
                             "Overall Status: " + overallStatus;
                             
        txtProjectSummary.setText(summaryText);
    }

    private void saveItem() {
        String name = editName.getText().toString().trim();
        
        String category = "";
        if (spinCategory.getSelectedItemPosition() > 0) {
            category = spinCategory.getSelectedItem().toString().trim();
        }
        
        String location = "";
        if (spinLocation.getSelectedItemPosition() > 0) {
            location = spinLocation.getSelectedItem().toString().trim();
        }
        
        String barcode = editBarcode.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String notes = editNotes.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        String moqStr = editMoq != null ? editMoq.getText().toString().trim() : "";
        double moq = 0.0;
        if (!moqStr.isEmpty()) {
            try {
                moq = Double.parseDouble(moqStr);
                if (moq < 0) {
                    android.widget.Toast.makeText(this, "MOQ cannot be negative", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                moq = 0;
            }
        }

        String minStockStr = editMinimumStock != null ? editMinimumStock.getText().toString().trim() : "";
        int minimumStockQuantity = 0;
        if (!minStockStr.isEmpty()) {
            try {
                minimumStockQuantity = Integer.parseInt(minStockStr);
                if (minimumStockQuantity < 0) {
                    android.widget.Toast.makeText(this, "Minimum Stock cannot be negative", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                minimumStockQuantity = 0;
            }
        }

        boolean success;
        if (inventoryId == -1) {
            String qtyStr = editQuantity != null ? editQuantity.getText().toString().trim() : "";
            double quantity = 0.0;
            if (!qtyStr.isEmpty()) {
                try {
                    quantity = Integer.parseInt(qtyStr);
                } catch (NumberFormatException e) {
                    quantity = 0;
                }
            }
            
            
            String purchaseUrl = editPurchaseUrl.getText().toString().trim();
            if (purchaseUrl.isEmpty()) purchaseUrl = null;
            success = repository.addItem(name, category, quantity, moq, minimumStockQuantity, location, barcode, description, notes, selectedUnitId, selectedPurchaseSourceId, purchaseUrl, selectedLocationId);
            if (success) {
                Toast.makeText(this, "Item added", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Unable to save item", Toast.LENGTH_SHORT).show();
            }
        } else {
            
            String purchaseUrl = editPurchaseUrl.getText().toString().trim();
            if (purchaseUrl.isEmpty()) purchaseUrl = null;
            success = repository.updateItem(inventoryId, name, category, currentStockValue, moq, minimumStockQuantity, location, barcode, description, notes, selectedUnitId, selectedPurchaseSourceId, purchaseUrl, selectedLocationId);
            if (success) {
                Toast.makeText(this, "Item updated", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Unable to update item", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void confirmDelete() {
        if (hasProjects) {
            new AlertDialog.Builder(this)
                .setTitle("Cannot Delete")
                .setMessage("This item is used by one or more projects and cannot be deleted.")
                .setPositiveButton("OK", null)
                .show();
            return;
        }
        
        // Also check POs
        boolean hasPOs = false;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor poC = db.query("purchase_order_items", new String[]{"id"}, "inventoryId=?", new String[]{String.valueOf(inventoryId)}, null, null, null);
        if (poC != null) {
            hasPOs = poC.moveToFirst();
            poC.close();
        }
        
        if (hasPOs) {
            new AlertDialog.Builder(this)
                .setTitle("Cannot Delete")
                .setMessage("This item is used in one or more purchase orders and cannot be deleted.")
                .setPositiveButton("OK", null)
                .show();
            return;
        }

        String message = "Delete this item?";
        
        new AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage(message)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        deleteItem();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteItem() {
        if (inventoryId == -1) return;
        boolean success = repository.deleteItem(inventoryId);
        if (success) {
            Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Unable to delete item", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPurchaseSourceDialog() {
        purchaseSourcesList = purchaseSourceRepo.getActive();
        final String[] items = new String[purchaseSourcesList.size() + 1];
        items[0] = "Not Set";
        for (int i = 0; i < purchaseSourcesList.size(); i++) {
            PurchaseSource src = purchaseSourcesList.get(i);
            String display = src.getName();
            if (src.getLocation() != null && !src.getLocation().isEmpty()) {
                display += " - " + src.getLocation();
            }
            items[i + 1] = display;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Purchase Source");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    selectedPurchaseSourceId = null;
                    selectedPurchaseSourceName = "Not Set";
                } else {
                    PurchaseSource src = purchaseSourcesList.get(which - 1);
                    selectedPurchaseSourceId = src.getId();
                    selectedPurchaseSourceName = src.getName();
                }
                txtPurchaseSource.setText(selectedPurchaseSourceName);
            }
        });
        builder.show();
    }

    private void openPurchaseUrl() {
        String url = editPurchaseUrl.getText().toString().trim();
        if (url.isEmpty()) {
            Toast.makeText(this, "Purchase URL not set", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
            startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(this, "No browser available", Toast.LENGTH_SHORT).show();
        }
    }
}
