package com.chida.benchmate.util;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.WindowManager;

public class DeviceInfoHelper {
    public static String getDeviceModel() {
        String model = Build.MODEL;
        if (model == null || model.trim().isEmpty()) {
            return "Unknown Device";
        }
        return model;
    }

    public static String getManufacturer() {
        return Build.MANUFACTURER;
    }

    public static String getModel() {
        return Build.MODEL;
    }

    public static String getAndroidVersion() {
        return Build.VERSION.RELEASE;
    }

    public static String getApiLevel() {
        return String.valueOf(Build.VERSION.SDK_INT);
    }

    @SuppressWarnings("deprecation")
    public static String getSupportedArch() {
        return Build.CPU_ABI;
    }

    public static String getTotalRAM(Context context) {
        ActivityManager actManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
        actManager.getMemoryInfo(memInfo);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            long totalMemMB = memInfo.totalMem / (1024 * 1024);
            return totalMemMB + " MB";
        }
        return "Unknown";
    }

    public static String getAvailableRAM(Context context) {
        ActivityManager actManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
        actManager.getMemoryInfo(memInfo);
        long availMemMB = memInfo.availMem / (1024 * 1024);
        return availMemMB + " MB";
    }

    public static String getScreenResolution(Context context) {
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        if (wm != null) {
            DisplayMetrics metrics = new DisplayMetrics();
            wm.getDefaultDisplay().getMetrics(metrics);
            return metrics.widthPixels + "x" + metrics.heightPixels;
        }
        return "Unknown";
    }

    public static String getScreenDensity(Context context) {
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        if (wm != null) {
            DisplayMetrics metrics = new DisplayMetrics();
            wm.getDefaultDisplay().getMetrics(metrics);
            return String.valueOf(metrics.densityDpi) + " dpi";
        }
        return "Unknown";
    }
}
