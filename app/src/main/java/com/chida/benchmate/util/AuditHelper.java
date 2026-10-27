package com.chida.benchmate.util;

import android.content.ContentValues;
import android.content.Context;

public class AuditHelper {

    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    public static void populateCreateFields(ContentValues values, Context context) {
        long now = getCurrentTimestamp();
        String username = UserSettings.getUsername(context);
        String device = DeviceInfoHelper.getDeviceModel();

        values.put("createdAt", now);
        values.put("updatedAt", now);
        values.put("createdBy", username);
        values.put("updatedBy", username);
        values.put("createdIn", device);
        values.put("updatedIn", device);
    }

    public static void populateUpdateFields(ContentValues values, Context context) {
        long now = getCurrentTimestamp();
        String username = UserSettings.getUsername(context);
        String device = DeviceInfoHelper.getDeviceModel();

        values.put("updatedAt", now);
        values.put("updatedBy", username);
        values.put("updatedIn", device);
    }
}
