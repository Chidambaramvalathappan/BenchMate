package com.chida.benchmate.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class ImageRepository {
    private DatabaseHelper dbHelper;
    private Context context;

    public ImageRepository(Context context) {
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    public boolean addInventoryImage(long inventoryId, String imageUri) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("inventoryId", inventoryId);
            values.put("imageUri", imageUri);
            values.put("updatedAt", System.currentTimeMillis());
            values.put("syncStatus", 0);
            com.chida.benchmate.util.AuditHelper.populateCreateFields(values, context);
            
            long id = db.insert("inventory_images", null, values);
            return id != -1;
        } catch (Exception e) {
            Log.e("ImageRepository", "Error adding inventory image", e);
        }
        return false;
    }

    public List<String> getInventoryImages(long inventoryId) {
        List<String> uris = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query("inventory_images", new String[]{"imageUri"}, "inventoryId = ?", new String[]{String.valueOf(inventoryId)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    uris.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("ImageRepository", "Error getting inventory images", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return uris;
    }

    public boolean addProjectImage(long projectId, String imageUri) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("projectId", projectId);
            values.put("imageUri", imageUri);
            values.put("updatedAt", System.currentTimeMillis());
            values.put("syncStatus", 0);
            com.chida.benchmate.util.AuditHelper.populateCreateFields(values, context);
            
            long id = db.insert("project_images", null, values);
            return id != -1;
        } catch (Exception e) {
            Log.e("ImageRepository", "Error adding project image", e);
        }
        return false;
    }

    public List<String> getProjectImages(long projectId) {
        List<String> uris = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query("project_images", new String[]{"imageUri"}, "projectId = ?", new String[]{String.valueOf(projectId)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    uris.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("ImageRepository", "Error getting project images", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return uris;
    }
}
