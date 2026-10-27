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
import com.chida.benchmate.util.OrientationHelper;
import com.chida.benchmate.util.SensorTestHelper;

import java.util.Locale;

public class SpiritLevelActivity extends Activity implements SensorEventListener {

    private TextView txtSpiritLevelVisual;
    private TextView txtSpiritLevelData;
    private TextView txtStatus;

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private float[] gravity = new float[3];
    private boolean hasGravity = false;

    private final float ALPHA = 0.2f;
    private long lastUpdate = 0;
    private static final int UPDATE_INTERVAL_MS = 150;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spirit_level);

        txtSpiritLevelVisual = (TextView) findViewById(R.id.txtSpiritLevelVisual);
        txtSpiritLevelData = (TextView) findViewById(R.id.txtSpiritLevelData);
        txtStatus = (TextView) findViewById(R.id.txtStatus);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        SensorTestHelper.SensorInfo accelInfo = SensorTestHelper.getAccelerometerInfo(this);

        if (accelInfo.isSupported) {
            accelerometer = accelInfo.sensor;
        } else {
            txtSpiritLevelData.setText("X Tilt: --\nY Tilt: --");
            txtStatus.setText("Status:\nAccelerometer unavailable");
            txtStatus.setTextColor(Color.parseColor("#CC0000"));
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
            if (!hasGravity) {
                System.arraycopy(event.values, 0, gravity, 0, event.values.length);
                hasGravity = true;
            } else {
                gravity[0] = ALPHA * event.values[0] + (1 - ALPHA) * gravity[0];
                gravity[1] = ALPHA * event.values[1] + (1 - ALPHA) * gravity[1];
                gravity[2] = ALPHA * event.values[2] + (1 - ALPHA) * gravity[2];
            }

            long curTime = System.currentTimeMillis();
            if ((curTime - lastUpdate) > UPDATE_INTERVAL_MS) {
                lastUpdate = curTime;
                
                float norm = (float) Math.sqrt(gravity[0]*gravity[0] + gravity[1]*gravity[1] + gravity[2]*gravity[2]);
                if (norm > 0) {
                    float xTilt = (float) Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, gravity[0] / norm))));
                    float yTilt = (float) Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, gravity[1] / norm))));
                    
                    txtSpiritLevelVisual.setText(OrientationHelper.getSpiritLevelVisual(xTilt, yTilt));
                    txtSpiritLevelData.setText(String.format(Locale.US, "X Tilt: %+.1f°\nY Tilt: %+.1f°", xTilt, yTilt));
                    
                    String status = OrientationHelper.getTiltStatus(xTilt, yTilt);
                    txtStatus.setText("Status:\n" + status);
                    
                    if (status.equals("LEVEL")) {
                        txtStatus.setTextColor(Color.parseColor("#00AA00"));
                    } else if (status.equals("SLIGHTLY TILTED")) {
                        txtStatus.setTextColor(Color.parseColor("#CCAA00"));
                    } else {
                        txtStatus.setTextColor(Color.parseColor("#CC0000"));
                    }
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
