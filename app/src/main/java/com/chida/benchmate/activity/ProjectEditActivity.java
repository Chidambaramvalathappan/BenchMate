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
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.graphics.BitmapFactory;
import com.chida.benchmate.util.ImageHelper;
import com.chida.benchmate.db.ImageRepository;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.DatabaseHelper;
import com.chida.benchmate.db.ProjectPartRepository;
import com.chida.benchmate.db.StockHistoryRepository;
import com.chida.benchmate.model.ProjectPart;

import java.util.List;

public class ProjectEditActivity extends Activity {

    private EditText editProjectName;
    private Spinner spinProjectStatus;
    private EditText editProjectDescription;
    private Button btnDelete;
    
    private TextView lblPartsHeader;
    private LinearLayout containerParts;
    private Button btnAddPart;
    private TextView txtEmptyParts;
    private View summaryDivider;
    private TextView lblSummaryHeader;
    private TextView txtProjectSummary;
    private LinearLayout sectionDetails;
    private LinearLayout sectionParts;
    private LinearLayout sectionImages;
    private LinearLayout sectionNotes;
    
    private Button btnTabDetails;
    private Button btnTabParts;
    private Button btnTabImages;
    private Button btnTabNotes;
    
    private EditText editProjectNotes;
    private LinearLayout containerProjectImages;
    private Button btnProjectCaptureImage;
    private Button btnProjectPickImage;
    
