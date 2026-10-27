package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.DatabaseHelper;
import com.chida.benchmate.db.ProjectPartRepository;
import com.chida.benchmate.model.ProjectPart;

import java.util.ArrayList;
import java.util.List;

public class ProjectPartEditActivity extends Activity {

    private TextView txtTitle;
    private TextView txtProjectName;
    private Button btnSelectInventoryItem;
    private EditText editQuantityRequired;
    private EditText editQuantityUsed;
    private EditText editNote;
    private Button btnDelete;
    
    private DatabaseHelper dbHelper;
    private ProjectPartRepository partRepo;
    
    private long projectId = -1;
    private long projectPartId = -1;
    private ProjectPart currentPart = null;
    private long selectedInventoryId = -1;
    
    private TextView txtSelectedItemInfo;
    
    private com.chida.benchmate.db.InventoryRepository inventoryRepo;
    private List<com.chida.benchmate.model.InventoryItem> allInventoryItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_part_edit);
        
        txtTitle = (TextView) findViewById(R.id.txtTitle);
        txtProjectName = (TextView) findViewById(R.id.txtProjectName);
        btnSelectInventoryItem = (Button) findViewById(R.id.btnSelectInventoryItem);
        editQuantityRequired = (EditText) findViewById(R.id.editQuantityRequired);
        editQuantityUsed = (EditText) findViewById(R.id.editQuantityUsed);
        editNote = (EditText) findViewById(R.id.editNote);
        
        Button btnSave = (Button) findViewById(R.id.btnSave);
        Button btnCancel = (Button) findViewById(R.id.btnCancel);
        btnDelete = (Button) findViewById(R.id.btnDelete);
        
        dbHelper = new DatabaseHelper(this);
        partRepo = new ProjectPartRepository(this);
        inventoryRepo = new com.chida.benchmate.db.InventoryRepository(this);
        
        txtSelectedItemInfo = (TextView) findViewById(R.id.txtSelectedItemInfo);
        
        btnSelectInventoryItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showItemSelectionDialog();
            }
        });
        
        loadInventoryItems();
        
        if (getIntent().hasExtra("PROJECT_PART_ID")) {
            projectPartId = getIntent().getLongExtra("PROJECT_PART_ID", -1);
            txtTitle.setText("Edit Project Part");
            btnSelectInventoryItem.setEnabled(false); // Can't change inventory item once added
            loadPartData();
        } else if (getIntent().hasExtra("PROJECT_ID")) {
            projectId = getIntent().getLongExtra("PROJECT_ID", -1);
            txtTitle.setText("Add Project Part");
            btnDelete.setVisibility(View.GONE);
        } else {
            Toast.makeText(this, "Invalid request", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        if (allInventoryItems.isEmpty()) {
            Toast.makeText(this, "No inventory items available. Add an item to Inventory first.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        loadProjectName();

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savePart();
            }
        });
        
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deletePart();
            }
        });
        
    }
    
    private void loadProjectName() {
        if (projectId == -1) return;
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query("projects", new String[]{"name"}, "id=?", new String[]{String.valueOf(projectId)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                txtProjectName.setText("Project: " + cursor.getString(0));
                txtProjectName.setVisibility(View.VISIBLE);
            } else {
                txtProjectName.setVisibility(View.GONE);
            }
            if (cursor != null) cursor.close();
        } catch (Exception e) {
            txtProjectName.setVisibility(View.GONE);
        }
    }
    
    private void loadInventoryItems() {
        allInventoryItems.clear();
        try {
            List<com.chida.benchmate.model.InventoryItem> items = inventoryRepo.getAllItems();
            if (items != null) {
                allInventoryItems.addAll(items);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading inventory", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showItemSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Inventory Item");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);

        final EditText editSearch = new EditText(this);
        editSearch.setHint("Search name, barcode, location...");
        editSearch.setSingleLine(true);
        layout.addView(editSearch);

        final ListView listView = new ListView(this);
        final InventorySelectionAdapter adapter = new InventorySelectionAdapter(allInventoryItems);
        listView.setAdapter(adapter);
        
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        params.setMargins(0, 16, 0, 0);
        listView.setLayoutParams(params);
        layout.addView(listView);

        builder.setView(layout);
        builder.setNegativeButton("Cancel", null);
        
        final AlertDialog dialog = builder.create();

        editSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        listView.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                com.chida.benchmate.model.InventoryItem item = (com.chida.benchmate.model.InventoryItem) adapter.getItem(position);
                selectedInventoryId = item.id;
                String info = item.name + "\n" +
                              "Category: " + (item.category != null ? item.category : "N/A") + "\n" +
                              "Location: " + (item.location != null ? item.location : "N/A") + "\n" +
                              "Current Stock: " + item.quantity + "\n" +
                              "Minimum Stock: " + item.minimumStockQuantity + " | Minimum Order Quantity: " + item.moq;
                txtSelectedItemInfo.setText(info);
                dialog.dismiss();
            }
        });

        dialog.show();
    }
    
    private class InventorySelectionAdapter extends BaseAdapter {
        private List<com.chida.benchmate.model.InventoryItem> original;
        private List<com.chida.benchmate.model.InventoryItem> filtered;

        public InventorySelectionAdapter(List<com.chida.benchmate.model.InventoryItem> items) {
            this.original = items;
            this.filtered = new ArrayList<>(items);
        }

        public void filter(String query) {
            filtered.clear();
            if (query == null || query.trim().isEmpty()) {
                filtered.addAll(original);
            } else {
                String q = query.toLowerCase();
                for (com.chida.benchmate.model.InventoryItem item : original) {
                    boolean match = (item.name != null && item.name.toLowerCase().contains(q)) ||
                                    (item.barcode != null && item.barcode.toLowerCase().contains(q)) ||
                                    (item.location != null && item.location.toLowerCase().contains(q)) ||
                                    (item.category != null && item.category.toLowerCase().contains(q));
                    if (match) {
                        filtered.add(item);
                    }
                }
            }
            notifyDataSetChanged();
        }

        @Override
        public int getCount() { return filtered.size(); }
        @Override
        public Object getItem(int position) { return filtered.get(position); }
        @Override
        public long getItemId(int position) { return filtered.get(position).id; }

        @Override
        public View getView(int position, View convertView, android.view.ViewGroup parent) {
            if (convertView == null) {
                LinearLayout ll = new LinearLayout(ProjectPartEditActivity.this);
                ll.setOrientation(LinearLayout.VERTICAL);
                ll.setPadding(16, 16, 16, 16);
                
                TextView t1 = new TextView(ProjectPartEditActivity.this);
                t1.setId(android.R.id.text1);
                t1.setTextSize(16);
                t1.setTypeface(null, android.graphics.Typeface.BOLD);
                ll.addView(t1);
                
                TextView t2 = new TextView(ProjectPartEditActivity.this);
                t2.setId(android.R.id.text2);
                t2.setTextSize(14);
                t2.setTextColor(0xFF666666);
                ll.addView(t2);
                
                convertView = ll;
            }

            com.chida.benchmate.model.InventoryItem item = filtered.get(position);
            TextView t1 = (TextView) convertView.findViewById(android.R.id.text1);
            TextView t2 = (TextView) convertView.findViewById(android.R.id.text2);

            t1.setText(item.name != null ? item.name : "Unknown");
            String loc = item.location != null && !item.location.isEmpty() ? item.location : "No Location";
            t2.setText("Stock: " + item.quantity + " | " + loc);

            return convertView;
        }
    }
    
    private void loadPartData() {
        currentPart = partRepo.getProjectPart(projectPartId);
        if (currentPart == null) {
            Toast.makeText(this, "Error loading part", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        projectId = currentPart.getProjectId();
        editQuantityRequired.setText(String.valueOf(currentPart.getQuantityRequired()));
        editQuantityUsed.setText(String.valueOf(currentPart.getQuantityUsed()));
        editNote.setText(currentPart.getNotes());
        
        // Find inventory item to display info
        selectedInventoryId = currentPart.getInventoryId();
        
        for (com.chida.benchmate.model.InventoryItem item : allInventoryItems) {
            if (item.id == selectedInventoryId) {
                String info = item.name + "\n" +
                              "Category: " + (item.category != null ? item.category : "N/A") + "\n" +
                              "Location: " + (item.location != null ? item.location : "N/A") + "\n" +
                              "Current Stock: " + item.quantity + "\n" +
                              "Minimum Stock: " + item.minimumStockQuantity + " | Minimum Order Quantity: " + item.moq;
                txtSelectedItemInfo.setText(info);
                break;
            }
        }
    }
    
    private void savePart() {
        try {
            int req = Integer.parseInt(editQuantityRequired.getText().toString().trim());
            int used = Integer.parseInt(editQuantityUsed.getText().toString().trim());
            
            if (req < 1) {
                Toast.makeText(this, "Quantity Required must be at least 1", Toast.LENGTH_SHORT).show();
                return;
            }
            if (used < 0) {
                Toast.makeText(this, "Quantity Used cannot be negative", Toast.LENGTH_SHORT).show();
                return;
            }
            
            String note = editNote.getText().toString().trim();
            
            if (projectPartId == -1) {
                // Add new
                if (selectedInventoryId == -1) {
                    Toast.makeText(this, "Please select an inventory item", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                long invId = selectedInventoryId;
                
                // Prevent duplicate assignment before DB insert
                List<ProjectPart> existingParts = partRepo.getPartsForProject(projectId);
                for (ProjectPart p : existingParts) {
                    if (p.getInventoryId() == invId) {
                        Toast.makeText(this, "This item is already added to the project", Toast.LENGTH_LONG).show();
                        return;
                    }
                }
                
                ProjectPart newPart = new ProjectPart();
                newPart.setProjectId(projectId);
                newPart.setInventoryId(invId);
                newPart.setQuantityRequired(req);
                newPart.setQuantityUsed(used);
                newPart.setNotes(note);
                
                long result = partRepo.addProjectPart(newPart);
                if (result == -1) {
                    // Check if duplicate or invalid
                    Toast.makeText(this, "Failed to add part. It may already exist in this project.", Toast.LENGTH_LONG).show();
                } else {
                    finish();
                }
            } else {
                // Edit existing
                currentPart.setQuantityRequired(req);
                currentPart.setQuantityUsed(used);
                currentPart.setNotes(note);
                
                boolean success = partRepo.updateProjectPart(currentPart);
                if (!success) {
                    Toast.makeText(this, "Failed to update part", Toast.LENGTH_SHORT).show();
                } else {
                    finish();
                }
            }
            
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void deletePart() {
        new AlertDialog.Builder(this)
            .setTitle("Remove Part")
            .setMessage("Remove this part from the project? The inventory item itself will not be deleted.")
            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    boolean success = partRepo.deleteProjectPart(projectPartId);
                    if (success) {
                        finish();
                    } else {
                        Toast.makeText(ProjectPartEditActivity.this, "Error removing part", Toast.LENGTH_SHORT).show();
                    }
                }
            })
            .setNegativeButton("No", null)
            .show();
    }
}
