package com.chida.benchmate.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.chida.benchmate.model.Location;

import java.util.ArrayList;
import java.util.List;

public class LocationRepository {
    private DatabaseHelper dbHelper;
    private Context context;

    public LocationRepository(Context context) {
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    
    public List<Location> getAll() {
        List<Location> locations = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query("inventory_locations", null, "active = 1", null, null, null, "name ASC");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    locations.add(cursorToLocation(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("LocationRepository", "Error getting all", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return locations;
    }

    public List<Location> getChildren(Long parentId) {
        List<Location> locations = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            String selection = parentId == null ? "parentId IS NULL AND active = 1" : "parentId = ? AND active = 1";
            String[] selectionArgs = parentId == null ? null : new String[]{String.valueOf(parentId)};
            
            cursor = db.query("inventory_locations", null, selection, selectionArgs, null, null, "name ASC");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    locations.add(cursorToLocation(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("LocationRepository", "Error getting children", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return locations;
    }

    public Location getLocation(long id) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query("inventory_locations", null, "id = ?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return cursorToLocation(cursor);
            }
        } catch (Exception e) {
            Log.e("LocationRepository", "Error getting location", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }
    
    public String getFullPath(long id) {
        Location loc = getLocation(id);
        if (loc == null) return "Unknown Location";
        if (loc.parentId == null) return loc.name;
        return getFullPath(loc.parentId) + " > " + loc.name;
    }

    public boolean addLocation(String name, Long parentId, String imageUri) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();

            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("parentId", parentId);
            values.put("imageUri", imageUri);
            values.put("active", 1);
            values.put("updatedAt", System.currentTimeMillis());
            values.put("syncStatus", 0);
            com.chida.benchmate.util.AuditHelper.populateCreateFields(values, context);
            long newRowId = db.insert("inventory_locations", null, values);
            
            if (newRowId != -1) {
                db.setTransactionSuccessful();
                return true;
            }
        } catch (Exception e) {
            Log.e("LocationRepository", "Error adding location", e);
        } finally {
            if (db != null) {
                db.endTransaction();
            }
        }
        return false;
    }

    public boolean updateLocation(long id, String name, String imageUri, int active) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();

            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("imageUri", imageUri);
            values.put("active", active);
            values.put("updatedAt", System.currentTimeMillis());
            values.put("syncStatus", 0);
            com.chida.benchmate.util.AuditHelper.populateUpdateFields(values, context);

            int rows = db.update("inventory_locations", values, "id = ?", new String[]{String.valueOf(id)});
            if (rows > 0) {
                db.setTransactionSuccessful();
                return true;
            }
        } catch (Exception e) {
            Log.e("LocationRepository", "Error updating location", e);
        } finally {
            if (db != null) {
                db.endTransaction();
            }
        }
        return false;
    }

    private Location cursorToLocation(Cursor cursor) {
        Location loc = new Location();
        loc.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        int sIdx = cursor.getColumnIndex("serverId");
        if(sIdx != -1) loc.serverId = cursor.getString(sIdx);
        loc.name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        
        int pIdx = cursor.getColumnIndex("parentId");
        if (pIdx != -1 && !cursor.isNull(pIdx)) {
            loc.parentId = cursor.getLong(pIdx);
        }
        
        int iIdx = cursor.getColumnIndex("imageUri");
        if (iIdx != -1 && !cursor.isNull(iIdx)) {
            loc.imageUri = cursor.getString(iIdx);
        }
        
        int aIdx = cursor.getColumnIndex("active");
        if (aIdx != -1) loc.active = cursor.getInt(aIdx);
        else loc.active = 1; // Default
        
        loc.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("createdAt"));
        loc.updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updatedAt"));
        
        int syncIdx = cursor.getColumnIndex("syncStatus");
        if(syncIdx != -1) loc.syncStatus = cursor.getInt(syncIdx);
        return loc;
    }
}
