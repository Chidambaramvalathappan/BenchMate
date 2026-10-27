package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.InventoryRepository;
import com.chida.benchmate.db.PurchaseOrderRepository;
import com.chida.benchmate.model.InventoryItem;
import com.chida.benchmate.model.PurchaseOrderItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ReorderActivity extends Activity {

    private ListView listReorder;
    private TextView txtAttentionSummary;
    private TextView txtTotalUnits;
    private TextView txtEmptyReorder;
    private LinearLayout layoutSelection;
    private Button btnSelectAll;
    private Button btnClearAll;
    private Button btnCreatePurchaseList;

    private InventoryRepository repository;
    private PurchaseOrderRepository purchaseOrderRepository;
    private ReorderAdapter adapter;
    private List<ReorderItem> reorderItems = new ArrayList<>();

    private static class ReorderItem {
        InventoryItem item;
        double suggestedOrder;
        double finalOrder;
        boolean selected;
        String reason;
        int reasonPriority; // 1 = OUT OF STOCK, 2 = BELOW MINIMUM, 3 = MOQ NOT SET

        ReorderItem(InventoryItem item, double suggestedOrder, String reason, int reasonPriority) {
            this.item = item;
            this.suggestedOrder = suggestedOrder;
            this.finalOrder = suggestedOrder;
            this.selected = true; // Pre-select all
            this.reason = reason;
            this.reasonPriority = reasonPriority;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reorder);

        listReorder = (ListView) findViewById(R.id.listReorder);
        txtAttentionSummary = (TextView) findViewById(R.id.txtAttentionSummary);
        txtTotalUnits = (TextView) findViewById(R.id.txtTotalUnits);
        txtEmptyReorder = (TextView) findViewById(R.id.txtEmptyReorder);
        txtEmptyReorder.setText("All stock levels are healthy.");
        layoutSelection = (LinearLayout) findViewById(R.id.layoutSelection);
        btnSelectAll = (Button) findViewById(R.id.btnSelectAll);
        btnClearAll = (Button) findViewById(R.id.btnClearAll);
        btnCreatePurchaseList = (Button) findViewById(R.id.btnCreatePurchaseList);

        repository = new InventoryRepository(this);
        purchaseOrderRepository = new PurchaseOrderRepository(this);

        adapter = new ReorderAdapter();
        listReorder.setAdapter(adapter);
        
        listReorder.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);

        listReorder.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // If they click the row, we could toggle checkbox, or open edit.
                // The user requested: "Clicking an item should open InventoryEditActivity" in Phase 10.
                ReorderItem ri = reorderItems.get(position);
                Intent intent = new Intent(ReorderActivity.this, InventoryEditActivity.class);
                intent.putExtra("ITEM_ID", ri.item.id);
                startActivity(intent);
            }
        });

        btnSelectAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                for (ReorderItem ri : reorderItems) ri.selected = true;
                adapter.notifyDataSetChanged();
            }
        });

        btnClearAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                for (ReorderItem ri : reorderItems) ri.selected = false;
                adapter.notifyDataSetChanged();
            }
        });

        btnCreatePurchaseList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createPurchaseList();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReorderPlan();
    }

    private void loadReorderPlan() {
        reorderItems.clear();
        try {
            List<InventoryItem> allItems = repository.getAllItems();
            int totalSuggested = 0;
            
            for (InventoryItem item : allItems) {
                double stock = item.quantity;
                double minStock = item.minimumStockQuantity;
                double moq = item.moq;
                
                double suggestedOrder = 0.0;
                String reason = "";
                int priority = 0;
                
                double shortage = minStock - stock;
                
                if (shortage > 0) {
                    if (moq > 0) {
                        suggestedOrder = Math.ceil(shortage / moq) * moq;
                        if (stock <= 0 && suggestedOrder == 0) {
                            suggestedOrder = moq;
                        }
                    } else {
                        suggestedOrder = shortage;
                    }
                } else if (stock <= 0 && moq > 0) {
                    suggestedOrder = moq;
                }
                
                if (suggestedOrder > 0) {
                    if (stock <= 0) {
                        reason = "OUT OF STOCK";
                        priority = 1;
                    } else if (stock < minStock) {
                        reason = "BELOW MINIMUM";
                        priority = 2;
                    } else if (moq == 0) {
                        reason = "MOQ NOT SET";
                        priority = 3;
                    } else {
                        reason = "REORDER REQUIRED";
                        priority = 4;
                    }
                    reorderItems.add(new ReorderItem(item, suggestedOrder, reason, priority));
                    totalSuggested += suggestedOrder;
                }
            }

            Collections.sort(reorderItems, new Comparator<ReorderItem>() {
                @Override
                public int compare(ReorderItem o1, ReorderItem o2) {
                    if (o1.reasonPriority != o2.reasonPriority) {
                        return Integer.compare(o1.reasonPriority, o2.reasonPriority);
                    }
                    String name1 = o1.item.name != null ? o1.item.name : "";
                    String name2 = o2.item.name != null ? o2.item.name : "";
                    return name1.compareToIgnoreCase(name2);
                }
            });

            adapter.notifyDataSetChanged();
            
            if (reorderItems.isEmpty()) {
                listReorder.setVisibility(View.GONE);
                layoutSelection.setVisibility(View.GONE);
                btnCreatePurchaseList.setVisibility(View.GONE);
                txtAttentionSummary.setVisibility(View.GONE);
                txtTotalUnits.setVisibility(View.GONE);
                txtEmptyReorder.setVisibility(View.VISIBLE);
            } else {
                listReorder.setVisibility(View.VISIBLE);
                layoutSelection.setVisibility(View.VISIBLE);
                btnCreatePurchaseList.setVisibility(View.VISIBLE);
                txtEmptyReorder.setVisibility(View.GONE);
                txtAttentionSummary.setVisibility(View.VISIBLE);
                txtAttentionSummary.setText("⚠️ " + reorderItems.size() + " items need attention");
                txtTotalUnits.setVisibility(View.VISIBLE);
                txtTotalUnits.setText("Total suggested units: " + totalSuggested);
            }
            
        } catch (Exception e) {
            Toast.makeText(this, "Unable to calculate reorder plan", Toast.LENGTH_SHORT).show();
        }
    }

    private void createPurchaseList() {
        List<PurchaseOrderItem> itemsToOrder = new ArrayList<>();
        for (ReorderItem ri : reorderItems) {
            if (ri.selected) {
                if (ri.finalOrder <= 0) {
                    Toast.makeText(this, "Quantity must be greater than 0 for " + ri.item.name, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (ri.item.moq > 0 && ri.finalOrder % ri.item.moq != 0) {
                    Toast.makeText(this, "Quantity must be a multiple of MOQ (" + ri.item.moq + ") for " + ri.item.name, Toast.LENGTH_LONG).show();
                    return;
                }
                PurchaseOrderItem poi = new PurchaseOrderItem();
                poi.inventoryId = ri.item.id;
                poi.quantitySuggested = ri.suggestedOrder;
                poi.quantityOrdered = ri.finalOrder;
                itemsToOrder.add(poi);
            }
        }

        if (itemsToOrder.isEmpty()) {
            Toast.makeText(this, "No items selected to purchase.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = purchaseOrderRepository.createPurchaseOrder(itemsToOrder);
        if (success) {
            Toast.makeText(this, "Purchase List Created", Toast.LENGTH_SHORT).show();
            // Could navigate to PurchaseOrdersActivity, or just finish
            finish();
            Intent intent = new Intent(this, PurchaseOrdersActivity.class);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Failed to create Purchase List", Toast.LENGTH_SHORT).show();
        }
    }

    private class ReorderAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return reorderItems.size();
        }

        @Override
        public Object getItem(int position) {
            return reorderItems.get(position);
        }

        @Override
        public long getItemId(int position) {
            return reorderItems.get(position).item.id;
        }

        @Override
        public View getView(final int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(ReorderActivity.this).inflate(R.layout.item_reorder, parent, false);
            }

            final ReorderItem ri = reorderItems.get(position);
            InventoryItem item = ri.item;

            CheckBox chkSelect = (CheckBox) convertView.findViewById(R.id.chkSelect);
            TextView txtItemName = (TextView) convertView.findViewById(R.id.txtItemName);
            TextView txtReason = (TextView) convertView.findViewById(R.id.txtReason);
            TextView txtCurrentStock = (TextView) convertView.findViewById(R.id.txtCurrentStock);
            TextView txtMinStock = (TextView) convertView.findViewById(R.id.txtMinStock);
            TextView txtMoq = (TextView) convertView.findViewById(R.id.txtMoq);
            final EditText editSuggestedOrder = (EditText) convertView.findViewById(R.id.editSuggestedOrder);

            chkSelect.setOnCheckedChangeListener(null);
            chkSelect.setChecked(ri.selected);
            chkSelect.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    ri.selected = isChecked;
                }
            });

            txtItemName.setText(item.name != null ? item.name : "Unknown Item");
            txtReason.setText(ri.reason);
            
            if (ri.reasonPriority == 1) { // OUT OF STOCK
                txtReason.setTextColor(Color.parseColor("#D32F2F")); // Red
            } else if (ri.reasonPriority == 2) { // BELOW MINIMUM
                txtReason.setTextColor(Color.parseColor("#F57C00")); // Orange
            } else if (ri.reasonPriority == 3) { // MOQ NOT SET
                txtReason.setTextColor(Color.parseColor("#757575")); // Gray
            }
            
            txtCurrentStock.setText("Current Stock: " + item.quantity);
            txtMinStock.setText("Minimum Stock: " + item.minimumStockQuantity);
            txtMoq.setText(item.moq > 0 ? "Minimum Order Quantity: " + item.moq : "Minimum Order Quantity: MOQ NOT SET");

            editSuggestedOrder.setText(String.valueOf(ri.finalOrder));
            
            // Remove previous text watchers to avoid memory leaks/unwanted triggers when recycling views
            // A simple approach is to use setTag and getTag if we wanted to be perfectly clean,
            // but anonymous inner class here is fine if we re-bind it every time (the old one gets orphaned).
            // Better to use an OnFocusChangeListener to grab the value, or addTextChangedListener that checks if view is focused.
            
            editSuggestedOrder.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (!hasFocus) {
                        try {
                            String val = editSuggestedOrder.getText().toString();
                            int parsed = Integer.parseInt(val);
                            ri.finalOrder = parsed;
                        } catch (NumberFormatException e) {
                            ri.finalOrder = 0;
                            editSuggestedOrder.setText("0");
                        }
                    }
                }
            });

            return convertView;
        }
    }
}
