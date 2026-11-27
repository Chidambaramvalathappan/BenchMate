package com.chida.benchmate.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.chida.benchmate.model.InventoryItem;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class InventoryRepository {

    private DatabaseHelper dbHelper;
    private Context context;

    public InventoryRepository(Context context) {
        this.context = context.getApplicationContext();
        dbHelper = new DatabaseHelper(this.context);
    }

    public InventoryRepository(Context context, String dbName) {
        this.context = context.getApplicationContext();
        dbHelper = new DatabaseHelper(this.context, dbName) {
            // anonymous subclass to access the protected constructor
        };
    }

    public List<InventoryItem> getAllItems() {
        List<InventoryItem> items = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query("inventory", null, null, null, null, null, "updatedAt DESC");
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    items.add(cursorToItem(cursor));
                }
            }
        } catch (Exception e) {
            Log.e("InventoryRepository", "Error getting all items", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return items;
    }

    public List<String> getDistinctCategories() {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query(true, "inventory", new String[]{"category"}, "category IS NOT NULL AND TRIM(category) != ''", null, null, null, "category COLLATE NOCASE ASC", null);
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String cat = cursor.getString(0);
                    if (cat != null && !cat.trim().isEmpty()) {
                        list.add(cat.trim());
                    }
                }
            }
        } catch (Exception e) {
            Log.e("InventoryRepository", "Error getting distinct categories", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    public InventoryItem getItem(long id) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query("inventory", null, "id = ?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return cursorToItem(cursor);
            }
        } catch (Exception e) {
            Log.e("InventoryRepository", "Error getting item", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    public boolean addItem(String name, String category, double quantity, double moq, double minimumStockQuantity, String location, String barcode, String description, String notes, Long unitId, Long purchaseSourceId, String purchaseUrl, Long locationId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();

            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("category", category);
            values.put("quantity", quantity);
            values.put("location", location);
            values.put("barcode", barcode);
            values.put("description", description);
            values.put("notes", notes);
            if (purchaseSourceId != null) {
                values.put("purchaseSourceId", purchaseSourceId);
            } else {
                values.putNull("purchaseSourceId");
            }
            if (unitId != null) {
                values.put("unitId", unitId);
            } else {
                values.putNull("unitId");
            }
            if (locationId != null) {
                values.put("locationId", locationId);
            } else {
                values.putNull("locationId");
            }
            if (purchaseUrl != null) values.put("purchaseUrl", purchaseUrl); else values.putNull("purchaseUrl");
            values.put("moq", moq);
            values.put("minimumStockQuantity", minimumStockQuantity);
            values.put("updatedAt", System.currentTimeMillis());
            values.put("syncStatus", 0);
            com.chida.benchmate.util.AuditHelper.populateCreateFields(values, context);
            long newRowId = db.insert("inventory", null, values);
            if (newRowId != -1) {
                queueCreate(db, newRowId, name, category, quantity, moq, minimumStockQuantity, location, barcode, description, notes, unitId, purchaseSourceId, purchaseUrl);
                db.setTransactionSuccessful();
                return true;
            }
        } catch (Exception e) {
            Log.e("InventoryRepository", "Error adding item", e);
        } finally {
            if (db != null) {
                db.endTransaction();
            }
        }
        return false;
    }

    public boolean updateItem(long id, String name, String category, double quantity, double moq, double minimumStockQuantity, String location, String barcode, String description, String notes, Long unitId, Long purchaseSourceId, String purchaseUrl, Long locationId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();

            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("category", category);
            values.put("quantity", quantity);
            values.put("location", location);
            values.put("barcode", barcode);
            values.put("description", description);
            values.put("notes", notes);
            if (purchaseSourceId != null) {
                values.put("purchaseSourceId", purchaseSourceId);
            } else {
                values.putNull("purchaseSourceId");
            }
            if (unitId != null) {
                values.put("unitId", unitId);
            } else {
                values.putNull("unitId");
            }
            if (locationId != null) {
                values.put("locationId", locationId);
            } else {
                values.putNull("locationId");
            }
            if (purchaseUrl != null) values.put("purchaseUrl", purchaseUrl); else values.putNull("purchaseUrl");
            values.put("moq", moq);
            values.put("minimumStockQuantity", minimumStockQuantity);
            values.put("updatedAt", System.currentTimeMillis());
            values.put("syncStatus", 0);
            com.chida.benchmate.util.AuditHelper.populateUpdateFields(values, context);
            int rows = db.update("inventory", values, "id = ?", new String[]{String.valueOf(id)});
            if (rows > 0) {
                queueUpdate(db, id, name, category, quantity, moq, minimumStockQuantity, location, barcode, description, notes, unitId, purchaseSourceId, purchaseUrl);
                db.setTransactionSuccessful();
                return true;
            }
        } catch (Exception e) {
            Log.e("InventoryRepository", "Error updating item", e);
        } finally {
            if (db != null) {
                db.endTransaction();
            }
        }
        return false;
    }

    public boolean deleteItem(long id) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            
            // Check references before starting deletion transaction
            Cursor pC = db.query("project_parts", new String[]{"id"}, "inventoryId=?", new String[]{String.valueOf(id)}, null, null, null);
            boolean hasProjects = (pC != null && pC.moveToFirst());
            if (pC != null) pC.close();
            if (hasProjects) return false;
            
            Cursor poC = db.query("purchase_order_items", new String[]{"id"}, "inventoryId=?", new String[]{String.valueOf(id)}, null, null, null);
            boolean hasPOs = (poC != null && poC.moveToFirst());
            if (poC != null) poC.close();
            if (hasPOs) return false;

            db.beginTransaction();

            queueDelete(db, id);

            int rows = db.delete("inventory", "id = ?", new String[]{String.valueOf(id)});
            if (rows > 0) {
                db.setTransactionSuccessful();
                return true;
            }
        } catch (Exception e) {
            Log.e("InventoryRepository", "Error deleting item", e);
        } finally {
            if (db != null) {
                db.endTransaction();
            }
        }
        return false;
    }

    public boolean adjustStock(long id, double quantityChange, String reason) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();

            // 1. Get current item to read fresh quantity
            Cursor cursor = db.query("inventory", null, "id = ?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor == null || !cursor.moveToFirst()) {
                if (cursor != null) cursor.close();
                return false;
            }
            InventoryItem item = cursorToItem(cursor);
            cursor.close();

            // 2. Calculate new quantity
            double newQuantity = item.quantity + quantityChange;
            if (newQuantity < 0) newQuantity = 0;

            // 3. Update inventory
            ContentValues values = new ContentValues();
            values.put("quantity", newQuantity);
            values.put("updatedAt", System.currentTimeMillis());
            values.put("syncStatus", 0);
            com.chida.benchmate.util.AuditHelper.populateUpdateFields(values, context);

            int rows = db.update("inventory", values, "id = ?", new String[]{String.valueOf(id)});
            if (rows <= 0) {
                return false;
            }

            // 4. Add stock history
            // 4. Add stock history
            StockHistoryRepository historyRepo = new StockHistoryRepository(context);
            historyRepo.addHistory(db, id, quantityChange, reason);

            // 5. Queue sync
            queueUpdate(db, id, item.name, item.category, newQuantity, item.moq, item.minimumStockQuantity, item.location, item.barcode, item.description, item.notes, item.unitId, item.purchaseSourceId, item.purchaseUrl);

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e("InventoryRepository", "Error adjusting stock", e);
        } finally {
            if (db != null) {
                db.endTransaction();
            }
        }
        return false;
    }

    private void queueCreate(SQLiteDatabase db, long entityId, String name, String category, double quantity, double moq, double minimumStockQuantity, String location, String barcode, String description, String notes, Long unitId, Long purchaseSourceId, String purchaseUrl) {
        queueSyncOperation(db, "CREATE", entityId, name, category, quantity, moq, minimumStockQuantity, location, barcode, description, notes, unitId, purchaseSourceId, purchaseUrl);
    }

    private void queueUpdate(SQLiteDatabase db, long entityId, String name, String category, double quantity, double moq, double minimumStockQuantity, String location, String barcode, String description, String notes, Long unitId, Long purchaseSourceId, String purchaseUrl) {
        queueSyncOperation(db, "UPDATE", entityId, name, category, quantity, moq, minimumStockQuantity, location, barcode, description, notes, unitId, purchaseSourceId, purchaseUrl);
    }

    private void queueDelete(SQLiteDatabase db, long entityId) {
        queueSyncOperation(db, "DELETE", entityId, null, null, 0.0, 0.0, 0.0, null, null, null, null, null, null, null);
    }

    private void queueSyncOperation(SQLiteDatabase db, String operation, long entityId, String name, String category, double quantity, double moq, double minimumStockQuantity, String location, String barcode, String description, String notes, Long unitId, Long purchaseSourceId, String purchaseUrl) {
        ContentValues syncValues = new ContentValues();
        syncValues.put("operation", operation);
        syncValues.put("entity", "inventory");
        syncValues.put("entityId", String.valueOf(entityId));
        syncValues.put("createdAt", System.currentTimeMillis());
        syncValues.put("retryCount", 0);
        syncValues.put("status", 0);

        try {
            JSONObject payload = new JSONObject();
            if (!operation.equals("DELETE")) {
                payload.put("id", String.valueOf(entityId));
                payload.put("name", name);
                payload.put("category", category);
                payload.put("quantity", quantity);
                payload.put("moq", moq);
                payload.put("minimumStockQuantity", minimumStockQuantity);
                payload.put("location", location);
                payload.put("barcode", barcode);
                payload.put("description", description);
                payload.put("notes", notes);
                payload.put("purchaseSourceId", purchaseSourceId);
                payload.put("purchaseUrl", purchaseUrl);
                payload.put("updatedAt", System.currentTimeMillis());
            } else {
                payload.put("id", String.valueOf(entityId));
            }
            syncValues.put("payload", payload.toString());
        } catch (Exception e) {
            // Ignore JSON exceptions
        }

        db.insert("sync_queue", null, syncValues);
    }

    private InventoryItem cursorToItem(Cursor cursor) {
        InventoryItem item = new InventoryItem();
        item.id = cursor.getLong(cursor.getColumnIndex("id"));
        item.serverId = cursor.getString(cursor.getColumnIndex("serverId"));
        item.name = cursor.getString(cursor.getColumnIndex("name"));
        item.category = cursor.getString(cursor.getColumnIndex("category"));
        item.quantity = cursor.getDouble(cursor.getColumnIndex("quantity"));
        item.location = cursor.getString(cursor.getColumnIndex("location"));
        item.barcode = cursor.getString(cursor.getColumnIndex("barcode"));
        item.description = cursor.getString(cursor.getColumnIndex("description"));
        item.notes = cursor.getString(cursor.getColumnIndex("notes"));
        int purchaseSourceIdIndex = cursor.getColumnIndex("purchaseSourceId");
        if (purchaseSourceIdIndex != -1 && !cursor.isNull(purchaseSourceIdIndex)) {
            item.purchaseSourceId = cursor.getLong(purchaseSourceIdIndex);
        } else {
            item.purchaseSourceId = null;
        }
        int locIdIndex = cursor.getColumnIndex("locationId");
        if (locIdIndex != -1 && !cursor.isNull(locIdIndex)) {
            item.locationId = cursor.getLong(locIdIndex);
        } else {
            item.locationId = null;
        }
        int unitIdIndex = cursor.getColumnIndex("unitId");
        if (unitIdIndex != -1 && !cursor.isNull(unitIdIndex)) {
            item.unitId = cursor.getLong(unitIdIndex);
        } else {
            item.unitId = null;
        }
        int purchaseUrlIndex = cursor.getColumnIndex("purchaseUrl");
        if (purchaseUrlIndex != -1 && !cursor.isNull(purchaseUrlIndex)) {
            item.purchaseUrl = cursor.getString(purchaseUrlIndex);
        } else {
            item.purchaseUrl = null;
        }
        int moqIndex = cursor.getColumnIndex("moq");
        if (moqIndex != -1) {
            item.moq = cursor.getDouble(moqIndex);
        } else {
            item.moq = 0;
        }
        int minStockIndex = cursor.getColumnIndex("minimumStockQuantity");
        if (minStockIndex != -1) {
            item.minimumStockQuantity = cursor.getDouble(minStockIndex);
        } else {
            item.minimumStockQuantity = 0;
        }
        item.syncStatus = cursor.getInt(cursor.getColumnIndex("syncStatus"));
        item.updatedAt = cursor.getLong(cursor.getColumnIndex("updatedAt"));
        return item;
    }
}
