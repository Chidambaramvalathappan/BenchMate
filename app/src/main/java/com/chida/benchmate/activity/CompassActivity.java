package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.TextView;

import com.chida.benchmate.R;
import com.chida.benchmate.util.CompassHelper;
import com.chida.benchmate.util.SensorTestHelper;

import java.util.Locale;

public class CompassActivity extends Activity implements SensorEventListener, LocationListener {

    private TextView txtCompassStatus;
    private TextView txtHeading;
    private TextView txtDirection;
    private TextView txtCompassVisual;
    private TextView txtGpsBearing;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor magnetometer;
    private LocationManager locationManager;

    private float[] gravity = new float[3];
    private float[] geomagnetic = new float[3];
    private boolean hasGravity = false;
    private boolean hasGeomagnetic = false;

    private long lastUiUpdateTime = 0;
    private static final int UI_UPDATE_INTERVAL_MS = 250; // Update 4 times a second

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compass);

        txtCompassStatus = (TextView) findViewById(R.id.txtCompassStatus);
        txtHeading = (TextView) findViewById(R.id.txtHeading);
        txtDirection = (TextView) findViewById(R.id.txtDirection);
        txtCompassVisual = (TextView) findViewById(R.id.txtCompassVisual);
        txtGpsBearing = (TextView) findViewById(R.id.txtGpsBearing);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        
        boolean hasAccel = SensorTestHelper.getAccelerometerInfo(this).isSupported;
        boolean hasMag = SensorTestHelper.getMagneticFieldInfo(this).isSupported;

        if (hasAccel && hasMag) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
            txtCompassStatus.setText("Status:\nCompass available");
            txtCompassStatus.setTextColor(Color.parseColor("#00AA00"));
        } else {
            txtCompassStatus.setText("Status:\nCompass unavailable on this device.");
            txtCompassStatus.setTextColor(Color.parseColor("#CC0000"));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
        if (magnetometer != null) {
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);
        }
        
        // Listen to PASSIVE_PROVIDER to get bearing without turning on GPS
        if (locationManager != null) {
            try {
                if (locationManager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 1000, 1, this);
                }
                
                // Fetch last known to pre-fill
                Location lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (lastKnown != null && lastKnown.hasBearing()) {
                    txtGpsBearing.setText(String.format(Locale.US, "GPS Bearing:\n%03d°", (int)lastKnown.getBearing()));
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
        sensorManager.unregisterListener(this);
        if (locationManager != null) {
            try {
                locationManager.removeUpdates(this);
            } catch (SecurityException e) {
                // Ignore
            }
        }
    }

    private final float ALPHA = 0.2f;

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            if (!hasGravity) {
                System.arraycopy(event.values, 0, gravity, 0, event.values.length);
                hasGravity = true;
            } else {
                gravity[0] = ALPHA * event.values[0] + (1 - ALPHA) * gravity[0];
                gravity[1] = ALPHA * event.values[1] + (1 - ALPHA) * gravity[1];
                gravity[2] = ALPHA * event.values[2] + (1 - ALPHA) * gravity[2];
            }
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            if (!hasGeomagnetic) {
                System.arraycopy(event.values, 0, geomagnetic, 0, event.values.length);
                hasGeomagnetic = true;
            } else {
                geomagnetic[0] = ALPHA * event.values[0] + (1 - ALPHA) * geomagnetic[0];
                geomagnetic[1] = ALPHA * event.values[1] + (1 - ALPHA) * geomagnetic[1];
                geomagnetic[2] = ALPHA * event.values[2] + (1 - ALPHA) * geomagnetic[2];
            }
            
            // Check for unreliable accuracy
            if (event.accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE || event.accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
                txtCompassStatus.setText("Status:\nCompass accuracy is low.\nMove the phone in a figure-8 pattern.");
                txtCompassStatus.setTextColor(Color.parseColor("#CCAA00"));
            } else if (txtCompassStatus.getText().toString().contains("low")) {
                txtCompassStatus.setText("Status:\nCompass available");
                txtCompassStatus.setTextColor(Color.parseColor("#00AA00"));
            }
        }

        if (hasGravity && hasGeomagnetic) {
            long now = System.currentTimeMillis();
            if (now - lastUiUpdateTime > UI_UPDATE_INTERVAL_MS) {
                lastUiUpdateTime = now;
                updateCompassUI();
            }
        }
    }

    private void updateCompassUI() {
        float[] R = new float[9];
        float[] I = new float[9];
        if (SensorManager.getRotationMatrix(R, I, gravity, geomagnetic)) {
            float[] outR = new float[9];
            
            // If the device is held mostly upright, remap coordinates so the compass works 
            // pointing the back of the device forward.
            if (Math.abs(gravity[1]) > Math.abs(gravity[2])) {
                // AXIS_MINUS_Z is 131
                SensorManager.remapCoordinateSystem(R, SensorManager.AXIS_X, 131, outR);
            } else {
                System.arraycopy(R, 0, outR, 0, R.length);
            }

            float[] orientation = new float[3];
            SensorManager.getOrientation(outR, orientation);
            
            float azimuthInRadians = orientation[0];
            float azimuthInDegrees = (float) (Math.toDegrees(azimuthInRadians) + 360) % 360;
            
            txtHeading.setText(String.format(Locale.US, "Heading:\n%03d°", (int)azimuthInDegrees));
            txtDirection.setText("Direction:\n" + CompassHelper.getHeadingString(azimuthInDegrees));
            txtCompassVisual.setText(CompassHelper.generateCompassVisual(azimuthInDegrees));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    public void onLocationChanged(Location location) {
        if (location != null && location.hasBearing()) {
            txtGpsBearing.setText(String.format(Locale.US, "GPS Bearing:\n%03d°", (int)location.getBearing()));
        }
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) { }

    @Override
    public void onProviderEnabled(String provider) { }

    @Override
    public void onProviderDisabled(String provider) { }
}
