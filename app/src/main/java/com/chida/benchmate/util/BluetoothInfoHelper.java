package com.chida.benchmate.util;

import android.bluetooth.BluetoothAdapter;

public class BluetoothInfoHelper {

    public static class BluetoothData {
        public String supported = "Unknown";
        public String enabled = "Unknown";
    }

    public static BluetoothData getBluetoothInfo() {
        BluetoothData data = new BluetoothData();
        try {
            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
            if (adapter == null) {
                data.supported = "No";
                data.enabled = "Not supported";
            } else {
                data.supported = "Yes";
                data.enabled = adapter.isEnabled() ? "Yes" : "No";
            }
        } catch (Exception e) {
            data.supported = "Unknown (Error)";
            data.enabled = "Unknown";
        }
        return data;
    }
}
