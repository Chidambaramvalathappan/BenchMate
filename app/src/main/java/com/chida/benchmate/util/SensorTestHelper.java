package com.chida.benchmate.util;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;

public class SensorTestHelper {

    public static class SensorInfo {
        public boolean isSupported = false;
        public String status = "Not supported";
        public String details = "N/A";
        public Sensor sensor = null;
    }

    public static SensorInfo getAccelerometerInfo(Context context) {
        return getSensorInfo(context, Sensor.TYPE_ACCELEROMETER);
    }

    public static SensorInfo getGyroscopeInfo(Context context) {
        return getSensorInfo(context, Sensor.TYPE_GYROSCOPE);
    }

    public static SensorInfo getMagneticFieldInfo(Context context) {
        return getSensorInfo(context, Sensor.TYPE_MAGNETIC_FIELD);
    }

    private static SensorInfo getSensorInfo(Context context, int sensorType) {
        SensorInfo info = new SensorInfo();
        try {
            SensorManager sm = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
            if (sm != null) {
                Sensor sensor = sm.getDefaultSensor(sensorType);
                if (sensor != null) {
                    info.isSupported = true;
                    info.status = "Supported";
                    info.sensor = sensor;

                    StringBuilder sb = new StringBuilder();
                    sb.append("Name: ").append(sensor.getName()).append("\n");
                    sb.append("Vendor: ").append(sensor.getVendor()).append("\n");
                    sb.append("Version: ").append(sensor.getVersion()).append("\n");
                    sb.append("Power: ").append(sensor.getPower()).append(" mA\n");
                    sb.append("Max Range: ").append(sensor.getMaximumRange()).append("\n");
                    sb.append("Resolution: ").append(sensor.getResolution());
                    info.details = sb.toString();
                }
            }
        } catch (Exception e) {
            info.status = "Unavailable (Error)";
        }
        return info;
    }
}
