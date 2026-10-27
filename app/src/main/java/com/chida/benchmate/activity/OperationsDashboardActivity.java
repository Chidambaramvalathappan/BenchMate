package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.DatabaseHelper;
import com.chida.benchmate.db.InventoryRepository;
import com.chida.benchmate.model.InventoryItem;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OperationsDashboardActivity extends Activity {

    private TextView txtLastUpdated;
    private TextView txtCountOutOfStock;
    private TextView txtCountBelowMin;
    private TextView txtCountBelowMoq;
    private TextView txtCountStockOk;
    
    private TextView txtItemsNeedingPurchase;
    private TextView txtTotalSuggestedQty;
    
    private TextView txtPoPlanned;
    private TextView txtPoOrdered;
    private TextView txtPoPartiallyReceived;
    
    private TextView txtTotalProjects;
    private TextView txtReadyProjects;
    private TextView txtWaitingProjects;
    
    private LinearLayout layoutStockCommitments;
    private TextView txtStockCommitmentsEmpty;
    
    private LinearLayout layoutRecentActivity;
    private TextView txtRecentActivityEmpty;

    private DatabaseHelper dbHelper;
    private InventoryRepository inventoryRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_operations_dashboard);

        dbHelper = new DatabaseHelper(this);
        inventoryRepository = new InventoryRepository(this);

        txtLastUpdated = (TextView) findViewById(R.id.txtLastUpdated);
        txtCountOutOfStock = (TextView) findViewById(R.id.txtCountOutOfStock);
        txtCountBelowMin = (TextView) findViewById(R.id.txtCountBelowMin);
        txtCountBelowMoq = (TextView) findViewById(R.id.txtCountBelowMoq);
        txtCountStockOk = (TextView) findViewById(R.id.txtCountStockOk);

        txtItemsNeedingPurchase = (TextView) findViewById(R.id.txtItemsNeedingPurchase);
        txtTotalSuggestedQty = (TextView) findViewById(R.id.txtTotalSuggestedQty);

        txtPoPlanned = (TextView) findViewById(R.id.txtPoPlanned);
        txtPoOrdered = (TextView) findViewById(R.id.txtPoOrdered);
        txtPoPartiallyReceived = (TextView) findViewById(R.id.txtPoPartiallyReceived);

        txtTotalProjects = (TextView) findViewById(R.id.txtTotalProjects);
        txtReadyProjects = (TextView) findViewById(R.id.txtReadyProjects);
        txtWaitingProjects = (TextView) findViewById(R.id.txtWaitingProjects);

        layoutStockCommitments = (LinearLayout) findViewById(R.id.layoutStockCommitments);
        txtStockCommitmentsEmpty = (TextView) findViewById(R.id.txtStockCommitmentsEmpty);

        layoutRecentActivity = (LinearLayout) findViewById(R.id.layoutRecentActivity);
        txtRecentActivityEmpty = (TextView) findViewById(R.id.txtRecentActivityEmpty);

        Button btnViewReorderPlan = (Button) findViewById(R.id.btnViewReorderPlan);
        btnViewReorderPlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(OperationsDashboardActivity.this, ReorderActivity.class));
            }
        });

        Button btnViewPurchaseOrders = (Button) findViewById(R.id.btnViewPurchaseOrders);
        btnViewPurchaseOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(OperationsDashboardActivity.this, PurchaseOrdersActivity.class));
            }
        });

        Button btnViewProjects = (Button) findViewById(R.id.btnViewProjects);
        btnViewProjects.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(OperationsDashboardActivity.this, ProjectsActivity.class));
            }
        });

        // Add ClickListeners to specific metrics
        View.OnClickListener reorderClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(OperationsDashboardActivity.this, ReorderActivity.class));
            }
        };

        txtCountOutOfStock.setOnClickListener(reorderClickListener);
        txtCountBelowMin.setOnClickListener(reorderClickListener);
        txtCountBelowMoq.setOnClickListener(reorderClickListener);
        txtItemsNeedingPurchase.setOnClickListener(reorderClickListener);
        txtTotalSuggestedQty.setOnClickListener(reorderClickListener);

        View.OnClickListener poClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(OperationsDashboardActivity.this, PurchaseOrdersActivity.class));
            }
        };

        txtPoPlanned.setOnClickListener(poClickListener);
        txtPoOrdered.setOnClickListener(poClickListener);
        txtPoPartiallyReceived.setOnClickListener(poClickListener);

        View.OnClickListener projectsClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(OperationsDashboardActivity.this, ProjectsActivity.class));
            }
        };

        txtReadyProjects.setOnClickListener(projectsClickListener);
        txtWaitingProjects.setOnClickListener(projectsClickListener);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        try {
            loadInventoryAttentionAndPurchasing();
            loadActivePurchaseOrders();
            loadProjectReadiness();
            loadStockCommitments();
            loadRecentStockActivity();
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            txtLastUpdated.setText("Last updated: " + sdf.format(new Date()));
        } catch (Exception e) {
            Toast.makeText(this, "Error loading dashboard", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadInventoryAttentionAndPurchasing() {
        int outOfStock = 0;
        int belowMin = 0;
        int belowMoq = 0;
        double stockOk = 0;

        int itemsNeedingPurchase = 0;
        int totalSuggestedQty = 0;

        List<InventoryItem> items = inventoryRepository.getAllItems();
        if (items != null) {
            for (InventoryItem item : items) {
                // Inventory Attention Priority
                if (item.quantity == 0) {
                    outOfStock++;
                } else if (item.minimumStockQuantity > 0 && item.quantity < item.minimumStockQuantity) {
                    belowMin++;
                } else if (item.moq > 0 && item.quantity < item.moq) {
                    belowMoq++;
                } else {
                    stockOk++;
                }

                // Purchasing / Reorder logic (same as ReorderActivity)
                double shortage = item.minimumStockQuantity - item.quantity;
                double finalOrder = 0.0;
                
                if (shortage > 0) {
                    if (item.moq > 0) {
                        finalOrder = (int) Math.ceil((double) shortage / item.moq) * item.moq;
                        if (item.quantity <= 0 && finalOrder == 0) {
                            finalOrder = item.moq;
                        }
                    } else {
                        finalOrder = shortage;
                    }
                } else if (item.quantity <= 0 && item.moq > 0) {
                    finalOrder = item.moq;
                }
                
                if (finalOrder > 0) {
                    itemsNeedingPurchase++;
                    totalSuggestedQty += finalOrder;
                }
            }
        }

        txtCountOutOfStock.setText(String.valueOf(outOfStock));
        txtCountBelowMin.setText(String.valueOf(belowMin));
        txtCountBelowMoq.setText(String.valueOf(belowMoq));
        txtCountStockOk.setText(String.valueOf(stockOk));

        txtItemsNeedingPurchase.setText(String.valueOf(itemsNeedingPurchase));
        txtTotalSuggestedQty.setText(String.valueOf(totalSuggestedQty));
    }

    private void loadActivePurchaseOrders() {
        int planned = 0;
        int ordered = 0;
        int partiallyReceived = 0;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT status, COUNT(*) FROM purchase_orders GROUP BY status", null);
            if (c != null && c.moveToFirst()) {
                do {
                    String status = c.getString(0);
                    int count = c.getInt(1);
                    if ("PLANNED".equals(status)) {
                        planned = count;
                    } else if ("ORDERED".equals(status)) {
                        ordered = count;
                    } else if ("PARTIALLY_RECEIVED".equals(status)) {
                        partiallyReceived = count;
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            // ignore
        } finally {
            if (c != null) c.close();
        }

        txtPoPlanned.setText(String.valueOf(planned));
        txtPoOrdered.setText(String.valueOf(ordered));
        txtPoPartiallyReceived.setText(String.valueOf(partiallyReceived));
    }

    private void loadProjectReadiness() {
        int totalProjects = 0;
        int readyProjects = 0;
        int waitingProjects = 0;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT id FROM projects", null);
            if (c != null && c.moveToFirst()) {
                do {
                    totalProjects++;
                    long projectId = c.getLong(0);
                    if (isProjectReady(db, projectId)) {
                        readyProjects++;
                    } else {
                        waitingProjects++;
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            // ignore
        } finally {
            if (c != null) c.close();
        }

        txtTotalProjects.setText(String.valueOf(totalProjects));
        txtReadyProjects.setText(String.valueOf(readyProjects));
        txtWaitingProjects.setText(String.valueOf(waitingProjects));
    }

    private boolean isProjectReady(SQLiteDatabase db, long projectId) {
        Cursor c = null;
        try {
            String query = "SELECT p.quantityRequired, p.quantityUsed, i.quantity " +
                           "FROM project_parts p " +
                           "JOIN inventory i ON p.inventoryId = i.id " +
                           "WHERE p.projectId = ?";
            c = db.rawQuery(query, new String[]{String.valueOf(projectId)});
            if (c != null && c.moveToFirst()) {
                do {
                    int required = c.getInt(0);
                    int used = c.getInt(1);
                    double stock = c.getDouble(2);
                    int remaining = required - used;
                    if (remaining > 0 && stock < remaining) {
                        return false; // Waiting for parts
                    }
                } while (c.moveToNext());
            }
        } finally {
            if (c != null) c.close();
        }
        return true;
    }

    private void loadStockCommitments() {
        layoutStockCommitments.removeAllViews();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = null;
        boolean hasCommitments = false;
        try {
            String query = "SELECT i.id, i.name, i.quantity, " +
                           "SUM(p.quantityRequired) as totalRequired, SUM(p.quantityUsed) as totalUsed " +
                           "FROM project_parts p " +
                           "JOIN inventory i ON p.inventoryId = i.id " +
                           "GROUP BY i.id, i.name, i.quantity " +
                           "HAVING (SUM(p.quantityRequired) - SUM(p.quantityUsed)) > 0 " +
                           "ORDER BY i.name ASC";
            c = db.rawQuery(query, null);
            if (c != null && c.moveToFirst()) {
                hasCommitments = true;
                do {
                    final long invId = c.getLong(0);
                    String name = c.getString(1);
                    double currentStock = c.getDouble(2);
                    int required = c.getInt(3);
                    int used = c.getInt(4);
                    int remaining = required - used;
                    double available = Math.max(0.0, currentStock - remaining);

                    View commitView = getLayoutInflater().inflate(R.layout.item_dashboard_stock_commitment, layoutStockCommitments, false);
                    TextView txtName = (TextView) commitView.findViewById(R.id.txtItemName);
                    TextView txtStockInfo = (TextView) commitView.findViewById(R.id.txtStockInfo);

                    txtName.setText(name);
                    
                    StringBuilder sb = new StringBuilder();
                    sb.append("Current Stock:       ").append(currentStock).append("\n");
                    sb.append("Project Required:    ").append(required).append("\n");
                    sb.append("Project Used:        ").append(used).append("\n");
                    sb.append("Project Remaining:   ").append(remaining).append("\n");
                    sb.append("Available Stock:     ").append(available);
                    
                    if (available == 0 && currentStock < remaining) {
                        sb.append("\nStatus: INSUFFICIENT STOCK");
                        txtStockInfo.setTextColor(Color.parseColor("#D32F2F")); // Red
                    }

                    txtStockInfo.setText(sb.toString());

                    commitView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Intent intent = new Intent(OperationsDashboardActivity.this, InventoryEditActivity.class);
                            intent.putExtra("inventory_id", invId);
                            startActivity(intent);
                        }
                    });

                    layoutStockCommitments.addView(commitView);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            // ignore
        } finally {
            if (c != null) c.close();
        }

        if (hasCommitments) {
            txtStockCommitmentsEmpty.setVisibility(View.GONE);
            layoutStockCommitments.setVisibility(View.VISIBLE);
        } else {
            txtStockCommitmentsEmpty.setVisibility(View.VISIBLE);
            layoutStockCommitments.setVisibility(View.GONE);
        }
    }

    private void loadRecentStockActivity() {
        layoutRecentActivity.removeAllViews();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = null;
        boolean hasActivity = false;
        try {
            String query = "SELECT s.quantityChange, i.name, s.reason " +
                           "FROM stock_history s " +
                           "JOIN inventory i ON s.inventoryId = i.id " +
                           "ORDER BY s.createdAt DESC LIMIT 5";
            c = db.rawQuery(query, null);
            if (c != null && c.moveToFirst()) {
                hasActivity = true;
                do {
                    int change = c.getInt(0);
                    String name = c.getString(1);
                    String reason = c.getString(2);

                    View activityView = getLayoutInflater().inflate(R.layout.item_dashboard_recent_activity, layoutRecentActivity, false);
                    TextView txtChangeName = (TextView) activityView.findViewById(R.id.txtChangeName);
                    TextView txtReason = (TextView) activityView.findViewById(R.id.txtReason);

                    String prefix = change >= 0 ? "+" : "";
                    txtChangeName.setText(prefix + change + "  " + name);
                    if (change > 0) {
                        txtChangeName.setTextColor(Color.parseColor("#388E3C")); // Green
                    } else if (change < 0) {
                        txtChangeName.setTextColor(Color.parseColor("#D32F2F")); // Red
                    }
                    txtReason.setText(reason);

                    layoutRecentActivity.addView(activityView);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            // ignore
        } finally {
            if (c != null) c.close();
        }

        if (hasActivity) {
            txtRecentActivityEmpty.setVisibility(View.GONE);
            layoutRecentActivity.setVisibility(View.VISIBLE);
        } else {
            txtRecentActivityEmpty.setVisibility(View.VISIBLE);
            layoutRecentActivity.setVisibility(View.GONE);
        }
    }
}
