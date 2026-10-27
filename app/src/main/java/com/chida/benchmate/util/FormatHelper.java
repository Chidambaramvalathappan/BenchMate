package com.chida.benchmate.util;

public class FormatHelper {
    public static String formatQuantity(double quantity) {
        if (quantity == (long) quantity) {
            return String.format("%d", (long) quantity);
        } else {
            return String.format("%s", quantity);
        }
    }
}