    private ImageRepository imageRepo;

    
    private DatabaseHelper dbHelper;
    private ProjectPartRepository partRepo;
    private StockHistoryRepository stockHistoryRepo;
    private long projectId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_edit);

        editProjectName = (EditText) findViewById(R.id.editProjectName);
        spinProjectStatus = (Spinner) findViewById(R.id.spinProjectStatus);
        editProjectDescription = (EditText) findViewById(R.id.editProjectDescription);
        
        String[] statusOptions = {"Planning", "In Progress", "Completed", "On Hold", "Cancelled"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statusOptions);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinProjectStatus.setAdapter(statusAdapter);
        
        lblPartsHeader = (TextView) findViewById(R.id.lblPartsHeader);
        containerParts = (LinearLayout) findViewById(R.id.containerParts);
        btnAddPart = (Button) findViewById(R.id.btnAddPart);
        txtEmptyParts = (TextView) findViewById(R.id.txtEmptyParts);
        summaryDivider = (View) findViewById(R.id.summaryDivider);
        lblSummaryHeader = (TextView) findViewById(R.id.lblSummaryHeader);
        txtProjectSummary = (TextView) findViewById(R.id.txtProjectSummary);

        sectionDetails = (LinearLayout) findViewById(R.id.sectionDetails);
        sectionParts = (LinearLayout) findViewById(R.id.sectionParts);
        sectionImages = (LinearLayout) findViewById(R.id.sectionImages);
        sectionNotes = (LinearLayout) findViewById(R.id.sectionNotes);
        
        btnTabDetails = (Button) findViewById(R.id.btnTabDetails);
        btnTabParts = (Button) findViewById(R.id.btnTabParts);
        btnTabImages = (Button) findViewById(R.id.btnTabImages);
        btnTabNotes = (Button) findViewById(R.id.btnTabNotes);
        
        editProjectNotes = (EditText) findViewById(R.id.editProjectNotes);
        containerProjectImages = (LinearLayout) findViewById(R.id.containerProjectImages);
        btnProjectCaptureImage = (Button) findViewById(R.id.btnProjectCaptureImage);
        btnProjectPickImage = (Button) findViewById(R.id.btnProjectPickImage);
        
        imageRepo = new ImageRepository(this);
        
        View.OnClickListener tabListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sectionDetails.setVisibility(View.GONE);
                sectionParts.setVisibility(View.GONE);
                sectionImages.setVisibility(View.GONE);
                sectionNotes.setVisibility(View.GONE);
                
                btnTabDetails.setBackgroundColor(Color.LTGRAY);
                btnTabParts.setBackgroundColor(Color.LTGRAY);
                btnTabImages.setBackgroundColor(Color.LTGRAY);
                btnTabNotes.setBackgroundColor(Color.LTGRAY);
                
                int id = v.getId();
                if (id == R.id.btnTabDetails) {
                    sectionDetails.setVisibility(View.VISIBLE);
                    btnTabDetails.setBackgroundColor(Color.DKGRAY);
                } else if (id == R.id.btnTabParts) {
                    sectionParts.setVisibility(View.VISIBLE);
                    btnTabParts.setBackgroundColor(Color.DKGRAY);
                } else if (id == R.id.btnTabImages) {
                    sectionImages.setVisibility(View.VISIBLE);
                    btnTabImages.setBackgroundColor(Color.DKGRAY);
                } else if (id == R.id.btnTabNotes) {
                    sectionNotes.setVisibility(View.VISIBLE);
                    btnTabNotes.setBackgroundColor(Color.DKGRAY);
                }
            }
        };
        
        btnTabDetails.setOnClickListener(tabListener);
        btnTabParts.setOnClickListener(tabListener);
        btnTabImages.setOnClickListener(tabListener);
        btnTabNotes.setOnClickListener(tabListener);
        
        // Initial state
        btnTabDetails.performClick();
        
        btnProjectCaptureImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (projectId == -1) {
                    Toast.makeText(ProjectEditActivity.this, "Save project first to attach images", Toast.LENGTH_SHORT).show();
                    return;
                }
                ImageHelper.dispatchTakePictureIntent(ProjectEditActivity.this);
            }
        });
        
        btnProjectPickImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (projectId == -1) {
                    Toast.makeText(ProjectEditActivity.this, "Save project first to attach images", Toast.LENGTH_SHORT).show();
                    return;
                }
                ImageHelper.dispatchPickImageIntent(ProjectEditActivity.this);
            }
        });

        
        Button btnSave = (Button) findViewById(R.id.btnSave);
        btnDelete = (Button) findViewById(R.id.btnDelete);

        dbHelper = new DatabaseHelper(this);
        partRepo = new ProjectPartRepository(this);
        stockHistoryRepo = new StockHistoryRepository(this);

        if (getIntent().hasExtra("PROJECT_ID")) {
            projectId = getIntent().getLongExtra("PROJECT_ID", -1);
            if (projectId != -1) {
                loadProjectData();
                lblPartsHeader.setVisibility(View.VISIBLE);
                containerParts.setVisibility(View.VISIBLE);
                btnAddPart.setVisibility(View.VISIBLE);
                summaryDivider.setVisibility(View.VISIBLE);
                lblSummaryHeader.setVisibility(View.VISIBLE);
                txtProjectSummary.setVisibility(View.VISIBLE);
            }
        } else {
            btnDelete.setVisibility(View.GONE);
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    saveProject();
                }
            });
        }
        
        if (btnDelete != null) {
            btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deleteProject();
                }
            });
        }
        
        if (btnAddPart != null) {
            btnAddPart.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(ProjectEditActivity.this, ProjectPartEditActivity.class);
                    intent.putExtra("PROJECT_ID", projectId);
                    startActivity(intent);
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (projectId != -1) {
            loadParts();
            loadImages();
        }
    }
    
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong("PROJECT_ID", projectId);
    }
    
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null) {
            long savedId = savedInstanceState.getLong("PROJECT_ID", -1);
            if (savedId != -1) {
                projectId = savedId;
                lblPartsHeader.setVisibility(View.VISIBLE);
                containerParts.setVisibility(View.VISIBLE);
                btnAddPart.setVisibility(View.VISIBLE);
                summaryDivider.setVisibility(View.VISIBLE);
                lblSummaryHeader.setVisibility(View.VISIBLE);
                txtProjectSummary.setVisibility(View.VISIBLE);
                loadProjectData();
            }
        }
    }

    
    private void loadImages() {
        if (containerProjectImages == null || imageRepo == null) return;
        containerProjectImages.removeAllViews();
        List<String> images = imageRepo.getProjectImages(projectId);
        
        if (images.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No images attached.");
            emptyText.setPadding(0, 8, 0, 8);
            containerProjectImages.addView(emptyText);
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
            containerProjectImages.addView(imageView);
        }
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ImageHelper.REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            String imagePath = ImageHelper.handleCameraResult();
            if (imagePath != null && projectId != -1) {
                imageRepo.addProjectImage(projectId, imagePath);
                loadImages();
            }
        } else if (requestCode == ImageHelper.REQUEST_IMAGE_PICK && resultCode == RESULT_OK && data != null) {
            String imagePath = ImageHelper.handleGalleryResult(this, data.getData());
            if (imagePath != null && projectId != -1) {
                imageRepo.addProjectImage(projectId, imagePath);
                loadImages();
            }
        }
    }

    private void loadProjectData() {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query("projects", 
                    new String[]{"name", "status", "description", "notes"}, 
                    "id = ?", new String[]{String.valueOf(projectId)}, null, null, null);
                    
            if (cursor.moveToFirst()) {
                editProjectName.setText(cursor.getString(0));
                
                String status = cursor.getString(1);
                ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinProjectStatus.getAdapter();
                boolean found = false;
                if (status != null) {
                    for (int i = 0; i < adapter.getCount(); i++) {
                        if (adapter.getItem(i).equals(status)) {
                            spinProjectStatus.setSelection(i);
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        // If it's a custom status from before, add it to the adapter temporarily
                        adapter.add(status);
                        spinProjectStatus.setSelection(adapter.getCount() - 1);
                    }
                }
                
                editProjectDescription.setText(cursor.getString(2));
                editProjectNotes.setText(cursor.getString(3) != null ? cursor.getString(3) : "");
            }
            cursor.close();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading project", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadParts() {
        containerParts.removeAllViews();
        List<ProjectPart> parts = partRepo.getPartsForProject(projectId);
        
        if (parts.isEmpty()) {
            txtEmptyParts.setVisibility(View.VISIBLE);
            containerParts.setVisibility(View.GONE);
            txtProjectSummary.setText("Total Parts: 0\nParts Fulfilled: 0\nParts Remaining: 0\nParts With Insufficient Stock: 0");
            return;
        } else {
            txtEmptyParts.setVisibility(View.GONE);
            containerParts.setVisibility(View.VISIBLE);
        }
        
        int totalParts = parts.size();
        int partsFulfilled = 0;
        int partsRemaining = 0;
        int partsInsufficient = 0;
        
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        LayoutInflater inflater = LayoutInflater.from(this);
        
        for (final ProjectPart part : parts) {
            View partView = inflater.inflate(R.layout.item_project_part, containerParts, false);
            
            TextView txtPartName = (TextView) partView.findViewById(R.id.txtPartName);
            TextView txtUsageDetails = (TextView) partView.findViewById(R.id.txtUsageDetails);
            TextView txtPartStatus = (TextView) partView.findViewById(R.id.txtPartStatus);
            TextView txtPartNote = (TextView) partView.findViewById(R.id.txtPartNote);
            
            String tempItemName = "Unknown Item";
            int tempStock = 0;
            int tempMinStock = 0;
            
            Cursor invCursor = db.query("inventory", new String[]{"name", "quantity", "minimumStockQuantity"}, "id=?", new String[]{String.valueOf(part.getInventoryId())}, null, null, null);
            if (invCursor != null && invCursor.moveToFirst()) {
                tempItemName = invCursor.getString(0);
                tempStock = invCursor.getInt(1);
                tempMinStock = invCursor.getInt(2);
                invCursor.close();
            } else if (invCursor != null) {
                invCursor.close();
            }
            
            final String itemName = tempItemName;
            final double stock = tempStock;
            final double minStock = tempMinStock;
            
            txtPartName.setText(itemName);
            double remainingRequiredCalc = part.getQuantityRequired() - part.getQuantityUsed();
            if (remainingRequiredCalc < 0) remainingRequiredCalc = 0;
            
            String usageInfo = part.getQuantityRequired() + " required / " 
                             + part.getQuantityUsed() + " used / " 
                             + remainingRequiredCalc + " remaining\n"
                             + "Current Stock: " + stock + " | Minimum Stock: " + minStock;
            if (txtUsageDetails != null) {
                txtUsageDetails.setText(usageInfo);
            }
            
            if (part.getNotes() != null && !part.getNotes().isEmpty()) {
                txtPartNote.setText(part.getNotes());
                txtPartNote.setVisibility(View.VISIBLE);
            } else {
                txtPartNote.setVisibility(View.GONE);
            }
            
            LinearLayout containerUseActions = (LinearLayout) partView.findViewById(R.id.containerUseActions);
            Button btnUse1 = (Button) partView.findViewById(R.id.btnUse1);
            Button btnUse5 = (Button) partView.findViewById(R.id.btnUse5);
            Button btnUseAll = (Button) partView.findViewById(R.id.btnUseAll);
            Button btnUseCustom = (Button) partView.findViewById(R.id.btnUseCustom);
            
            final double remainingRequired = part.getQuantityRequired() - part.getQuantityUsed();
            if (remainingRequired <= 0) {
                txtPartStatus.setText("COMPLETE");
                txtPartStatus.setTextColor(Color.parseColor("#9E9E9E")); // Grey
                partView.setBackgroundColor(Color.parseColor("#F5F5F5")); // Light grey for completed items
                
                partsFulfilled++;
                
                containerUseActions.setVisibility(View.GONE);
            } else if (stock <= 0) {
                txtPartStatus.setText("OUT OF STOCK");
                txtPartStatus.setTextColor(Color.parseColor("#D32F2F")); // Red
                partView.setBackgroundColor(Color.parseColor("#FFFFFF"));
                
                partsRemaining += remainingRequired;
                partsInsufficient++;
                
                containerUseActions.setVisibility(View.VISIBLE);
                btnUse1.setEnabled(false);
                btnUse5.setEnabled(false);
                btnUseAll.setEnabled(false);
                btnUseCustom.setEnabled(false);
            } else if (stock < remainingRequired) {
                txtPartStatus.setText("INSUFFICIENT STOCK");
                txtPartStatus.setTextColor(Color.parseColor("#F57C00")); // Orange
                partView.setBackgroundColor(Color.parseColor("#FFFFFF"));
                
                partsRemaining += remainingRequired;
                partsInsufficient++;
                
                containerUseActions.setVisibility(View.VISIBLE);
                btnUse1.setEnabled(true);
                btnUse5.setEnabled(stock >= 5 && remainingRequired >= 5);
                btnUseAll.setEnabled(true);
                btnUseCustom.setEnabled(true);
            } else {
                txtPartStatus.setText("AVAILABLE");
                txtPartStatus.setTextColor(Color.parseColor("#388E3C")); // Green
                partView.setBackgroundColor(Color.parseColor("#FFFFFF"));
                
                partsRemaining += remainingRequired;
                
                containerUseActions.setVisibility(View.VISIBLE);
                btnUse1.setEnabled(true);
                btnUse5.setEnabled(stock >= 5 && remainingRequired >= 5);
                btnUseAll.setEnabled(true);
                btnUseCustom.setEnabled(true);
            }
            
            btnUse1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (executeAtomicConsumption(part, 1)) loadParts();
            loadImages();
                }
            });
            
            btnUse5.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (executeAtomicConsumption(part, 5)) loadParts();
            loadImages();
                }
            });
            
            btnUseAll.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    double consumeAmt = Math.min(stock, remainingRequired);
                    if (consumeAmt > 0 && executeAtomicConsumption(part, consumeAmt)) loadParts();
            loadImages();
                }
            });
            
            btnUseCustom.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showUsePartDialog(part, itemName, stock);
                }
            });
            
            partView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(ProjectEditActivity.this, ProjectPartEditActivity.class);
                    intent.putExtra("PROJECT_PART_ID", part.getId());
                    startActivity(intent);
                }
            });
            
            partView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    Intent intent = new Intent(ProjectEditActivity.this, InventoryEditActivity.class);
                    intent.putExtra("inventory_id", part.getInventoryId());
                    startActivity(intent);
                    return true;
                }
            });
            
            containerParts.addView(partView);
        }
        
        String summaryText = "Total Parts: " + totalParts + "\n" +
                             "Parts Fulfilled: " + partsFulfilled + "\n" +
                             "Parts Remaining: " + partsRemaining + "\n" +
                             "Parts With Insufficient Stock: " + partsInsufficient;
        txtProjectSummary.setText(summaryText);
    }
    
    private void showUsePartDialog(final ProjectPart part, final String itemName, final double stock) {
        double remainingRequired = part.getQuantityRequired() - part.getQuantityUsed();
        if (remainingRequired <= 0) {
            Toast.makeText(this, "Part requirement is already complete", Toast.LENGTH_SHORT).show();
            return;
        }
        if (stock <= 0) {
            Toast.makeText(this, "Insufficient stock", Toast.LENGTH_SHORT).show();
            return;
        }
        
        double defaultConsume = Math.min(remainingRequired, stock);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Consume Part");
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);
        
        TextView txtInfo = new TextView(this);
        txtInfo.setText("Item: " + itemName + "\n" +
                        "Current Stock: " + stock + "\n" +
                        "Required: " + part.getQuantityRequired() + "\n" +
                        "Already Used: " + part.getQuantityUsed() + "\n" +
                        "Remaining Required: " + remainingRequired + "\n");
        txtInfo.setPadding(0, 0, 0, 16);
        layout.addView(txtInfo);
        
        final EditText inputQty = new EditText(this);
        inputQty.setHint("Quantity to consume");
        inputQty.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputQty.setText(String.valueOf(defaultConsume));
        layout.addView(inputQty);
        
        builder.setView(layout);
        
        builder.setPositiveButton("Confirm", null); // Set later to prevent auto-close
        builder.setNegativeButton("Cancel", null);
        
        final AlertDialog dialog = builder.create();
        dialog.show();
        
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String qtyStr = inputQty.getText().toString().trim();
                if (qtyStr.isEmpty()) return;
                
                try {
                    int consumeQty = Integer.parseInt(qtyStr);
                    
                    if (consumeQty <= 0) {
                        Toast.makeText(ProjectEditActivity.this, "Enter a valid quantity", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (consumeQty > stock) {
                        Toast.makeText(ProjectEditActivity.this, "Insufficient stock", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (consumeQty > remainingRequired) {
                        Toast.makeText(ProjectEditActivity.this, "Cannot consume more than remaining requirement", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                    boolean success = executeAtomicConsumption(part, consumeQty);
                    
                    if (success) {
                        dialog.dismiss();
                        loadParts();
            loadImages();
                    } else {
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    }
                    
                } catch (NumberFormatException e) {
                    Toast.makeText(ProjectEditActivity.this, "Invalid quantity", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    
    private boolean executeAtomicConsumption(ProjectPart part, double consumeQty) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            // 1. Re-read current inventory quantity
            double currentStock = -1.0;
            Cursor invCursor = db.query("inventory", new String[]{"quantity"}, "id=?", new String[]{String.valueOf(part.getInventoryId())}, null, null, null);
            if (invCursor != null && invCursor.moveToFirst()) {
                currentStock = invCursor.getInt(0);
                invCursor.close();
            } else if (invCursor != null) {
                invCursor.close();
            }
            
            if (currentStock == -1) {
                Toast.makeText(this, "Inventory item not found", Toast.LENGTH_SHORT).show();
                return false;
            }
            
            // 2. Re-read project_parts
            int currentRequired = 0;
            int currentUsed = 0;
            Cursor partCursor = db.query("project_parts", new String[]{"quantityRequired", "quantityUsed"}, "id=?", new String[]{String.valueOf(part.getId())}, null, null, null);
            if (partCursor != null && partCursor.moveToFirst()) {
                currentRequired = partCursor.getInt(0);
                currentUsed = partCursor.getInt(1);
                partCursor.close();
            } else if (partCursor != null) {
                partCursor.close();
            } else {
                Toast.makeText(this, "Project part not found", Toast.LENGTH_SHORT).show();
                return false;
            }
            
            // 3. Calculate & 4. Validate again
            int remainingRequired = currentRequired - currentUsed;
            
            if (consumeQty > currentStock) {
                Toast.makeText(this, "Insufficient stock", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (consumeQty > remainingRequired) {
                Toast.makeText(this, "Cannot consume more than remaining requirement", Toast.LENGTH_SHORT).show();
                return false;
            }
            
            // 5. Update inventory
            ContentValues invValues = new ContentValues();
            invValues.put("quantity", currentStock - consumeQty);
            invValues.put("syncStatus", 0);
            invValues.put("updatedAt", System.currentTimeMillis());
            com.chida.benchmate.util.AuditHelper.populateUpdateFields(invValues, this);
            int invRows = db.update("inventory", invValues, "id=?", new String[]{String.valueOf(part.getInventoryId())});
            if (invRows == 0) return false;
            
            // 6. Update project_parts
            ContentValues partValues = new ContentValues();
            partValues.put("quantityUsed", currentUsed + consumeQty);
            partValues.put("updatedAt", System.currentTimeMillis());
            com.chida.benchmate.util.AuditHelper.populateUpdateFields(partValues, this);
            int partRows = db.update("project_parts", partValues, "id=?", new String[]{String.valueOf(part.getId())});
            if (partRows == 0) return false;
            
            // 7. Insert stock history
            String projectName = editProjectName.getText().toString().trim();
            if (projectName.isEmpty()) projectName = "Untitled Project";
            String reason = "Used in project: " + projectName;
            
            stockHistoryRepo.addHistory(db, part.getInventoryId(), -consumeQty, reason);
            
            // 8. Verify & commit
            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Toast.makeText(this, "Unable to consume part", Toast.LENGTH_SHORT).show();
            return false;
        } finally {
            db.endTransaction();
        }
    }

    private void saveProject() {
        String name = editProjectName.getText().toString().trim();
        if (name.isEmpty()) {
            name = "Untitled Project";
        }
        
        String status = "";
        if (spinProjectStatus.getSelectedItem() != null) {
            status = (String) spinProjectStatus.getSelectedItem();
        }
        
        String desc = editProjectDescription.getText().toString().trim();
        String notes = editProjectNotes.getText().toString().trim();
        
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("status", status);
            values.put("description", desc);
            values.put("notes", notes);
            values.put("updatedAt", System.currentTimeMillis());
            
            if (projectId == -1) {
                values.put("createdAt", System.currentTimeMillis());
                com.chida.benchmate.util.AuditHelper.populateCreateFields(values, ProjectEditActivity.this);
                long newId = db.insert("projects", null, values);
                if (newId != -1) {
                    projectId = newId;
                    Toast.makeText(this, "Project saved. You can now add parts.", Toast.LENGTH_SHORT).show();
                    // Show parts section now
                    lblPartsHeader.setVisibility(View.VISIBLE);
                    containerParts.setVisibility(View.VISIBLE);
                    btnAddPart.setVisibility(View.VISIBLE);
                    summaryDivider.setVisibility(View.VISIBLE);
                    lblSummaryHeader.setVisibility(View.VISIBLE);
                    txtProjectSummary.setVisibility(View.VISIBLE);
                    loadParts();
            loadImages();
                }
            } else {
                com.chida.benchmate.util.AuditHelper.populateUpdateFields(values, ProjectEditActivity.this);
                db.update("projects", values, "id = ?", new String[]{String.valueOf(projectId)});
                Toast.makeText(this, "Project updated.", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error saving project", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteProject() {
        List<ProjectPart> parts = partRepo.getPartsForProject(projectId);
        String message = "Delete this project?";
        if (!parts.isEmpty()) {
            message = "This project has assigned inventory parts. Delete this project?";
        }
        
        new AlertDialog.Builder(this)
            .setTitle("Delete Project")
            .setMessage(message)
            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    try {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.delete("project_parts", "projectId = ?", new String[]{String.valueOf(projectId)});
                        db.delete("projects", "id = ?", new String[]{String.valueOf(projectId)});
                        finish();
                    } catch (Exception e) {
                        Toast.makeText(ProjectEditActivity.this, "Error deleting project", Toast.LENGTH_SHORT).show();
                    }
                }
            })
            .setNegativeButton("No", null)
            .show();
    }
}
