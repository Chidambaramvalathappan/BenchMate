package com.chida.benchmate.activity;

import android.app.Activity;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chida.benchmate.R;
import com.chida.benchmate.util.CompassHelper;
import com.chida.benchmate.util.OrientationHelper;
import com.chida.benchmate.util.SensorTestHelper;

public class MotionLevelActivity extends Activity implements SensorEventListener {

    private TextView txtSpiritLevelVisual;
    private TextView txtSpiritLevelData;
    private LinearLayout layoutCompass;
    private TextView txtCompassVisual;
    private TextView txtCompassHeading;
    private TextView txtCompassUnsupported;
    private TextView txtTilt;
    private TextView txtMotion;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor magnetometer;

    private float[] gravity = new float[3];
    private float[] geomagnetic = new float[3];
    private boolean hasGravity = false;
    private boolean hasGeomagnetic = false;

    private final float ALPHA = 0.8f;
    private long lastUpdate = 0;
    private static final int UPDATE_INTERVAL_MS = 150;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_motion_level);

        txtSpiritLevelVisual = (TextView) findViewById(R.id.txtSpiritLevelVisual);
        txtSpiritLevelData = (TextView) findViewById(R.id.txtSpiritLevelData);
        layoutCompass = (LinearLayout) findViewById(R.id.layoutCompass);
        txtCompassVisual = (TextView) findViewById(R.id.txtCompassVisual);
        txtCompassHeading = (TextView) findViewById(R.id.txtCompassHeading);
        txtCompassUnsupported = (TextView) findViewById(R.id.txtCompassUnsupported);
        txtTilt = (TextView) findViewById(R.id.txtTilt);
        txtMotion = (TextView) findViewById(R.id.txtMotion);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        SensorTestHelper.SensorInfo accelInfo = SensorTestHelper.getAccelerometerInfo(this);
        SensorTestHelper.SensorInfo magInfo = SensorTestHelper.getMagneticFieldInfo(this);

        if (accelInfo.isSupported) {
            accelerometer = accelInfo.sensor;
        } else {
            txtSpiritLevelData.setText("Accelerometer required");
            txtTilt.setText("Accelerometer required");
            txtMotion.setText("UNAVAILABLE");
        }

        if (magInfo.isSupported) {
            magnetometer = magInfo.sensor;
            layoutCompass.setVisibility(View.VISIBLE);
            txtCompassUnsupported.setVisibility(View.GONE);
        } else {
            layoutCompass.setVisibility(View.GONE);
            txtCompassUnsupported.setVisibility(View.VISIBLE);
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
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            // Low-pass filter for gravity
            gravity[0] = ALPHA * gravity[0] + (1 - ALPHA) * event.values[0];
            gravity[1] = ALPHA * gravity[1] + (1 - ALPHA) * event.values[1];
            gravity[2] = ALPHA * gravity[2] + (1 - ALPHA) * event.values[2];
            hasGravity = true;

            // High-pass filter for linear acceleration (motion)
            float linearX = event.values[0] - gravity[0];
            float linearY = event.values[1] - gravity[1];
            float linearZ = event.values[2] - gravity[2];
            float magnitude = (float) Math.sqrt(linearX*linearX + linearY*linearY + linearZ*linearZ);

            long curTime = System.currentTimeMillis();
            if ((curTime - lastUpdate) > UPDATE_INTERVAL_MS) {
                lastUpdate = curTime;
                
                // Motion
                txtMotion.setText(OrientationHelper.getMotionLevel(magnitude));

                // Tilt / Level Math
                // gravity[0] is X (pitch), gravity[1] is Y (roll), gravity[2] is Z
                float norm = (float) Math.sqrt(gravity[0]*gravity[0] + gravity[1]*gravity[1] + gravity[2]*gravity[2]);
                if (norm > 0) {
                    float xTilt = (float) Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, gravity[0] / norm))));
                    float yTilt = (float) Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, gravity[1] / norm))));
                    float zTilt = (float) Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, gravity[2] / norm))));

                    // Spirit Level
                    txtSpiritLevelVisual.setText(OrientationHelper.getSpiritLevelVisual(xTilt, yTilt));
                    txtSpiritLevelData.setText(String.format("X Tilt: %+.1f°\nY Tilt: %+.1f°\n\nStatus: %s", 
                            xTilt, yTilt, OrientationHelper.getTiltStatus(xTilt, yTilt)));

                    // Overall Tilt
                    txtTilt.setText(String.format("Phone Tilt\n\nX: %+.1f°\nY: %+.1f°\nZ: %+.1f°\n\nStatus: %s",
                            xTilt, yTilt, zTilt, OrientationHelper.getTiltStatus(xTilt, yTilt)));
                }
                
                // Compass updates (if magnetometer exists)
                updateCompass();
            }
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            geomagnetic[0] = event.values[0];
            geomagnetic[1] = event.values[1];
            geomagnetic[2] = event.values[2];
            hasGeomagnetic = true;
        }
    }

    private void updateCompass() {
        if (hasGravity && hasGeomagnetic) {
            float[] R = new float[9];
            float[] I = new float[9];
            if (SensorManager.getRotationMatrix(R, I, gravity, geomagnetic)) {
                float[] outR = new float[9];
                if (Math.abs(gravity[1]) > Math.abs(gravity[2])) {
                    SensorManager.remapCoordinateSystem(R, SensorManager.AXIS_X, 131, outR);
                } else {
                    System.arraycopy(R, 0, outR, 0, R.length);
                }

                float[] orientation = new float[3];
                SensorManager.getOrientation(outR, orientation);
                
                float azimuthInRadians = orientation[0];
                float azimuthInDegrees = (float) Math.toDegrees(azimuthInRadians);

                txtCompassVisual.setText(CompassHelper.generateCompassVisual(azimuthInDegrees));
                txtCompassHeading.setText(String.format("Heading: %d° %s", 
                        (int)((azimuthInDegrees + 360) % 360), 
                        CompassHelper.getHeadingString(azimuthInDegrees)));
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Ignore
    }
}
