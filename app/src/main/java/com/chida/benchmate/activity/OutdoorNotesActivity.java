package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.DatabaseHelper;

public class OutdoorNotesActivity extends Activity {

    private ListView lstNotes;
    private DatabaseHelper dbHelper;
    private SimpleCursorAdapter adapter;
    private Cursor cursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outdoor_notes);

        lstNotes = (ListView) findViewById(R.id.lstNotes);
        Button btnAddNote = (Button) findViewById(R.id.btnAddNote);

        dbHelper = new DatabaseHelper(this);

        if (btnAddNote != null) {
            btnAddNote.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(OutdoorNotesActivity.this, OutdoorNoteEditActivity.class);
                    startActivity(intent);
                }
            });
        }

        lstNotes.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(OutdoorNotesActivity.this, OutdoorNoteEditActivity.class);
                intent.putExtra("NOTE_ID", id);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }

    private void loadNotes() {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            cursor = db.query("outdoor_notes", 
                    new String[]{"id AS _id", "title", "createdAt"}, 
                    null, null, null, null, "createdAt DESC");

            if (adapter == null) {
                adapter = new SimpleCursorAdapter(
                        this,
                        android.R.layout.simple_list_item_2,
                        cursor,
                        new String[]{"title", "createdAt"},
                        new int[]{android.R.id.text1, android.R.id.text2},
                        0);
                
                adapter.setViewBinder(new SimpleCursorAdapter.ViewBinder() {
                    @Override
                    public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
                        if (columnIndex == cursor.getColumnIndex("createdAt")) {
                            long time = cursor.getLong(columnIndex);
                            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US);
                            ((android.widget.TextView) view).setText(sdf.format(new java.util.Date(time)));
                            return true;
                        }
                        return false;
                    }
                });
                
                lstNotes.setAdapter(adapter);
            } else {
                adapter.changeCursor(cursor);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Failed to load notes", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cursor != null && !cursor.isClosed()) {
            cursor.close();
        }
    }
}
