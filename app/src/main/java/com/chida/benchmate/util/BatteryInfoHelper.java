package com.chida.benchmate.util;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

public class BatteryInfoHelper {

    public static class BatteryInfo {
        public String level = "Not available";
        public String status = "Not available";
        public String source = "Not available";
        public String health = "Not available";
        public String temperature = "Not available";
        public String voltage = "Not available";
        public String present = "Not available";
    }

    public static BatteryInfo getBatteryInfo(Context context) {
        BatteryInfo info = new BatteryInfo();
        try {
            IntentFilter ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent batteryStatus = context.registerReceiver(null, ifilter);

            if (batteryStatus != null) {
                // Level
                int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                if (level >= 0 && scale > 0) {
                    float batteryPct = level * 100 / (float) scale;
                    info.level = (int) batteryPct + "%";
                }

                // Status
                int status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                switch (status) {
                    case BatteryManager.BATTERY_STATUS_CHARGING:
                        info.status = "Charging";
                        break;
                    case BatteryManager.BATTERY_STATUS_DISCHARGING:
                        info.status = "Discharging";
                        break;
                    case BatteryManager.BATTERY_STATUS_FULL:
                        info.status = "Full";
                        break;
                    case BatteryManager.BATTERY_STATUS_NOT_CHARGING:
                        info.status = "Not charging";
                        break;
                    case BatteryManager.BATTERY_STATUS_UNKNOWN:
                    default:
                        info.status = "Unknown";
                        break;
                }

                // Source
                int chargePlug = batteryStatus.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);
                switch (chargePlug) {
                    case BatteryManager.BATTERY_PLUGGED_USB:
                        info.source = "USB";
                        break;
                    case BatteryManager.BATTERY_PLUGGED_AC:
                        info.source = "AC";
                        break;
                    case BatteryManager.BATTERY_PLUGGED_WIRELESS:
                        info.source = "Wireless";
                        break;
                    default:
                        info.source = (status == BatteryManager.BATTERY_STATUS_CHARGING) ? "Unknown" : "None";
                        break;
                }

                // Health
                int health = batteryStatus.getIntExtra(BatteryManager.EXTRA_HEALTH, -1);
                switch (health) {
                    case BatteryManager.BATTERY_HEALTH_GOOD:
                        info.health = "Good";
                        break;
                    case BatteryManager.BATTERY_HEALTH_OVERHEAT:
                        info.health = "Overheat";
                        break;
                    case BatteryManager.BATTERY_HEALTH_DEAD:
                        info.health = "Dead";
                        break;
                    case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE:
                        info.health = "Over voltage";
                        break;
                    case BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE:
                        info.health = "Unspecified failure";
                        break;
                    case BatteryManager.BATTERY_HEALTH_COLD:
                        info.health = "Cold";
                        break;
                    default:
                        info.health = "Unknown";
                        break;
                }

                // Temperature (comes in tenths of a degree Celsius)
                int temp = batteryStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
                if (temp > -1000) {
                    info.temperature = (temp / 10.0f) + " °C";
                }

                // Voltage (comes in millivolts)
                int voltage = batteryStatus.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1);
                if (voltage > 0) {
                    info.voltage = (voltage / 1000.0f) + " V";
                }

                // Present
                boolean present = batteryStatus.getBooleanExtra(BatteryManager.EXTRA_PRESENT, false);
                info.present = present ? "Yes" : "No";
            }
        } catch (Exception e) {
            // Safe fallback already provided
        }
        return info;
    }
}
