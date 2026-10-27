package com.chida.benchmate.activity;

import android.app.Activity;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.util.LocationHelper;

import java.util.Locale;

public class TripActivity extends Activity implements LocationListener {

    private TextView txtStatus;
    private TextView txtDistance;
    private TextView txtCurrentSpeed;
    private TextView txtMaxSpeed;
    private TextView txtAvgSpeed;
    private TextView txtDuration;
    private TextView txtAccuracy;
    private TextView txtProvider;
    private TextView txtHeading;

    private Button btnStartTrip;
    private Button btnStopTrip;
    private Button btnResetTrip;

    private LocationHelper locationHelper;
    private boolean isTracking = false;
    
    private Location lastLocation = null;
    private float totalDistanceMeters = 0f;
    private float maxSpeedKmh = 0f;
    
    private long tripStartTime = 0;
    private long elapsedMillis = 0; // if paused, we'd add to this
    
    private Handler timerHandler = new Handler();
    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isTracking) {
                updateDurationUI();
                updateAverageSpeedUI();
                timerHandler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip);

        txtStatus = (TextView) findViewById(R.id.txtStatus);
        txtDistance = (TextView) findViewById(R.id.txtDistance);
        txtCurrentSpeed = (TextView) findViewById(R.id.txtCurrentSpeed);
        txtMaxSpeed = (TextView) findViewById(R.id.txtMaxSpeed);
        txtAvgSpeed = (TextView) findViewById(R.id.txtAvgSpeed);
        txtDuration = (TextView) findViewById(R.id.txtDuration);
        txtAccuracy = (TextView) findViewById(R.id.txtAccuracy);
        txtProvider = (TextView) findViewById(R.id.txtProvider);
        txtHeading = (TextView) findViewById(R.id.txtHeading);

        btnStartTrip = (Button) findViewById(R.id.btnStartTrip);
        btnStopTrip = (Button) findViewById(R.id.btnStopTrip);
        btnResetTrip = (Button) findViewById(R.id.btnResetTrip);

        locationHelper = new LocationHelper(this);

        btnStartTrip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTrip();
            }
        });

        btnStopTrip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTrip();
            }
        });

        btnResetTrip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetTrip();
            }
        });
        
        updateUI();
    }

    private void startTrip() {
        locationHelper.checkProviders();
        if (!locationHelper.isAnyProviderAvailable()) {
            Toast.makeText(this, "Location unavailable", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isTracking && tripStartTime == 0) {
            tripStartTime = System.currentTimeMillis();
        } else if (!isTracking && tripStartTime != 0) {
            // resuming from pause
            tripStartTime = System.currentTimeMillis() - elapsedMillis;
        }
        
        isTracking = true;
        btnStartTrip.setEnabled(false);
        btnStopTrip.setEnabled(true);
        
        txtStatus.setText("Status:\nRunning");
        txtStatus.setTextColor(Color.parseColor("#00AA00"));

        locationHelper.startLocationUpdates(this);
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void stopTrip() {
        isTracking = false;
        btnStartTrip.setEnabled(true);
        btnStopTrip.setEnabled(false);
        
        txtStatus.setText("Status:\nStopped");
        txtStatus.setTextColor(Color.parseColor("#CC0000"));

        locationHelper.stopLocationUpdates(this);
        timerHandler.removeCallbacks(timerRunnable);
        
        if (tripStartTime != 0) {
            elapsedMillis = System.currentTimeMillis() - tripStartTime;
        }
    }
    
    private void resetTrip() {
        if (isTracking) {
            stopTrip();
        }
        lastLocation = null;
        totalDistanceMeters = 0f;
        maxSpeedKmh = 0f;
        tripStartTime = 0;
        elapsedMillis = 0;
        
        updateUI();
        txtAccuracy.setText("GPS Accuracy:\n-- m");
        txtProvider.setText("Provider:\n--");
        txtHeading.setText("Heading:\n--°");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isTracking) {
            // Restore updates if they were running before pause
            locationHelper.startLocationUpdates(this);
            timerHandler.postDelayed(timerRunnable, 1000);
            
            // Adjust start time so paused time isn't counted in average speed
            // If the activity was fully stopped, elapsedMillis holds the active duration.
            // On resume, we shift tripStartTime to match.
            if (tripStartTime != 0) {
                 tripStartTime = System.currentTimeMillis() - elapsedMillis;
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Always stop hardware updates
        locationHelper.stopLocationUpdates(this);
        timerHandler.removeCallbacks(timerRunnable);
        
        if (isTracking && tripStartTime != 0) {
            elapsedMillis = System.currentTimeMillis() - tripStartTime;
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        if (location == null) return;
        
        // Ignore wildly inaccurate fixes
        if (location.hasAccuracy() && location.getAccuracy() > 50) {
            return;
        }
        
        if (lastLocation != null) {
            float distance = lastLocation.distanceTo(location);
            // Ignore noise (e.g., jumping 1 meter back and forth)
            if (distance > 2.0f) {
                totalDistanceMeters += distance;
                lastLocation = location;
            }
        } else {
            lastLocation = location;
        }

        if (location.hasSpeed()) {
            float speedKmh = location.getSpeed() * 3.6f;
            txtCurrentSpeed.setText(String.format(Locale.US, "Current Speed:\n%.1f km/h", speedKmh));
            if (speedKmh > maxSpeedKmh) {
                maxSpeedKmh = speedKmh;
            }
        } else {
            txtCurrentSpeed.setText("Current Speed:\n--");
        }

        if (location.hasAccuracy()) {
            txtAccuracy.setText(String.format(Locale.US, "GPS Accuracy:\n±%.1f m", location.getAccuracy()));
        } else {
            txtAccuracy.setText("GPS Accuracy:\n--");
        }

        if (location.hasBearing()) {
            txtHeading.setText(String.format(Locale.US, "Heading:\n%03d°", (int)location.getBearing()));
        } else {
            txtHeading.setText("Heading:\n--");
        }

        String providerName = location.getProvider();
        if ("gps".equalsIgnoreCase(providerName)) {
            txtProvider.setText("Provider:\nGPS");
        } else if ("network".equalsIgnoreCase(providerName)) {
            txtProvider.setText("Provider:\nNetwork");
        } else {
            txtProvider.setText("Provider:\n" + providerName);
        }
        
        updateUI();
    }
    
    private void updateDurationUI() {
        long currentElapsed = elapsedMillis;
        if (isTracking && tripStartTime != 0) {
            currentElapsed = System.currentTimeMillis() - tripStartTime;
        }
        
        int seconds = (int) (currentElapsed / 1000) % 60;
        int minutes = (int) ((currentElapsed / (1000 * 60)) % 60);
        int hours = (int) ((currentElapsed / (1000 * 60 * 60)));
        
        txtDuration.setText(String.format(Locale.US, "Duration:\n%02d:%02d:%02d", hours, minutes, seconds));
    }
    
    private void updateAverageSpeedUI() {
        long currentElapsed = elapsedMillis;
        if (isTracking && tripStartTime != 0) {
            currentElapsed = System.currentTimeMillis() - tripStartTime;
        }
        
        if (currentElapsed > 0) {
            float hours = currentElapsed / (1000f * 60f * 60f);
            float avgSpeed = (totalDistanceMeters / 1000f) / hours;
            txtAvgSpeed.setText(String.format(Locale.US, "Average Speed:\n%.1f km/h", avgSpeed));
        }
    }
    
    private void updateUI() {
        float distanceKm = totalDistanceMeters / 1000f;
        txtDistance.setText(String.format(Locale.US, "Distance:\n%.2f km", distanceKm));
        txtMaxSpeed.setText(String.format(Locale.US, "Maximum Speed:\n%.1f km/h", maxSpeedKmh));
        
        if (!isTracking) {
            txtCurrentSpeed.setText("Current Speed:\n0.0 km/h");
        }
        
        updateDurationUI();
        updateAverageSpeedUI();
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) { }

    @Override
    public void onProviderEnabled(String provider) { }

    @Override
    public void onProviderDisabled(String provider) { }
}
