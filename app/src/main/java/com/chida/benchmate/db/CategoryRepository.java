package com.chida.benchmate.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.chida.benchmate.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {

    private DatabaseHelper dbHelper;
    private Context context;

    public CategoryRepository(Context context) {
        this.context = context.getApplicationContext();
        dbHelper = new DatabaseHelper(this.context);
    }

    public List<Category> getAll() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("inventory_categories", null, null, null, null, null, "name ASC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Category cat = new Category();
                cat.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
                cat.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                cat.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("createdAt")));
                cat.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("updatedAt")));
                list.add(cat);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }
    
    public Category getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("inventory_categories", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            Category cat = new Category();
            cat.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
            cat.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            cat.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("createdAt")));
            cat.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("updatedAt")));
            cursor.close();
            return cat;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public boolean existsByName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("inventory_categories", new String[]{"id"}, "name=? COLLATE NOCASE", new String[]{name.trim()}, null, null, null);
        boolean exists = (cursor != null && cursor.moveToFirst());
        if (cursor != null) cursor.close();
        return exists;
    }

    public long insert(String name) {
        if (name == null || name.trim().isEmpty()) return -1;
        name = name.trim();
        if (existsByName(name)) return -1;
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        long now = System.currentTimeMillis();
        values.put("createdAt", now);
        values.put("updatedAt", now);
        com.chida.benchmate.util.AuditHelper.populateCreateFields(values, context);
        
        try {
            return db.insertOrThrow("inventory_categories", null, values);
        } catch (Exception e) {
            return -1;
        }
    }

    public boolean update(long id, String newName) {
        if (newName == null || newName.trim().isEmpty()) return false;
        newName = newName.trim();
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Category oldCat = getById(id);
        if (oldCat == null) return false;
        
        String oldName = oldCat.getName();
        
        // If name unchanged, just return true
        if (oldName.equalsIgnoreCase(newName)) {
            // Update exact casing just in case
            if (!oldName.equals(newName)) {
                ContentValues values = new ContentValues();
                values.put("name", newName);
                values.put("updatedAt", System.currentTimeMillis());
                com.chida.benchmate.util.AuditHelper.populateUpdateFields(values, context);
                db.update("inventory_categories", values, "id=?", new String[]{String.valueOf(id)});
            }
            return true;
        }
        
        // Check duplicate
        if (existsByName(newName)) return false;
        
        db.beginTransaction();
        try {
            // Update master table
            ContentValues values = new ContentValues();
            values.put("name", newName);
            values.put("updatedAt", System.currentTimeMillis());
            com.chida.benchmate.util.AuditHelper.populateUpdateFields(values, context);
            int rows = db.update("inventory_categories", values, "id=?", new String[]{String.valueOf(id)});
            
            if (rows > 0) {
                // Rename safety: Propagate rename to all existing inventory items using this category
                ContentValues invValues = new ContentValues();
                invValues.put("category", newName);
                invValues.put("updatedAt", System.currentTimeMillis());
                invValues.put("syncStatus", 0); // Need to sync this change later
                com.chida.benchmate.util.AuditHelper.populateUpdateFields(invValues, context);
                db.update("inventory", invValues, "category=? COLLATE NOCASE", new String[]{oldName});
                db.setTransactionSuccessful();
                return true;
            }
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public int getUsageCount(String name) {
        if (name == null || name.trim().isEmpty()) return 0;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("inventory", new String[]{"COUNT(id)"}, "category=? COLLATE NOCASE", new String[]{name.trim()}, null, null, null);
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        } else if (cursor != null) {
            cursor.close();
        }
        return count;
    }

    public boolean delete(long id) {
        Category cat = getById(id);
        if (cat == null) return false;
        
        if (getUsageCount(cat.getName()) > 0) {
            return false; // Block deletion if in use
        }
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            return db.delete("inventory_categories", "id=?", new String[]{String.valueOf(id)}) > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
