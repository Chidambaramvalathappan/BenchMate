package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.DatabaseHelper;

public class CircuitNoteEditActivity extends Activity {

    private EditText editNoteTitle;
    private EditText editNoteContent;
    private Button btnDelete;
    
    private DatabaseHelper dbHelper;
    private long noteId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_circuit_note_edit);

        editNoteTitle = (EditText) findViewById(R.id.editNoteTitle);
        editNoteContent = (EditText) findViewById(R.id.editNoteContent);
        
        Button btnSave = (Button) findViewById(R.id.btnSave);
        btnDelete = (Button) findViewById(R.id.btnDelete);

        dbHelper = new DatabaseHelper(this);

        if (getIntent().hasExtra("NOTE_ID")) {
            noteId = getIntent().getLongExtra("NOTE_ID", -1);
            if (noteId != -1) {
                loadNoteData();
            }
        } else {
            btnDelete.setVisibility(View.GONE);
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    saveNote();
                }
            });
        }
        
        if (btnDelete != null) {
            btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deleteNote();
                }
            });
        }
    }

    private void loadNoteData() {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query("circuit_notes", 
                    new String[]{"title", "note"}, 
                    "id = ?", new String[]{String.valueOf(noteId)}, null, null, null);
                    
            if (cursor.moveToFirst()) {
                editNoteTitle.setText(cursor.getString(0));
                editNoteContent.setText(cursor.getString(1));
            }
            cursor.close();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading note", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveNote() {
        String title = editNoteTitle.getText().toString().trim();
        if (title.isEmpty()) {
            title = "Untitled Note";
        }
        
        String content = editNoteContent.getText().toString().trim();
        
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("title", title);
            values.put("note", content);
            values.put("updatedAt", System.currentTimeMillis());
            
            if (noteId == -1) {
                values.put("createdAt", System.currentTimeMillis());
                com.chida.benchmate.util.AuditHelper.populateCreateFields(values, CircuitNoteEditActivity.this);
                db.insert("circuit_notes", null, values);
            } else {
                com.chida.benchmate.util.AuditHelper.populateUpdateFields(values, CircuitNoteEditActivity.this);
                db.update("circuit_notes", values, "id = ?", new String[]{String.valueOf(noteId)});
            }
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Error saving note", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteNote() {
        new AlertDialog.Builder(this)
            .setTitle("Delete Note")
            .setMessage("Are you sure you want to delete this note?")
            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    try {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.delete("circuit_notes", "id = ?", new String[]{String.valueOf(noteId)});
                        finish();
                    } catch (Exception e) {
                        Toast.makeText(CircuitNoteEditActivity.this, "Error deleting note", Toast.LENGTH_SHORT).show();
                    }
                }
            })
            .setNegativeButton("No", null)
            .show();
    }
}
