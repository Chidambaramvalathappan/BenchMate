package com.chida.benchmate.util;

import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.os.Build;

public class IrBlasterHelper {

    public static class IrData {
        public boolean isSupported = false;
        public String status = "Not supported";
        public String frequencyRanges = "Unavailable";
    }

    public static IrData getIrInfo(Context context) {
        IrData data = new IrData();
        
        if (Build.VERSION.SDK_INT >= 19) { // KITKAT
            try {
                Object service = context.getSystemService(Context.CONSUMER_IR_SERVICE);
                if (service != null && service instanceof ConsumerIrManager) {
                    ConsumerIrManager irManager = (ConsumerIrManager) service;
                    if (irManager.hasIrEmitter()) {
                        data.isSupported = true;
                        data.status = "Supported";
                        
                        ConsumerIrManager.CarrierFrequencyRange[] ranges = irManager.getCarrierFrequencies();
                        if (ranges != null && ranges.length > 0) {
                            StringBuilder sb = new StringBuilder();
                            for (ConsumerIrManager.CarrierFrequencyRange range : ranges) {
                                sb.append(range.getMinFrequency()).append(" - ").append(range.getMaxFrequency()).append(" Hz\n");
                            }
                            data.frequencyRanges = sb.toString().trim();
                        } else {
                            data.frequencyRanges = "Frequency information unavailable";
                        }
                    }
                }
            } catch (Exception e) {
                data.status = "Unavailable (Error)";
            }
        } else {
            data.status = "Not supported (API < 19)";
        }
        
        return data;
    }

    public static boolean transmitTestSignal(Context context, int frequency) {
        if (Build.VERSION.SDK_INT >= 19) {
            try {
                Object service = context.getSystemService(Context.CONSUMER_IR_SERVICE);
                if (service != null && service instanceof ConsumerIrManager) {
                    ConsumerIrManager irManager = (ConsumerIrManager) service;
                    if (irManager.hasIrEmitter()) {
                        // Simple alternating pattern: on for 1000 microseconds, off for 1000 microseconds
                        int[] pattern = {1000, 1000, 1000, 1000, 1000, 1000};
                        irManager.transmit(frequency, pattern);
                        return true;
                    }
                }
            } catch (Exception e) {
                // Ignore and return false
            }
        }
        return false;
    }
}
