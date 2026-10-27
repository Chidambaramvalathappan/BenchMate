package com.chida.benchmate.util;

import java.util.Locale;

public class ElectricalValueFormatter {

    public static String formatVoltage(double v) {
        if (v == 0) return "0 V";
        double absV = Math.abs(v);
        
        if (absV >= 1000) {
            return formatNumber(v / 1000.0) + " kV";
        } else if (absV >= 1) {
            return formatNumber(v) + " V";
        } else if (absV >= 0.001) {
            return formatNumber(v * 1000.0) + " mV";
        } else {
            return formatNumber(v * 1000000.0) + " µV";
        }
    }

    public static String formatCurrent(double i) {
        if (i == 0) return "0 A";
        double absI = Math.abs(i);
        
        if (absI >= 1) {
            return formatNumber(i) + " A";
        } else if (absI >= 0.001) {
            return formatNumber(i * 1000.0) + " mA";
        } else {
            return formatNumber(i * 1000000.0) + " µA";
        }
    }

    public static String formatResistance(double r) {
        if (r < 0) return "Invalid";
        if (r == 0) return "0 Ω";
        
        if (r >= 1000000000.0) {
            return formatNumber(r / 1000000000.0) + " GΩ";
        } else if (r >= 1000000.0) {
            return formatNumber(r / 1000000.0) + " MΩ";
        } else if (r >= 1000.0) {
            return formatNumber(r / 1000.0) + " kΩ";
        } else {
            return formatNumber(r) + " Ω";
        }
    }

    public static String formatPower(double p) {
        if (p == 0) return "0 W";
        double absP = Math.abs(p);
        
        if (absP >= 1000) {
            return formatNumber(p / 1000.0) + " kW";
        } else if (absP >= 1) {
            return formatNumber(p) + " W";
        } else if (absP >= 0.001) {
            return formatNumber(p * 1000.0) + " mW";
        } else {
            return formatNumber(p * 1000000.0) + " µW";
        }
    }

    private static String formatNumber(double value) {
        // Strip trailing zeros from format
        String formatted = String.format(Locale.US, "%.3f", value);
        formatted = formatted.indexOf('.') < 0 ? formatted : formatted.replaceAll("0*$", "").replaceAll("\\.$", "");
        return formatted;
    }
}
