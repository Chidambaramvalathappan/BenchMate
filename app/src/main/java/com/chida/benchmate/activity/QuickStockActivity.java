package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.InventoryRepository;
import com.chida.benchmate.model.InventoryItem;

import java.util.ArrayList;
import java.util.List;

public class QuickStockActivity extends Activity {

    private InventoryRepository repository;
    private List<InventoryItem> allItems = new ArrayList<>();
    
    private Button btnSelectItem;
    private LinearLayout containerItemDetails;
    private TextView txtItemName;
    private TextView txtItemLocation;
    private TextView txtCurrentStock;
    private TextView txtStockLimits;

    private InventoryItem selectedItem = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quick_stock);

        repository = new InventoryRepository(this);

        btnSelectItem = (Button) findViewById(R.id.btnSelectItem);
        containerItemDetails = (LinearLayout) findViewById(R.id.containerItemDetails);
        txtItemName = (TextView) findViewById(R.id.txtItemName);
        txtItemLocation = (TextView) findViewById(R.id.txtItemLocation);
        txtCurrentStock = (TextView) findViewById(R.id.txtCurrentStock);
        txtStockLimits = (TextView) findViewById(R.id.txtStockLimits);

        btnSelectItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showItemSelectionDialog();
            }
        });

        // Buttons will be setup dynamically based on selected item unit

        Button btnAdjust = (Button) findViewById(R.id.btnAdjust);
        btnAdjust.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedItem == null) return;
                
                AlertDialog.Builder builder = new AlertDialog.Builder(QuickStockActivity.this);
                builder.setTitle("Adjust Stock");
                builder.setMessage("Enter the exact stock change (+ or -):");
                
                final EditText input = new EditText(QuickStockActivity.this);
                input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
                builder.setView(input);

                builder.setPositiveButton("Adjust", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            double change = Double.parseDouble(input.getText().toString().trim());
                            performAdjustment(change);
                        } catch (NumberFormatException e) {
                            Toast.makeText(QuickStockActivity.this, "Invalid quantity", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                builder.setNegativeButton("Cancel", null);
                builder.show();
            }
        });

        loadInventory();
    }

    private void loadInventory() {
        allItems.clear();
        List<InventoryItem> items = repository.getAllItems();
        if (items != null) {
            allItems.addAll(items);
        }
    }

    private void setupAdjustmentButton(int buttonId, final double change) {
        Button btn = (Button) findViewById(buttonId);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performAdjustment(change);
            }
        });
    }

    private void performAdjustment(double change) {
        if (selectedItem == null) return;
        
        String reason = change > 0 ? "Quick Stock Add" : "Quick Stock Remove";
        boolean success = repository.adjustStock(selectedItem.id, change, reason);
        if (success) {
            // Re-fetch to get accurate display
            InventoryItem updated = repository.getItem(selectedItem.id);
            if (updated != null) {
                selectedItem = updated;
                updateItemDisplay();
            }
        } else {
            Toast.makeText(this, "Error adjusting stock or insufficient quantity", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateItemDisplay() {
        if (selectedItem == null) {
            containerItemDetails.setVisibility(View.GONE);
            return;
        }

        containerItemDetails.setVisibility(View.VISIBLE);
        txtItemName.setText(selectedItem.name != null ? selectedItem.name : "Unknown Item");
        
        String loc = selectedItem.location != null && !selectedItem.location.isEmpty() ? selectedItem.location : "No Location";
        txtItemLocation.setText("Location: " + loc);
        
        // Fetch Unit to configure buttons and display
        com.chida.benchmate.db.UnitRepository unitRepo = new com.chida.benchmate.db.UnitRepository(this);
        String unitName = "pcs";
        if (selectedItem.unitId != null) {
            com.chida.benchmate.model.Unit u = unitRepo.getUnit(selectedItem.unitId);
            if (u != null) unitName = u.name.toLowerCase();
        }
        
        configureAdjustmentButtons(unitName);
        
        txtCurrentStock.setText(com.chida.benchmate.util.FormatHelper.formatQuantity(selectedItem.quantity));
        txtStockLimits.setText("Minimum Stock: " + com.chida.benchmate.util.FormatHelper.formatQuantity(selectedItem.minimumStockQuantity) + " | MOQ: " + com.chida.benchmate.util.FormatHelper.formatQuantity(selectedItem.moq));
    }
    
    private void configureAdjustmentButtons(String unitName) {
        Button btnPlus1 = (Button) findViewById(R.id.btnPlus1);
        Button btnPlus5 = (Button) findViewById(R.id.btnPlus5);
        Button btnPlus10 = (Button) findViewById(R.id.btnPlus10);
        Button btnMinus1 = (Button) findViewById(R.id.btnMinus1);
        Button btnMinus5 = (Button) findViewById(R.id.btnMinus5);
        Button btnMinus10 = (Button) findViewById(R.id.btnMinus10);

        if (unitName.equals("m") || unitName.equals("kg") || unitName.equals("l")) {
            btnPlus1.setText("+0.1");
            btnPlus5.setText("+0.5");
            btnPlus10.setText("+1.0");
            btnMinus1.setText("-0.1");
            btnMinus5.setText("-0.5");
            btnMinus10.setText("-1.0");
            
            setupAdjustmentButton(R.id.btnPlus1, 0.1);
            setupAdjustmentButton(R.id.btnPlus5, 0.5);
            setupAdjustmentButton(R.id.btnPlus10, 1.0);
            setupAdjustmentButton(R.id.btnMinus1, -0.1);
            setupAdjustmentButton(R.id.btnMinus5, -0.5);
            setupAdjustmentButton(R.id.btnMinus10, -1.0);
        } else {
            btnPlus1.setText("+1");
            btnPlus5.setText("+5");
            btnPlus10.setText("+10");
            btnMinus1.setText("-1");
            btnMinus5.setText("-5");
            btnMinus10.setText("-10");
            
            setupAdjustmentButton(R.id.btnPlus1, 1.0);
            setupAdjustmentButton(R.id.btnPlus5, 5.0);
            setupAdjustmentButton(R.id.btnPlus10, 10.0);
            setupAdjustmentButton(R.id.btnMinus1, -1.0);
            setupAdjustmentButton(R.id.btnMinus5, -5.0);
            setupAdjustmentButton(R.id.btnMinus10, -10.0);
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
        final InventorySelectionAdapter adapter = new InventorySelectionAdapter(allItems);
        listView.setAdapter(adapter);
        
        // Give ListView layout weight so it scrolls within dialog nicely
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        params.setMargins(0, 16, 0, 0);
        listView.setLayoutParams(params);
        layout.addView(listView);

        builder.setView(layout);
        builder.setNegativeButton("Cancel", null);
        
        final AlertDialog dialog = builder.create();

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selectedItem = (InventoryItem) adapter.getItem(position);
                updateItemDisplay();
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private class InventorySelectionAdapter extends BaseAdapter {
        private List<InventoryItem> original;
        private List<InventoryItem> filtered;

        public InventorySelectionAdapter(List<InventoryItem> items) {
            this.original = items;
            this.filtered = new ArrayList<>(items);
        }

        public void filter(String query) {
            filtered.clear();
            if (query == null || query.trim().isEmpty()) {
                filtered.addAll(original);
            } else {
                String q = query.toLowerCase();
                for (InventoryItem item : original) {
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
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                // simple custom layout on the fly for API 19 safely
                LinearLayout ll = new LinearLayout(QuickStockActivity.this);
                ll.setOrientation(LinearLayout.VERTICAL);
                ll.setPadding(16, 16, 16, 16);
                
                TextView t1 = new TextView(QuickStockActivity.this);
                t1.setId(android.R.id.text1);
                t1.setTextSize(16);
                t1.setTypeface(null, android.graphics.Typeface.BOLD);
                ll.addView(t1);
                
                TextView t2 = new TextView(QuickStockActivity.this);
                t2.setId(android.R.id.text2);
                t2.setTextSize(14);
                t2.setTextColor(0xFF666666);
                ll.addView(t2);
                
                convertView = ll;
            }

            InventoryItem item = filtered.get(position);
            TextView t1 = (TextView) convertView.findViewById(android.R.id.text1);
            TextView t2 = (TextView) convertView.findViewById(android.R.id.text2);

            t1.setText(item.name != null ? item.name : "Unknown");
            String loc = item.location != null && !item.location.isEmpty() ? item.location : "No Location";
            t2.setText("Stock: " + item.quantity + " | " + loc);

            return convertView;
        }
    }
}
