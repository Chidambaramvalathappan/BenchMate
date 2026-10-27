package com.chida.benchmate.util;

import android.os.Environment;
import android.os.StatFs;

import java.io.File;

public class StorageInfoHelper {

    public static String getInternalTotalStorage() {
        try {
            File path = Environment.getDataDirectory();
            StatFs stat = new StatFs(path.getPath());
            long blockSize = stat.getBlockSize();
            long totalBlocks = stat.getBlockCount();
            return (totalBlocks * blockSize / (1024 * 1024)) + " MB";
        } catch (Exception e) {
            return "Not available";
        }
    }

    public static String getInternalAvailableStorage() {
        try {
            File path = Environment.getDataDirectory();
            StatFs stat = new StatFs(path.getPath());
            long blockSize = stat.getBlockSize();
            long availableBlocks = stat.getAvailableBlocks();
            return (availableBlocks * blockSize / (1024 * 1024)) + " MB";
        } catch (Exception e) {
            return "Not available";
        }
    }
}
