package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.PurchaseOrderRepository;
import com.chida.benchmate.model.PurchaseOrder;
import com.chida.benchmate.model.PurchaseOrderItem;

import java.util.ArrayList;
import java.util.List;

public class PurchaseDetailActivity extends Activity {

    private long orderId;
    private PurchaseOrderRepository repository;
    private PurchaseOrder currentOrder;
    private List<PurchaseOrderItem> orderItems = new ArrayList<>();
    private PurchaseDetailAdapter adapter;

    private TextView txtHeaderPoNumber;
    private TextView txtHeaderStatus;
    private Button btnMarkOrdered;
    private Button btnCancelOrder;
    private LinearLayout layoutActionButtons;
    private ListView listPurchaseItems;
    private TextView txtEmptyDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase_detail);

        orderId = getIntent().getLongExtra("ORDER_ID", -1);
        if (orderId == -1) {
            Toast.makeText(this, "Invalid Purchase Order", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        repository = new PurchaseOrderRepository(this);

        txtHeaderPoNumber = (TextView) findViewById(R.id.txtHeaderPoNumber);
        txtHeaderStatus = (TextView) findViewById(R.id.txtHeaderStatus);
        btnMarkOrdered = (Button) findViewById(R.id.btnMarkOrdered);
        btnCancelOrder = (Button) findViewById(R.id.btnCancelOrder);
        layoutActionButtons = (LinearLayout) findViewById(R.id.layoutActionButtons);
        listPurchaseItems = (ListView) findViewById(R.id.listPurchaseItems);
        txtEmptyDetails = (TextView) findViewById(R.id.txtEmptyDetails);

        adapter = new PurchaseDetailAdapter();
        listPurchaseItems.setAdapter(adapter);
        
        listPurchaseItems.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);

        btnMarkOrdered.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (repository.updatePurchaseOrderStatus(orderId, "ORDERED")) {
                    Toast.makeText(PurchaseDetailActivity.this, "Marked as ORDERED", Toast.LENGTH_SHORT).show();
                    loadOrderDetails();
                } else {
                    Toast.makeText(PurchaseDetailActivity.this, "Failed to update status", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnCancelOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (repository.updatePurchaseOrderStatus(orderId, "CANCELLED")) {
                    Toast.makeText(PurchaseDetailActivity.this, "Order CANCELLED", Toast.LENGTH_SHORT).show();
                    loadOrderDetails();
                } else {
                    Toast.makeText(PurchaseDetailActivity.this, "Failed to cancel order", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrderDetails();
    }

    private void loadOrderDetails() {
        currentOrder = repository.getPurchaseOrder(orderId);
        if (currentOrder == null) {
            Toast.makeText(this, "Purchase order not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtHeaderPoNumber.setText("Purchase Order #" + currentOrder.id);
        txtHeaderStatus.setText(currentOrder.status);

        if ("PLANNED".equals(currentOrder.status)) {
            txtHeaderStatus.setTextColor(Color.parseColor("#757575"));
            layoutActionButtons.setVisibility(View.VISIBLE);
            btnMarkOrdered.setVisibility(View.VISIBLE);
            btnCancelOrder.setVisibility(View.VISIBLE);
        } else if ("ORDERED".equals(currentOrder.status)) {
            txtHeaderStatus.setTextColor(Color.parseColor("#1976D2"));
            layoutActionButtons.setVisibility(View.VISIBLE);
            btnMarkOrdered.setVisibility(View.GONE);
            btnCancelOrder.setVisibility(View.VISIBLE);
        } else if ("PARTIALLY_RECEIVED".equals(currentOrder.status)) {
            txtHeaderStatus.setTextColor(Color.parseColor("#F57C00"));
            layoutActionButtons.setVisibility(View.GONE);
        } else if ("RECEIVED".equals(currentOrder.status)) {
            txtHeaderStatus.setTextColor(Color.parseColor("#388E3C"));
            layoutActionButtons.setVisibility(View.GONE);
        } else if ("CANCELLED".equals(currentOrder.status)) {
            txtHeaderStatus.setTextColor(Color.parseColor("#D32F2F"));
            layoutActionButtons.setVisibility(View.GONE);
        }

        orderItems = repository.getPurchaseOrderItems(orderId);
        adapter.notifyDataSetChanged();

        if (orderItems.isEmpty()) {
            listPurchaseItems.setVisibility(View.GONE);
            txtEmptyDetails.setVisibility(View.VISIBLE);
        } else {
            listPurchaseItems.setVisibility(View.VISIBLE);
            txtEmptyDetails.setVisibility(View.GONE);
        }
    }

    private void showReceiveDialog(final PurchaseOrderItem item) {
        final double remaining = item.quantityOrdered - item.quantityReceived;
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Receive: " + item.inventoryName);
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);
        
        TextView txtInfo = new TextView(this);
        txtInfo.setText("Ordered: " + item.quantityOrdered + "\nReceived: " + item.quantityReceived + "\nRemaining: " + remaining);
        txtInfo.setPadding(0, 0, 0, 20);
        layout.addView(txtInfo);

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Quantity to receive");
        layout.addView(input);

        builder.setView(layout);

        builder.setPositiveButton("Receive", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String valStr = input.getText().toString();
                if (valStr.isEmpty()) return;
                try {
                    int qty = Integer.parseInt(valStr);
                    if (qty <= 0) {
                        Toast.makeText(PurchaseDetailActivity.this, "Quantity must be > 0", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (qty > remaining) {
                        Toast.makeText(PurchaseDetailActivity.this, "Cannot receive more than ordered (" + remaining + " max)", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    boolean success = repository.receivePurchaseOrderItem(orderId, item.inventoryId, qty);
                    if (success) {
                        Toast.makeText(PurchaseDetailActivity.this, "Received " + qty + " units", Toast.LENGTH_SHORT).show();
                        loadOrderDetails();
                    } else {
                        Toast.makeText(PurchaseDetailActivity.this, "Failed to receive", Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(PurchaseDetailActivity.this, "Invalid quantity", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }

    private class PurchaseDetailAdapter extends BaseAdapter {
        @Override
        public int getCount() { return orderItems.size(); }
        @Override
        public Object getItem(int position) { return orderItems.get(position); }
        @Override
        public long getItemId(int position) { return orderItems.get(position).id; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(PurchaseDetailActivity.this).inflate(R.layout.item_purchase_detail, parent, false);
            }

            final PurchaseOrderItem item = orderItems.get(position);

            TextView txtItemName = (TextView) convertView.findViewById(R.id.txtItemName);
            TextView txtCategoryLocation = (TextView) convertView.findViewById(R.id.txtCategoryLocation);
            TextView txtStockMinMoq = (TextView) convertView.findViewById(R.id.txtStockMinMoq);
            TextView txtSuggested = (TextView) convertView.findViewById(R.id.txtSuggested);
            TextView txtOrdered = (TextView) convertView.findViewById(R.id.txtOrdered);
            TextView txtReceived = (TextView) convertView.findViewById(R.id.txtReceived);
            TextView txtRemaining = (TextView) convertView.findViewById(R.id.txtRemaining);
            Button btnReceive = (Button) convertView.findViewById(R.id.btnReceive);

            txtItemName.setText(item.inventoryName != null ? item.inventoryName : "Unknown Item");
            
            String cat = (item.inventoryCategory != null && !item.inventoryCategory.isEmpty()) ? item.inventoryCategory : "Uncategorized";
            String loc = (item.inventoryLocation != null && !item.inventoryLocation.isEmpty()) ? item.inventoryLocation : "No Location";
            txtCategoryLocation.setText("Category: " + cat + " | Location: " + loc);
            
            txtStockMinMoq.setText(String.format("Current Stock: %d | Minimum Stock: %d | Minimum Order Quantity: %d", item.currentStock, item.minimumStockQuantity, item.moq));

            txtSuggested.setText("Suggested Order: " + item.quantitySuggested);
            txtOrdered.setText("Ordered: " + item.quantityOrdered);
            txtReceived.setText("Received: " + item.quantityReceived);
            
            double remaining = item.quantityOrdered - item.quantityReceived;
            txtRemaining.setText("Remaining: " + remaining);
            if (remaining == 0) {
                txtRemaining.setTextColor(Color.parseColor("#388E3C")); // Green if completely received
            } else {
                txtRemaining.setTextColor(Color.parseColor("#D32F2F")); // Red if remaining
            }

            if (currentOrder != null && ("ORDERED".equals(currentOrder.status) || "PARTIALLY_RECEIVED".equals(currentOrder.status))) {
                if (remaining > 0) {
                    btnReceive.setVisibility(View.VISIBLE);
                    btnReceive.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showReceiveDialog(item);
                        }
                    });
                } else {
                    btnReceive.setVisibility(View.GONE);
                }
            } else {
                btnReceive.setVisibility(View.GONE);
            }

            return convertView;
        }
    }
}
