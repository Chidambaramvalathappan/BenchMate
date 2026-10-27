package com.chida.benchmate.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.chida.benchmate.model.PurchaseOrder;
import com.chida.benchmate.model.PurchaseOrderItem;
import com.chida.benchmate.util.AuditHelper;

import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderRepository {

    private DatabaseHelper dbHelper;
    private Context context;

    public PurchaseOrderRepository(Context context) {
        this.context = context.getApplicationContext();
        this.dbHelper = new DatabaseHelper(context);
    }

    public PurchaseOrderRepository(Context context, String dbName) {
        this.context = context.getApplicationContext();
        this.dbHelper = new DatabaseHelper(context, dbName) {
            // anonymous subclass to access the protected constructor
        };
    }

    public List<PurchaseOrder> getAllPurchaseOrders() {
        List<PurchaseOrder> orders = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT p.*, " +
                "(SELECT COUNT(*) FROM purchase_order_items i WHERE i.purchaseOrderId = p.id) AS itemCount, " +
                "(SELECT SUM(quantityOrdered) FROM purchase_order_items i WHERE i.purchaseOrderId = p.id) AS totalOrdered, " +
                "(SELECT SUM(quantityReceived) FROM purchase_order_items i WHERE i.purchaseOrderId = p.id) AS totalReceived " +
                "FROM purchase_orders p ORDER BY p.id DESC";

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    PurchaseOrder po = new PurchaseOrder();
                    po.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    po.status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                    po.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("createdAt"));
                    po.updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updatedAt"));
                    
                    po.itemCount = cursor.getInt(cursor.getColumnIndexOrThrow("itemCount"));
                    po.totalOrdered = cursor.getInt(cursor.getColumnIndexOrThrow("totalOrdered"));
                    po.totalReceived = cursor.getInt(cursor.getColumnIndexOrThrow("totalReceived"));
                    
                    orders.add(po);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return orders;
    }

    public PurchaseOrder getPurchaseOrder(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query("purchase_orders", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                PurchaseOrder po = new PurchaseOrder();
                po.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                po.status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                po.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("createdAt"));
                return po;
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    public List<PurchaseOrderItem> getPurchaseOrderItems(long purchaseOrderId) {
        List<PurchaseOrderItem> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT poi.*, inv.name, inv.category, inv.location, inv.quantity AS currentStock, inv.minimumStockQuantity, inv.moq " +
                "FROM purchase_order_items poi " +
                "JOIN inventory inv ON poi.inventoryId = inv.id " +
                "WHERE poi.purchaseOrderId = ? " +
                "ORDER BY inv.category ASC, inv.name ASC";

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, new String[]{String.valueOf(purchaseOrderId)});
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    PurchaseOrderItem item = new PurchaseOrderItem();
                    item.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    item.purchaseOrderId = cursor.getLong(cursor.getColumnIndexOrThrow("purchaseOrderId"));
                    item.inventoryId = cursor.getLong(cursor.getColumnIndexOrThrow("inventoryId"));
                    item.quantitySuggested = cursor.getDouble(cursor.getColumnIndexOrThrow("quantitySuggested"));
                    item.quantityOrdered = cursor.getDouble(cursor.getColumnIndexOrThrow("quantityOrdered"));
                    item.quantityReceived = cursor.getDouble(cursor.getColumnIndexOrThrow("quantityReceived"));
                    
                    item.inventoryName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    item.inventoryCategory = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                    item.inventoryLocation = cursor.getString(cursor.getColumnIndexOrThrow("location"));
                    item.currentStock = cursor.getInt(cursor.getColumnIndexOrThrow("currentStock"));
                    item.minimumStockQuantity = cursor.getDouble(cursor.getColumnIndexOrThrow("minimumStockQuantity"));
                    item.moq = cursor.getInt(cursor.getColumnIndexOrThrow("moq"));
                    
                    items.add(item);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return items;
    }

    public boolean createPurchaseOrder(List<PurchaseOrderItem> items) {
        if (items == null || items.isEmpty()) return false;
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues poValues = new ContentValues();
            poValues.put("status", "PLANNED");
            AuditHelper.populateCreateFields(poValues, context);
            
            long poId = db.insert("purchase_orders", null, poValues);
            if (poId == -1) {
                return false;
            }
            
            for (PurchaseOrderItem item : items) {
                ContentValues itemValues = new ContentValues();
                itemValues.put("purchaseOrderId", poId);
                itemValues.put("inventoryId", item.inventoryId);
                itemValues.put("quantitySuggested", item.quantitySuggested);
                itemValues.put("quantityOrdered", item.quantityOrdered);
                itemValues.put("quantityReceived", 0);
                AuditHelper.populateCreateFields(itemValues, context);
                
                long itemId = db.insert("purchase_order_items", null, itemValues);
                if (itemId == -1) {
                    return false; // will trigger finally block and rollback if we don't commit
                }
            }
            
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public boolean updatePurchaseOrderStatus(long purchaseOrderId, String newStatus) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor poC = db.query("purchase_orders", new String[]{"status"}, "id=?", new String[]{String.valueOf(purchaseOrderId)}, null, null, null);
            if (poC == null || !poC.moveToFirst()) {
                if (poC != null) poC.close();
                return false;
            }
            String currentStatus = poC.getString(poC.getColumnIndexOrThrow("status"));
            poC.close();
            
            // Manual updates are only allowed for specific transitions
            if ("ORDERED".equals(newStatus)) {
                if (!"PLANNED".equals(currentStatus)) return false;
            } else if ("CANCELLED".equals(newStatus)) {
                if (!"PLANNED".equals(currentStatus) && !"ORDERED".equals(currentStatus)) return false;
            } else {
                // Other transitions (like receiving) are handled internally, not via this method
                return false;
            }

            ContentValues values = new ContentValues();
            values.put("status", newStatus);
            AuditHelper.populateUpdateFields(values, context);
            
            int rows = db.update("purchase_orders", values, "id=?", new String[]{String.valueOf(purchaseOrderId)});
            if (rows > 0) {
                db.setTransactionSuccessful();
                return true;
            }
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean receivePurchaseOrderItem(long purchaseOrderId, long inventoryId, double receiveQty) {
        if (receiveQty <= 0) return false;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            // Re-read PO status atomically inside transaction
            Cursor poC = db.query("purchase_orders", new String[]{"status"}, "id=?", new String[]{String.valueOf(purchaseOrderId)}, null, null, null);
            if (poC == null || !poC.moveToFirst()) {
                if (poC != null) poC.close();
                return false;
            }
            String status = poC.getString(poC.getColumnIndexOrThrow("status"));
            poC.close();

            if ("CANCELLED".equals(status) || "RECEIVED".equals(status)) {
                return false;
            }
            
            // 1. Check current ordered vs received
            Cursor c = db.query("purchase_order_items", new String[]{"id", "quantityOrdered", "quantityReceived"}, 
                    "purchaseOrderId=? AND inventoryId=?", new String[]{String.valueOf(purchaseOrderId), String.valueOf(inventoryId)}, 
                    null, null, null);
                    
            if (c == null || !c.moveToFirst()) {
                if (c != null) c.close();
                return false; // Item not found in this order
            }
            
            long poiId = c.getLong(c.getColumnIndexOrThrow("id"));
            double ordered = c.getDouble(c.getColumnIndexOrThrow("quantityOrdered"));
            double received = c.getDouble(c.getColumnIndexOrThrow("quantityReceived"));
            c.close();
            
            double remaining = ordered - received;
            if (receiveQty > remaining) {
                return false; // Do not allow over-receiving
            }
            
            // 2. Update purchase_order_items
            ContentValues poiValues = new ContentValues();
            poiValues.put("quantityReceived", received + receiveQty);
            AuditHelper.populateUpdateFields(poiValues, context);
            int updatedPoi = db.update("purchase_order_items", poiValues, "id=?", new String[]{String.valueOf(poiId)});
            if (updatedPoi <= 0) return false;
            
            // 3. Update inventory
            Cursor invC = db.query("inventory", new String[]{"quantity"}, "id=?", new String[]{String.valueOf(inventoryId)}, null, null, null);
            if (invC == null || !invC.moveToFirst()) {
                if (invC != null) invC.close();
                return false;
            }
            double currentStock = invC.getDouble(invC.getColumnIndexOrThrow("quantity"));
            invC.close();
            
            ContentValues invValues = new ContentValues();
            invValues.put("quantity", currentStock + receiveQty);
            AuditHelper.populateUpdateFields(invValues, context);
            int updatedInv = db.update("inventory", invValues, "id=?", new String[]{String.valueOf(inventoryId)});
            if (updatedInv <= 0) return false;
            
            // 4. Insert stock_history
            ContentValues historyValues = new ContentValues();
            historyValues.put("inventoryId", inventoryId);
            historyValues.put("quantityChange", receiveQty);
            historyValues.put("reason", "Received from PO #" + purchaseOrderId);
            AuditHelper.populateCreateFields(historyValues, context);
            long historyId = db.insert("stock_history", null, historyValues);
            if (historyId == -1) return false;
            
            // 5. Determine purchase order status
            Cursor statusC = db.query("purchase_order_items", new String[]{"quantityOrdered", "quantityReceived"}, 
                    "purchaseOrderId=?", new String[]{String.valueOf(purchaseOrderId)}, null, null, null);
            
            boolean allReceived = true;
            boolean anyReceived = false;
            
            if (statusC != null && statusC.moveToFirst()) {
                do {
                    double o = statusC.getDouble(statusC.getColumnIndexOrThrow("quantityOrdered"));
                    double r = statusC.getDouble(statusC.getColumnIndexOrThrow("quantityReceived"));
                    if (r > 0) anyReceived = true;
                    if (r < o) allReceived = false;
                } while (statusC.moveToNext());
            }
            if (statusC != null) statusC.close();
            
            String newStatus = null;
            if (allReceived) {
                newStatus = "RECEIVED";
            } else if (anyReceived) {
                newStatus = "PARTIALLY_RECEIVED";
            }
            
            if (newStatus != null) {
                ContentValues poValues = new ContentValues();
                poValues.put("status", newStatus);
                AuditHelper.populateUpdateFields(poValues, context);
                db.update("purchase_orders", poValues, "id=?", new String[]{String.valueOf(purchaseOrderId)});
            }
            
            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction();
        }
    }

}
