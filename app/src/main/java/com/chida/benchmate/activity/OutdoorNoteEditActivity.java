package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.DatabaseHelper;

import java.util.Locale;

public class OutdoorNoteEditActivity extends Activity implements LocationListener {

    private EditText editTitle;
    private EditText editNote;
    private TextView txtLocation;
    private Button btnDelete;
    
    private DatabaseHelper dbHelper;
    private long noteId = -1;
    
    private Double savedLat = null;
    private Double savedLon = null;

    private LocationManager locationManager;
    private Location currentLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_edit);

        editTitle = (EditText) findViewById(R.id.editTitle);
        editNote = (EditText) findViewById(R.id.editNote);
        txtLocation = (TextView) findViewById(R.id.txtLocation);
        
        Button btnAddLocation = (Button) findViewById(R.id.btnAddLocation);
        Button btnSave = (Button) findViewById(R.id.btnSave);
        btnDelete = (Button) findViewById(R.id.btnDelete);

        dbHelper = new DatabaseHelper(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        if (getIntent().hasExtra("NOTE_ID")) {
            noteId = getIntent().getLongExtra("NOTE_ID", -1);
            if (noteId != -1) {
                loadNoteData();
            }
        } else {
            btnDelete.setVisibility(View.GONE);
        }

        if (btnAddLocation != null) {
            btnAddLocation.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (currentLocation != null) {
                        savedLat = currentLocation.getLatitude();
                        savedLon = currentLocation.getLongitude();
                        updateLocationUI();
                        Toast.makeText(OutdoorNoteEditActivity.this, "GPS attached", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(OutdoorNoteEditActivity.this, "No GPS fix available", Toast.LENGTH_SHORT).show();
                    }
                }
            });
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
            Cursor cursor = db.query("outdoor_notes", 
                    new String[]{"title", "note", "latitude", "longitude"}, 
                    "id = ?", new String[]{String.valueOf(noteId)}, null, null, null);
                    
            if (cursor.moveToFirst()) {
                editTitle.setText(cursor.getString(0));
                editNote.setText(cursor.getString(1));
                
                if (!cursor.isNull(2) && !cursor.isNull(3)) {
                    savedLat = cursor.getDouble(2);
                    savedLon = cursor.getDouble(3);
                }
                updateLocationUI();
            }
            cursor.close();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading note", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateLocationUI() {
        if (savedLat != null && savedLon != null) {
            txtLocation.setText(String.format(Locale.US, "Location: %.5f, %.5f", savedLat, savedLon));
        } else {
            txtLocation.setText("Location: None");
        }
    }

    private void saveNote() {
        String title = editTitle.getText().toString().trim();
        if (title.isEmpty()) {
            title = "Untitled Note";
        }
        
        String note = editNote.getText().toString().trim();
        
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("title", title);
            values.put("note", note);
            if (savedLat != null && savedLon != null) {
                values.put("latitude", savedLat);
                values.put("longitude", savedLon);
            }
            
            if (noteId == -1) {
                values.put("createdAt", System.currentTimeMillis());
                com.chida.benchmate.util.AuditHelper.populateCreateFields(values, OutdoorNoteEditActivity.this);
                db.insert("outdoor_notes", null, values);
            } else {
                com.chida.benchmate.util.AuditHelper.populateUpdateFields(values, OutdoorNoteEditActivity.this);
                db.update("outdoor_notes", values, "id = ?", new String[]{String.valueOf(noteId)});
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
                        db.delete("outdoor_notes", "id = ?", new String[]{String.valueOf(noteId)});
                        finish();
                    } catch (Exception e) {
                        Toast.makeText(OutdoorNoteEditActivity.this, "Error deleting note", Toast.LENGTH_SHORT).show();
                    }
                }
            })
            .setNegativeButton("No", null)
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (locationManager != null) {
            try {
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000, 2, this);
                } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000, 2, this);
                }
            } catch (SecurityException e) {
                // Ignore
            } catch (Exception e) {
                // Ignore
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (locationManager != null) {
            try {
                locationManager.removeUpdates(this);
            } catch (SecurityException e) {
                // Ignore
            }
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        currentLocation = location;
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {}

    @Override
    public void onProviderEnabled(String provider) {}

    @Override
    public void onProviderDisabled(String provider) {}
}
