package com.chida.benchmate.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.chida.benchmate.model.PurchaseSource;

import java.util.ArrayList;
import java.util.List;

public class PurchaseSourceRepository {

    private DatabaseHelper dbHelper;
    private Context context;

    public PurchaseSourceRepository(Context context) {
        this.context = context.getApplicationContext();
        dbHelper = new DatabaseHelper(this.context);
    }

    public List<PurchaseSource> getActive() {
        List<PurchaseSource> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("purchase_sources", null, "active = 1", null, null, null, "name ASC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(cursorToSource(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public List<PurchaseSource> getAll() {
        List<PurchaseSource> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("purchase_sources", null, null, null, null, null, "name ASC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(cursorToSource(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public PurchaseSource getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("purchase_sources", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            PurchaseSource source = cursorToSource(cursor);
            cursor.close();
            return source;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    private PurchaseSource cursorToSource(Cursor cursor) {
        PurchaseSource source = new PurchaseSource();
        source.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        source.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        source.setType(cursor.getString(cursor.getColumnIndexOrThrow("type")));
        source.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
        source.setUrl(cursor.getString(cursor.getColumnIndexOrThrow("url")));
        source.setNotes(cursor.getString(cursor.getColumnIndexOrThrow("notes")));
        source.setActive(cursor.getInt(cursor.getColumnIndexOrThrow("active")));
        source.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("createdAt")));
        source.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("updatedAt")));
        source.setCreatedBy(cursor.getString(cursor.getColumnIndexOrThrow("createdBy")));
        source.setUpdatedBy(cursor.getString(cursor.getColumnIndexOrThrow("updatedBy")));
        source.setCreatedIn(cursor.getString(cursor.getColumnIndexOrThrow("createdIn")));
        source.setUpdatedIn(cursor.getString(cursor.getColumnIndexOrThrow("updatedIn")));
        source.setSyncStatus(cursor.getInt(cursor.getColumnIndexOrThrow("syncStatus")));
        source.setServerId(cursor.getString(cursor.getColumnIndexOrThrow("serverId")));
        return source;
    }

    public boolean existsByName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("purchase_sources", new String[]{"id"}, "name=? COLLATE NOCASE", new String[]{name.trim()}, null, null, null);
        boolean exists = (cursor != null && cursor.moveToFirst());
        if (cursor != null) cursor.close();
        return exists;
    }

    public long insert(PurchaseSource source) {
        if (source.getName() == null || source.getName().trim().isEmpty()) return -1;
        String name = source.getName().trim();
        if (existsByName(name)) return -1;
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("type", source.getType());
        values.put("location", source.getLocation());
        values.put("url", source.getUrl());
        values.put("notes", source.getNotes());
        values.put("active", source.getActive());
        
        long now = System.currentTimeMillis();
        values.put("createdAt", now);
        values.put("updatedAt", now);
        com.chida.benchmate.util.AuditHelper.populateCreateFields(values, context);
        
        try {
            return db.insertOrThrow("purchase_sources", null, values);
        } catch (Exception e) {
            return -1;
        }
    }


    public int getUsageCount(long sourceId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("inventory", new String[]{"id"}, "purchaseSourceId=?", new String[]{String.valueOf(sourceId)}, null, null, null);
        int count = 0;
        if (cursor != null) {
            count = cursor.getCount();
            cursor.close();
        }
        return count;
    }

    public boolean delete(long sourceId) {
        if (getUsageCount(sourceId) > 0) return false;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("purchase_sources", "id=?", new String[]{String.valueOf(sourceId)}) > 0;
    }

    public boolean update(PurchaseSource source) {
        if (source.getName() == null || source.getName().trim().isEmpty()) return false;
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        PurchaseSource oldSource = getById(source.getId());
        if (oldSource == null) return false;
        
        String oldName = oldSource.getName();
        String newName = source.getName().trim();
        
        if (!oldName.equalsIgnoreCase(newName)) {
            if (existsByName(newName)) return false;
        }
        
        ContentValues values = new ContentValues();
        values.put("name", newName);
        values.put("type", source.getType());
        values.put("location", source.getLocation());
        values.put("url", source.getUrl());
        values.put("notes", source.getNotes());
        values.put("active", source.getActive());
        values.put("updatedAt", System.currentTimeMillis());
        values.put("syncStatus", 0); // Mark for sync update
        com.chida.benchmate.util.AuditHelper.populateUpdateFields(values, context);
        
        return db.update("purchase_sources", values, "id=?", new String[]{String.valueOf(source.getId())}) > 0;
    }
}
