package com.chida.benchmate.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.chida.benchmate.model.StockHistory;

import java.util.ArrayList;
import java.util.List;

public class StockHistoryRepository {

    private DatabaseHelper dbHelper;
    private Context context;

    public StockHistoryRepository(Context context) {
        this.context = context.getApplicationContext();
        dbHelper = new DatabaseHelper(this.context);
    }

    /**
     * Adds a stock history record using an existing transaction database object.
     * This ensures the history write is atomic with the inventory update.
     */
    public void addHistory(SQLiteDatabase db, long inventoryId, double quantityChange, String reason) {
        if (quantityChange == 0) return; // Do not record 0-change history

        ContentValues values = new ContentValues();
        values.put("inventoryId", inventoryId);
        values.put("quantityChange", quantityChange);
        values.put("reason", reason == null ? "" : reason);
        values.put("createdAt", System.currentTimeMillis());
        com.chida.benchmate.util.AuditHelper.populateCreateFields(values, context);

        db.insertOrThrow("stock_history", null, values);
    }

    public List<StockHistory> getHistoryForInventory(long inventoryId) {
        List<StockHistory> historyList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query("stock_history", null, "inventoryId=?", 
                new String[]{String.valueOf(inventoryId)}, null, null, "createdAt DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                StockHistory history = new StockHistory();
                history.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
                history.setInventoryId(cursor.getLong(cursor.getColumnIndexOrThrow("inventoryId")));
                history.setQuantityChange(cursor.getDouble(cursor.getColumnIndexOrThrow("quantityChange")));
                history.setReason(cursor.getString(cursor.getColumnIndexOrThrow("reason")));
                history.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("createdAt")));
                historyList.add(history);
            } while (cursor.moveToNext());
            cursor.close();
        } else if (cursor != null) {
            cursor.close();
        }

        return historyList;
    }
}
