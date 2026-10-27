package com.chida.benchmate.util;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;

import java.util.List;

public class SensorInfoHelper {

    public static class SensorData {
        public String total = "Unknown";
        public String accelerometer = "Not available";
        public String magnetic = "Not available";
        public String gyroscope = "Not available";
        public String proximity = "Not available";
        public String light = "Not available";
        public String pressure = "Not available";
    }

    public static SensorData getSensorInfo(Context context) {
        SensorData data = new SensorData();
        try {
            SensorManager sm = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
            if (sm != null) {
                List<Sensor> allSensors = sm.getSensorList(Sensor.TYPE_ALL);
                data.total = String.valueOf(allSensors.size());

                if (sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null) {
                    data.accelerometer = formatSensor(sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER));
                }
                if (sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null) {
                    data.magnetic = formatSensor(sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD));
                }
                if (sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null) {
                    data.gyroscope = formatSensor(sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE));
                }
                if (sm.getDefaultSensor(Sensor.TYPE_PROXIMITY) != null) {
                    data.proximity = formatSensor(sm.getDefaultSensor(Sensor.TYPE_PROXIMITY));
                }
                if (sm.getDefaultSensor(Sensor.TYPE_LIGHT) != null) {
                    data.light = formatSensor(sm.getDefaultSensor(Sensor.TYPE_LIGHT));
                }
                if (sm.getDefaultSensor(Sensor.TYPE_PRESSURE) != null) {
                    data.pressure = formatSensor(sm.getDefaultSensor(Sensor.TYPE_PRESSURE));
                }
            } else {
                data.total = "0 (Service unavailable)";
            }
        } catch (Exception e) {
            // Ignore
        }
        return data;
    }

    private static String formatSensor(Sensor s) {
        return s.getName() + " (" + s.getVendor() + ")";
    }
}
