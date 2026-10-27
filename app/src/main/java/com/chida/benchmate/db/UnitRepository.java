package com.chida.benchmate.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.chida.benchmate.model.Unit;

import java.util.ArrayList;
import java.util.List;

public class UnitRepository {
    private DatabaseHelper dbHelper;
    private Context context;

    public UnitRepository(Context context) {
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    public List<Unit> getAllUnits() {
        List<Unit> units = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query("units", null, null, null, null, null, "name ASC");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    units.add(cursorToUnit(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("UnitRepository", "Error getting all units", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return units;
    }
    
    public List<Unit> getActiveUnits() {
        List<Unit> units = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query("units", null, "active = 1", null, null, null, "name ASC");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    units.add(cursorToUnit(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("UnitRepository", "Error getting active units", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return units;
    }

    public Unit getUnit(long id) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query("units", null, "id = ?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return cursorToUnit(cursor);
            }
        } catch (Exception e) {
            Log.e("UnitRepository", "Error getting unit", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    public boolean addUnit(String name, int active) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();

            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("active", active);
            values.put("updatedAt", System.currentTimeMillis());
            values.put("syncStatus", 0);
            com.chida.benchmate.util.AuditHelper.populateCreateFields(values, context);
            long newRowId = db.insert("units", null, values);
            
            if (newRowId != -1) {
                queueCreate(db, newRowId, name, active);
                db.setTransactionSuccessful();
                return true;
            }
        } catch (Exception e) {
            Log.e("UnitRepository", "Error adding unit", e);
        } finally {
            if (db != null) {
                db.endTransaction();
            }
        }
        return false;
    }

    public boolean updateUnit(long id, String name, int active) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();

            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("active", active);
            values.put("updatedAt", System.currentTimeMillis());
            values.put("syncStatus", 0);
            com.chida.benchmate.util.AuditHelper.populateUpdateFields(values, context);

            int rows = db.update("units", values, "id = ?", new String[]{String.valueOf(id)});
            if (rows > 0) {
                queueUpdate(db, id, name, active);
                db.setTransactionSuccessful();
                return true;
            }
        } catch (Exception e) {
            Log.e("UnitRepository", "Error updating unit", e);
        } finally {
            if (db != null) {
                db.endTransaction();
            }
        }
        return false;
    }

    public boolean deleteUnit(long id) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();
            
            // Check references before starting deletion transaction (e.g. inventory)
            Cursor pC = db.query("inventory", new String[]{"id"}, "unitId=?", new String[]{String.valueOf(id)}, null, null, null);
            boolean hasInventory = (pC != null && pC.moveToFirst());
            if (pC != null) pC.close();
            if (hasInventory) {
                db.endTransaction();
                return false;
            }

            queueDelete(db, id);

            int rows = db.delete("units", "id = ?", new String[]{String.valueOf(id)});
            if (rows > 0) {
                db.setTransactionSuccessful();
                return true;
            }
        } catch (Exception e) {
            Log.e("UnitRepository", "Error deleting unit", e);
        } finally {
            if (db != null && db.inTransaction()) {
                db.endTransaction();
            }
        }
        return false;
    }

    private void queueCreate(SQLiteDatabase db, long entityId, String name, int active) {
        // queueSyncOperation(db, "CREATE", entityId, name, active);
    }

    private void queueUpdate(SQLiteDatabase db, long entityId, String name, int active) {
        // queueSyncOperation(db, "UPDATE", entityId, name, active);
    }

    private void queueDelete(SQLiteDatabase db, long entityId) {
        // queueSyncOperation(db, "DELETE", entityId, null, 0);
    }

    private Unit cursorToUnit(Cursor cursor) {
        Unit unit = new Unit();
        unit.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        int sIdx = cursor.getColumnIndex("serverId");
        if(sIdx != -1) unit.serverId = cursor.getString(sIdx);
        unit.name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        unit.active = cursor.getInt(cursor.getColumnIndexOrThrow("active"));
        unit.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("createdAt"));
        unit.updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updatedAt"));
        unit.syncStatus = cursor.getInt(cursor.getColumnIndexOrThrow("syncStatus"));
        return unit;
    }
}
