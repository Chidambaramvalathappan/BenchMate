package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.PurchaseOrderRepository;
import com.chida.benchmate.model.PurchaseOrder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PurchaseOrdersActivity extends Activity {

    private ListView listPurchaseOrders;
    private TextView txtEmptyPurchaseOrders;
    private PurchaseOrderRepository repository;
    private PurchaseOrdersAdapter adapter;
    private List<PurchaseOrder> purchaseOrders = new ArrayList<>();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase_orders);

        listPurchaseOrders = (ListView) findViewById(R.id.listPurchaseOrders);
        txtEmptyPurchaseOrders = (TextView) findViewById(R.id.txtEmptyPurchaseOrders);
        txtEmptyPurchaseOrders.setText("No purchase orders yet.");
        listPurchaseOrders.setEmptyView(txtEmptyPurchaseOrders);
        repository = new PurchaseOrderRepository(this);

        adapter = new PurchaseOrdersAdapter();
        listPurchaseOrders.setAdapter(adapter);

        listPurchaseOrders.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                PurchaseOrder po = purchaseOrders.get(position);
                Intent intent = new Intent(PurchaseOrdersActivity.this, PurchaseDetailActivity.class);
                intent.putExtra("ORDER_ID", po.id);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        try {
            purchaseOrders = repository.getAllPurchaseOrders();
            adapter.notifyDataSetChanged();
            
            if (purchaseOrders.isEmpty()) {
                // handled by setEmptyView automatically
            }
        } catch (Exception e) {
            Toast.makeText(this, "Failed to load purchase orders", Toast.LENGTH_SHORT).show();
        }
    }

    private class PurchaseOrdersAdapter extends BaseAdapter {
        @Override
        public int getCount() { return purchaseOrders.size(); }
        @Override
        public Object getItem(int position) { return purchaseOrders.get(position); }
        @Override
        public long getItemId(int position) { return purchaseOrders.get(position).id; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(PurchaseOrdersActivity.this).inflate(R.layout.item_purchase_order, parent, false);
            }

            PurchaseOrder po = purchaseOrders.get(position);

            TextView txtPoNumber = (TextView) convertView.findViewById(R.id.txtPoNumber);
            TextView txtStatus = (TextView) convertView.findViewById(R.id.txtStatus);
            TextView txtDate = (TextView) convertView.findViewById(R.id.txtDate);
            TextView txtItemCount = (TextView) convertView.findViewById(R.id.txtItemCount);
            TextView txtOrderedReceived = (TextView) convertView.findViewById(R.id.txtOrderedReceived);

            txtPoNumber.setText("Purchase Order #" + po.id);
            txtStatus.setText(po.status);
            
            if ("PLANNED".equals(po.status)) {
                txtStatus.setTextColor(Color.parseColor("#757575"));
            } else if ("ORDERED".equals(po.status)) {
                txtStatus.setTextColor(Color.parseColor("#1976D2"));
            } else if ("PARTIALLY_RECEIVED".equals(po.status)) {
                txtStatus.setTextColor(Color.parseColor("#F57C00"));
            } else if ("RECEIVED".equals(po.status)) {
                txtStatus.setTextColor(Color.parseColor("#388E3C"));
            } else if ("CANCELLED".equals(po.status)) {
                txtStatus.setTextColor(Color.parseColor("#D32F2F"));
            }

            if (po.createdAt > 0) {
                txtDate.setText("Created: " + dateFormat.format(new Date(po.createdAt)));
            } else {
                txtDate.setText("");
            }

            txtItemCount.setText("Number of Items: " + po.itemCount);
            txtOrderedReceived.setText("Ordered: " + po.totalOrdered + " | Received: " + po.totalReceived);

            return convertView;
        }
    }
}
