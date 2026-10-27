package com.chida.benchmate.sync;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.chida.benchmate.db.DatabaseHelper;
import com.chida.benchmate.model.SyncQueueItem;

import java.util.ArrayList;
import java.util.List;

public class SyncManager {

    private DatabaseHelper dbHelper;

    public SyncManager(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public int getPendingCount() {
        int count = 0;
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT COUNT(*) FROM sync_queue WHERE status = 0", null);
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e("SyncManager", "Error counting pending", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return count;
    }

    public int getFailedCount() {
        int count = 0;
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT COUNT(*) FROM sync_queue WHERE status = 3", null);
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e("SyncManager", "Error counting failed", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return count;
    }

    public List<SyncQueueItem> getPendingItems() {
        List<SyncQueueItem> items = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query("sync_queue", null, "status = 0", null, null, null, "createdAt ASC");
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    items.add(cursorToItem(cursor));
                }
            }
        } catch (Exception e) {
            Log.e("SyncManager", "Error getting pending items", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return items;
    }

    public boolean markProcessing(long id) {
        return updateStatus(id, 1, null, false);
    }

    public boolean markCompleted(long id) {
        return updateStatus(id, 2, null, false);
    }

    public boolean markFailed(long id, String error) {
        return updateStatus(id, 3, error, true);
    }

    private boolean updateStatus(long id, int status, String error, boolean incrementRetry) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();
            ContentValues values = new ContentValues();
            values.put("status", status);
            if (error != null) {
                values.put("lastError", error);
            }
            if (incrementRetry) {
                db.execSQL("UPDATE sync_queue SET retryCount = retryCount + 1 WHERE id = ?", new Object[]{id});
            }
            int rows = db.update("sync_queue", values, "id = ?", new String[]{String.valueOf(id)});
            if (rows > 0) {
                db.setTransactionSuccessful();
                return true;
            }
        } catch (Exception e) {
            Log.e("SyncManager", "Error updating status", e);
        } finally {
            if (db != null) db.endTransaction();
        }
        return false;
    }

    public void resetProcessingItems() {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("status", 0);
            db.update("sync_queue", values, "status = 1", null);
        } catch (Exception e) {
            Log.e("SyncManager", "Error resetting processing items", e);
        }
    }

    public void clearCompletedItems() {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.delete("sync_queue", "status = 2", null);
        } catch (Exception e) {
            Log.e("SyncManager", "Error clearing completed items", e);
        }
    }

    public String getSyncStatusText() {
        int pending = getPendingCount();
        int failed = getFailedCount();
        
        if (failed > 0 && pending > 0) {
            return pending + " pending, " + failed + " failed";
        } else if (failed > 0) {
            return failed + " failed";
        } else if (pending > 0) {
            return pending + " pending";
        } else {
            return "All data synced";
        }
    }

    private SyncQueueItem cursorToItem(Cursor cursor) {
        SyncQueueItem item = new SyncQueueItem();
        item.id = cursor.getLong(cursor.getColumnIndex("id"));
        item.operation = cursor.getString(cursor.getColumnIndex("operation"));
        item.entity = cursor.getString(cursor.getColumnIndex("entity"));
        item.entityId = cursor.getString(cursor.getColumnIndex("entityId"));
        item.payload = cursor.getString(cursor.getColumnIndex("payload"));
        item.createdAt = cursor.getLong(cursor.getColumnIndex("createdAt"));
        item.retryCount = cursor.getInt(cursor.getColumnIndex("retryCount"));
        item.status = cursor.getInt(cursor.getColumnIndex("status"));
        item.lastError = cursor.getString(cursor.getColumnIndex("lastError"));
        return item;
    }
}
