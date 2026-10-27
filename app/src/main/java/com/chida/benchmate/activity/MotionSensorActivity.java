package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.chida.benchmate.R;
import com.chida.benchmate.util.SensorTestHelper;

public class MotionSensorActivity extends Activity implements SensorEventListener {

    private TextView txtOrientation;
    private TextView txtAccelStatus;
    private TextView txtAccelLive;
    private TextView txtAccelDetails;
    private TextView txtGyroStatus;
    private TextView txtGyroLive;
    private TextView txtGyroDetails;
    private Button btnStartTest;
    private Button btnStopTest;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor gyroscope;
    private boolean isTesting = false;

    // Rate limiting updates
    private long lastAccelUpdate = 0;
    private long lastGyroUpdate = 0;
    private static final int UPDATE_INTERVAL_MS = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_motion_sensor);

        txtOrientation = (TextView) findViewById(R.id.txtOrientation);
        txtAccelStatus = (TextView) findViewById(R.id.txtAccelStatus);
        txtAccelLive = (TextView) findViewById(R.id.txtAccelLive);
        txtAccelDetails = (TextView) findViewById(R.id.txtAccelDetails);
        txtGyroStatus = (TextView) findViewById(R.id.txtGyroStatus);
        txtGyroLive = (TextView) findViewById(R.id.txtGyroLive);
        txtGyroDetails = (TextView) findViewById(R.id.txtGyroDetails);
        btnStartTest = (Button) findViewById(R.id.btnStartTest);
        btnStopTest = (Button) findViewById(R.id.btnStopTest);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        initSensors();

        btnStartTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTesting();
            }
        });

        btnStopTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTesting();
            }
        });
    }

    private void initSensors() {
        SensorTestHelper.SensorInfo accelInfo = SensorTestHelper.getAccelerometerInfo(this);
        txtAccelStatus.setText(accelInfo.status);
        txtAccelDetails.setText(accelInfo.details);
        if (accelInfo.isSupported) {
            accelerometer = accelInfo.sensor;
        }

        SensorTestHelper.SensorInfo gyroInfo = SensorTestHelper.getGyroscopeInfo(this);
        txtGyroStatus.setText(gyroInfo.status);
        txtGyroDetails.setText(gyroInfo.details);
        if (gyroInfo.isSupported) {
            gyroscope = gyroInfo.sensor;
        }

        if (accelerometer == null && gyroscope == null) {
            btnStartTest.setEnabled(false);
            txtOrientation.setText("Sensors missing");
        }
    }

    private void startTesting() {
        if (isTesting) return;
        isTesting = true;

        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
        if (gyroscope != null) {
            sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_UI);
        }

        btnStartTest.setEnabled(false);
        btnStopTest.setEnabled(true);
    }

    private void stopTesting() {
        if (!isTesting) return;
        isTesting = false;

        sensorManager.unregisterListener(this);

        btnStartTest.setEnabled(true);
        btnStopTest.setEnabled(false);
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopTesting();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        long curTime = System.currentTimeMillis();

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            if ((curTime - lastAccelUpdate) > UPDATE_INTERVAL_MS) {
                lastAccelUpdate = curTime;
                
                float x = event.values[0];
                float y = event.values[1];
                float z = event.values[2];
                
                txtAccelLive.setText(String.format("X: %.2f m/s²\nY: %.2f m/s²\nZ: %.2f m/s²", x, y, z));
                
                // Simple orientation logic based on gravity vector
                String orientation = "Moving";
                float absX = Math.abs(x);
                float absY = Math.abs(y);
                float absZ = Math.abs(z);
                
                // Check if device is relatively still
                float totalGravity = (float) Math.sqrt(x*x + y*y + z*z);
                if (totalGravity > 8.0f && totalGravity < 11.5f) {
                    if (absZ > 8.5f) {
                        orientation = z > 0 ? "Flat (Face Up)" : "Flat (Face Down)";
                    } else if (absY > 8.5f) {
                        orientation = y > 0 ? "Standing (Portrait)" : "Upside Down";
                    } else if (absX > 8.5f) {
                        orientation = x > 0 ? "Landscape (Left)" : "Landscape (Right)";
                    } else {
                        orientation = "Tilted";
                    }
                }
                txtOrientation.setText(orientation);
            }
        } else if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            if ((curTime - lastGyroUpdate) > UPDATE_INTERVAL_MS) {
                lastGyroUpdate = curTime;
                txtGyroLive.setText(String.format("X: %.2f rad/s\nY: %.2f rad/s\nZ: %.2f rad/s", event.values[0], event.values[1], event.values[2]));
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Ignore
    }
}
