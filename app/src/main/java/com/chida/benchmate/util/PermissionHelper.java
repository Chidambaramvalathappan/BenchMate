package com.chida.benchmate.util;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

public class PermissionHelper {

    /**
     * Determines whether Bluetooth operations (scanning / connecting to paired printers)
     * are permitted on the current Android version.
     *
     * - On Android <= 11 (API <= 30), standard BLUETOOTH and BLUETOOTH_ADMIN manifest permissions suffice.
     * - On Android 12+ (API >= 31), BLUETOOTH_CONNECT runtime permission is required.
     */
    public static boolean hasBluetoothConnectPermission(Context context) {
        if (Build.VERSION.SDK_INT < 31) {
            return true;
        }
        return context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Determines whether Bluetooth scan operations are permitted.
     */
    public static boolean hasBluetoothScanPermission(Context context) {
        if (Build.VERSION.SDK_INT < 31) {
            return true;
        }
        return context.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Determines whether Camera operations are permitted.
     * On Android < 6.0 (API < 23), manifest declaration is sufficient.
     * On Android 6.0+ (API >= 23), CAMERA runtime permission is checked.
     */
    public static boolean hasCameraPermission(Context context) {
        if (Build.VERSION.SDK_INT < 23) {
            return true;
        }
        return context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Returns the array of modern Bluetooth permissions required on Android 12+ (API 31+).
     */
    public static String[] getRequiredBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= 31) {
            return new String[]{
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_SCAN
            };
        }
        return new String[0];
    }
}

