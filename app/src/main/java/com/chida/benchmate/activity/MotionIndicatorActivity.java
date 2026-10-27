package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.util.SensorTestHelper;

public class MotionIndicatorActivity extends Activity implements SensorEventListener {

    private TextView txtMotion;
    private SensorManager sensorManager;
    private Sensor accelerometer;

    private float[] gravity = new float[3];
    private boolean hasGravity = false;

    private final float ALPHA = 0.8f;
    private long lastUpdate = 0;
    private static final int UPDATE_INTERVAL_MS = 150;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_motion);

        txtMotion = (TextView) findViewById(R.id.txtMotion);
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        SensorTestHelper.SensorInfo accelInfo = SensorTestHelper.getAccelerometerInfo(this);

        if (accelInfo.isSupported) {
            accelerometer = accelInfo.sensor;
        } else {
            txtMotion.setText("UNAVAILABLE");
            txtMotion.setTextColor(Color.parseColor("#CC0000"));
            Toast.makeText(this, "Accelerometer unavailable on this device.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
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
            // Low-pass filter for gravity to isolate linear acceleration
            if (!hasGravity) {
                System.arraycopy(event.values, 0, gravity, 0, event.values.length);
                hasGravity = true;
            } else {
                gravity[0] = ALPHA * gravity[0] + (1 - ALPHA) * event.values[0];
                gravity[1] = ALPHA * gravity[1] + (1 - ALPHA) * event.values[1];
                gravity[2] = ALPHA * gravity[2] + (1 - ALPHA) * event.values[2];
            }

            // High-pass filter for linear acceleration (motion)
            float linearX = event.values[0] - gravity[0];
            float linearY = event.values[1] - gravity[1];
            float linearZ = event.values[2] - gravity[2];
            float magnitude = (float) Math.sqrt(linearX*linearX + linearY*linearY + linearZ*linearZ);

            long curTime = System.currentTimeMillis();
            if ((curTime - lastUpdate) > UPDATE_INTERVAL_MS) {
                lastUpdate = curTime;
                
                String status;
                if (magnitude < 0.3f) {
                    status = "STATIONARY";
                    txtMotion.setTextColor(Color.parseColor("#888888"));
                } else if (magnitude < 2.0f) {
                    status = "LOW MOTION";
                    txtMotion.setTextColor(Color.parseColor("#00AA00"));
                } else if (magnitude < 5.0f) {
                    status = "MOVING";
                    txtMotion.setTextColor(Color.parseColor("#0000CC"));
                } else {
                    status = "HIGH MOTION";
                    txtMotion.setTextColor(Color.parseColor("#CC0000"));
                }
                
                txtMotion.setText(status);
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
