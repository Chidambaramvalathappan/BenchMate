package com.chida.benchmate.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.chida.benchmate.model.ProjectPart;

import java.util.ArrayList;
import java.util.List;

public class ProjectPartRepository {

    private DatabaseHelper dbHelper;
    private Context context;

    public ProjectPartRepository(Context context) {
        this.context = context.getApplicationContext();
        dbHelper = new DatabaseHelper(this.context);
    }

    /**
     * Safely adds a new ProjectPart relationship.
     * Validates that both projectId and inventoryId exist.
     * Prevents duplicate entries due to UNIQUE constraint in DB or explicit check.
     *
     * @return inserted row ID or -1 on failure
     */
    public long addProjectPart(ProjectPart part) {
        if (part.getQuantityRequired() < 1) {
            return -1; // Invalid quantity
        }
        if (part.getQuantityUsed() < 0) {
            return -1; // Invalid used quantity
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // 1. Validate project exists
        Cursor projCursor = db.query("projects", new String[]{"id"}, "id=?", new String[]{String.valueOf(part.getProjectId())}, null, null, null);
        if (projCursor == null || !projCursor.moveToFirst()) {
            if (projCursor != null) projCursor.close();
            return -1; // Project does not exist
        }
        projCursor.close();

        // 2. Validate inventory exists
        Cursor invCursor = db.query("inventory", new String[]{"id"}, "id=?", new String[]{String.valueOf(part.getInventoryId())}, null, null, null);
        if (invCursor == null || !invCursor.moveToFirst()) {
            if (invCursor != null) invCursor.close();
            return -1; // Inventory item does not exist
        }
        invCursor.close();
        
        // 3. Validate relationship doesn't already exist
        Cursor existingCursor = db.query("project_parts", new String[]{"id"}, "projectId=? AND inventoryId=?", 
                new String[]{String.valueOf(part.getProjectId()), String.valueOf(part.getInventoryId())}, null, null, null);
        if (existingCursor != null && existingCursor.moveToFirst()) {
            existingCursor.close();
            return -1; // Duplicate relationship exists
        }
        if (existingCursor != null) existingCursor.close();

        ContentValues values = new ContentValues();
        values.put("projectId", part.getProjectId());
        values.put("inventoryId", part.getInventoryId());
        values.put("quantityRequired", part.getQuantityRequired());
        values.put("quantityUsed", part.getQuantityUsed());
        values.put("notes", part.getNotes() == null ? "" : part.getNotes());
        
        long now = System.currentTimeMillis();
        values.put("createdAt", now);
        values.put("updatedAt", now);
        com.chida.benchmate.util.AuditHelper.populateCreateFields(values, context);

        try {
            return db.insertOrThrow("project_parts", null, values);
        } catch (Exception e) {
            return -1;
        }
    }

    public List<ProjectPart> getPartsForProject(long projectId) {
        List<ProjectPart> parts = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("project_parts", null, "projectId=?", new String[]{String.valueOf(projectId)}, null, null, "createdAt ASC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                parts.add(cursorToProjectPart(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return parts;
    }

    public List<ProjectPart> getProjectsForInventoryItem(long inventoryId) {
        List<ProjectPart> projects = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("project_parts", null, "inventoryId=?", new String[]{String.valueOf(inventoryId)}, null, null, "createdAt ASC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                projects.add(cursorToProjectPart(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return projects;
    }

    public ProjectPart getProjectPart(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("project_parts", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            ProjectPart part = cursorToProjectPart(cursor);
            cursor.close();
            return part;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public boolean updateProjectPart(ProjectPart part) {
        if (part.getQuantityRequired() < 1) {
            return false;
        }
        if (part.getQuantityUsed() < 0) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("quantityRequired", part.getQuantityRequired());
        values.put("quantityUsed", part.getQuantityUsed());
        values.put("notes", part.getNotes() == null ? "" : part.getNotes());
        values.put("updatedAt", System.currentTimeMillis());

        try {            com.chida.benchmate.util.AuditHelper.populateUpdateFields(values, context);
            int rows = db.update("project_parts", values, "id=?", new String[]{String.valueOf(part.getId())});
            return rows > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean deleteProjectPart(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            int rows = db.delete("project_parts", "id=?", new String[]{String.valueOf(id)});
            return rows > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private ProjectPart cursorToProjectPart(Cursor cursor) {
        ProjectPart part = new ProjectPart();
        part.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        part.setProjectId(cursor.getLong(cursor.getColumnIndexOrThrow("projectId")));
        part.setInventoryId(cursor.getLong(cursor.getColumnIndexOrThrow("inventoryId")));
        part.setQuantityRequired(cursor.getDouble(cursor.getColumnIndexOrThrow("quantityRequired")));
        part.setQuantityUsed(cursor.getDouble(cursor.getColumnIndexOrThrow("quantityUsed")));
        part.setNotes(cursor.getString(cursor.getColumnIndexOrThrow("notes")));
        part.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("createdAt")));
        part.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("updatedAt")));
        return part;
    }
}
