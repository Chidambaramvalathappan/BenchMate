package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.util.LocationHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LocationActivity extends Activity implements LocationListener {

    private TextView txtStatus;
    private TextView txtLatitude;
    private TextView txtLongitude;
    private TextView txtAccuracy;
    private TextView txtAltitude;
    private TextView txtSpeed;
    private TextView txtBearing;
    private TextView txtProvider;
    private TextView txtTime;

    private Button btnStartGps;
    private Button btnStopGps;
    private Button btnCopy;
    private Button btnMap;

    private LocationHelper locationHelper;
    private boolean isTracking = false;
    private Location lastLocation = null;

    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location);

        txtStatus = (TextView) findViewById(R.id.txtStatus);
        txtLatitude = (TextView) findViewById(R.id.txtLatitude);
        txtLongitude = (TextView) findViewById(R.id.txtLongitude);
        txtAccuracy = (TextView) findViewById(R.id.txtAccuracy);
        txtAltitude = (TextView) findViewById(R.id.txtAltitude);
        txtSpeed = (TextView) findViewById(R.id.txtSpeed);
        txtBearing = (TextView) findViewById(R.id.txtBearing);
        txtProvider = (TextView) findViewById(R.id.txtProvider);
        txtTime = (TextView) findViewById(R.id.txtTime);

        btnStartGps = (Button) findViewById(R.id.btnStartGps);
        btnStopGps = (Button) findViewById(R.id.btnStopGps);
        btnCopy = (Button) findViewById(R.id.btnCopy);
        btnMap = (Button) findViewById(R.id.btnMap);
        
        Button btnSaveLocation = (Button) findViewById(R.id.btnSaveLocation);
        Button btnSavedLocations = (Button) findViewById(R.id.btnSavedLocations);

        locationHelper = new LocationHelper(this);

        updateInitialStatus();

        btnStartGps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTracking();
            }
        });

        btnStopGps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTracking();
                updateInitialStatus(); // Reset status display safely
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (lastLocation != null) {
                    String coords = String.format(Locale.US, "%f, %f", lastLocation.getLatitude(), lastLocation.getLongitude());
                    ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (clipboard != null) {
                        ClipData clip = ClipData.newPlainText("Coordinates", coords);
                        clipboard.setPrimaryClip(clip);
                        Toast.makeText(LocationActivity.this, "Coordinates copied", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LocationActivity.this, "No location available", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (lastLocation != null) {
                    String uri = String.format(Locale.US, "geo:%f,%f", lastLocation.getLatitude(), lastLocation.getLongitude());
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                    try {
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(LocationActivity.this, "No map application available.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LocationActivity.this, "No location available", Toast.LENGTH_SHORT).show();
                }
            }
        });

        if (btnSaveLocation != null) {
            btnSaveLocation.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (lastLocation != null) {
                        promptSaveWaypoint();
                    } else {
                        Toast.makeText(LocationActivity.this, "No location available to save.", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        if (btnSavedLocations != null) {
            btnSavedLocations.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(LocationActivity.this, WaypointsActivity.class);
                    startActivity(intent);
                }
            });
        }
    }
    
    private void promptSaveWaypoint() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Location Name:");
        
        final android.widget.EditText input = new android.widget.EditText(this);
        builder.setView(input);
        
        builder.setPositiveButton("Save", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                String name = input.getText().toString().trim();
                if (name.isEmpty()) {
                    name = "Waypoint";
                }
                saveWaypointToDb(name);
            }
        });
        
        builder.setNegativeButton("Cancel", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        
        builder.show();
    }
    
    private void saveWaypointToDb(String name) {
        if (lastLocation == null) return;
        
        com.chida.benchmate.db.DatabaseHelper dbHelper = new com.chida.benchmate.db.DatabaseHelper(this);
        android.database.sqlite.SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        android.content.ContentValues values = new android.content.ContentValues();
        values.put("name", name);
        values.put("latitude", lastLocation.getLatitude());
        values.put("longitude", lastLocation.getLongitude());
        values.put("altitude", lastLocation.hasAltitude() ? lastLocation.getAltitude() : 0.0);
        values.put("accuracy", lastLocation.hasAccuracy() ? lastLocation.getAccuracy() : 0.0);
        values.put("createdAt", System.currentTimeMillis());
        com.chida.benchmate.util.AuditHelper.populateCreateFields(values, this);
        long id = db.insert("waypoints", null, values);
        db.close();
        
        if (id != -1) {
            Toast.makeText(this, "Saved: " + name, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save location.", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateInitialStatus() {
        locationHelper.checkProviders();
        if (!locationHelper.isAnyProviderAvailable()) {
            txtStatus.setText("Status:\nLocation unavailable on this device.");
            txtStatus.setTextColor(Color.parseColor("#CC0000"));
            btnStartGps.setEnabled(false);
        } else if (!locationHelper.isGpsAvailable() && !locationHelper.isNetworkAvailable()) {
            txtStatus.setText("Status:\nGPS is disabled. Please enable GPS.");
            txtStatus.setTextColor(Color.parseColor("#CC0000"));
        } else {
            txtStatus.setText("Status:\nReady");
            txtStatus.setTextColor(Color.parseColor("#000000"));
        }
    }

    private void startTracking() {
        locationHelper.checkProviders();
        if (!locationHelper.isAnyProviderAvailable()) {
            Toast.makeText(this, "Location unavailable", Toast.LENGTH_SHORT).show();
            return;
        }

        isTracking = true;
        btnStartGps.setEnabled(false);
        btnStopGps.setEnabled(true);
        
        txtStatus.setText("Status:\nSearching...");
        txtStatus.setTextColor(Color.parseColor("#0000CC"));

        locationHelper.startLocationUpdates(this);
    }

    private void stopTracking() {
        isTracking = false;
        btnStartGps.setEnabled(true);
        btnStopGps.setEnabled(false);
        
        locationHelper.stopLocationUpdates(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isTracking) {
            // Restore updates if they were running before pause
            locationHelper.startLocationUpdates(this);
        } else {
            updateInitialStatus();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // ALWAYS remove listeners when leaving the activity to prevent drain
        locationHelper.stopLocationUpdates(this);
    }

    @Override
    public void onLocationChanged(Location location) {
        if (location == null) return;
        
        lastLocation = location;
        
        txtStatus.setText("Status:\nFix acquired");
        txtStatus.setTextColor(Color.parseColor("#00AA00"));

        txtLatitude.setText(String.format(Locale.US, "Latitude:\n%f", location.getLatitude()));
        txtLongitude.setText(String.format(Locale.US, "Longitude:\n%f", location.getLongitude()));
        
        if (location.hasAccuracy()) {
            txtAccuracy.setText(String.format(Locale.US, "Accuracy:\n±%.1f m", location.getAccuracy()));
        } else {
            txtAccuracy.setText("Accuracy:\n--");
        }

        if (location.hasAltitude()) {
            txtAltitude.setText(String.format(Locale.US, "Altitude:\n%.1f m", location.getAltitude()));
        } else {
            txtAltitude.setText("Altitude:\n--");
        }

        if (location.hasSpeed()) {
            // Convert m/s to km/h
            float speedKmh = location.getSpeed() * 3.6f;
            txtSpeed.setText(String.format(Locale.US, "Speed:\n%.1f km/h", speedKmh));
        } else {
            txtSpeed.setText("Speed:\n--");
        }

        if (location.hasBearing()) {
            txtBearing.setText(String.format(Locale.US, "Bearing:\n%03d°", (int)location.getBearing()));
        } else {
            txtBearing.setText("Bearing:\n--");
        }

        String providerName = location.getProvider();
        if ("gps".equalsIgnoreCase(providerName)) {
            txtProvider.setText("Provider:\nGPS");
        } else if ("network".equalsIgnoreCase(providerName)) {
            txtProvider.setText("Provider:\nNetwork");
        } else {
            txtProvider.setText("Provider:\n" + providerName);
        }
        
        txtTime.setText("Time:\n" + timeFormat.format(new Date(location.getTime())));
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) { }

    @Override
    public void onProviderEnabled(String provider) {
        if (isTracking) {
            updateInitialStatus();
        }
    }

    @Override
    public void onProviderDisabled(String provider) {
        if (isTracking) {
            updateInitialStatus();
        }
    }
}
