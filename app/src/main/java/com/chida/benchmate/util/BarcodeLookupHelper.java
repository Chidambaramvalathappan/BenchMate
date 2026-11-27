package com.chida.benchmate.util;

import com.chida.benchmate.model.InventoryItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure Java helper for barcode/QR identifier matching and stock audit calculations.
 * Completely decoupled from Android UI/Camera for host JVM unit testability.
 */
public class BarcodeLookupHelper {

    public static final String PREFIX_BENCHMATE = "BM-";

    /**
     * Resolves matching inventory items from a scanned identifier string.
     * Evaluates in strict priority order:
     * 1. Exact match on item.serverId
     * 2. Exact match on item.barcode
     * 3. Exact match on item.qrCode
     * 4. Fallback match on "BM-{id}" pattern mapping to item.id
     */
    public static List<InventoryItem> findMatchingItems(String scannedCode, List<InventoryItem> items) {
        List<InventoryItem> matches = new ArrayList<>();
        if (scannedCode == null || items == null || items.isEmpty()) {
            return matches;
        }

        String raw = scannedCode.trim();
        if (raw.isEmpty()) {
            return matches;
        }

        // 1. Check serverId match
        for (InventoryItem item : items) {
            if (item != null && item.serverId != null && !item.serverId.trim().isEmpty()) {
                if (item.serverId.trim().equalsIgnoreCase(raw)) {
                    matches.add(item);
                }
            }
        }
        if (!matches.isEmpty()) {
            return matches;
        }

        // 2. Check barcode match
        for (InventoryItem item : items) {
            if (item != null && item.barcode != null && !item.barcode.trim().isEmpty()) {
                if (item.barcode.trim().equalsIgnoreCase(raw)) {
                    matches.add(item);
                }
            }
        }
        if (!matches.isEmpty()) {
            return matches;
        }

        // 3. Check qrCode match
        for (InventoryItem item : items) {
            if (item != null && item.qrCode != null && !item.qrCode.trim().isEmpty()) {
                if (item.qrCode.trim().equalsIgnoreCase(raw)) {
                    matches.add(item);
                }
            }
        }
        if (!matches.isEmpty()) {
            return matches;
        }

        // 4. Fallback: Check BM-{id} pattern
        long localId = parseLocalIdFromBmPrefix(raw);
        if (localId > 0) {
            for (InventoryItem item : items) {
                if (item != null && item.id == localId) {
                    matches.add(item);
                    break;
                }
            }
        }

        return matches;
    }

    /**
     * Parses the local ID if the string matches "BM-{number}".
     * Returns -1 if not a valid BM- prefix.
     */
    public static long parseLocalIdFromBmPrefix(String raw) {
        if (raw == null) {
            return -1;
        }
        String trimmed = raw.trim();
        if (trimmed.regionMatches(true, 0, PREFIX_BENCHMATE, 0, PREFIX_BENCHMATE.length())) {
            String numPart = trimmed.substring(PREFIX_BENCHMATE.length()).trim();
            try {
                return Long.parseLong(numPart);
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }
        return -1;
    }

    /**
     * Calculates the stock adjustment difference (counted - current).
     */
    public static double calculateDifference(double currentQty, double countedQty) {
        // Round to 4 decimal places to prevent floating point representation artifacts
        return Math.round((countedQty - currentQty) * 10000.0) / 10000.0;
    }

    /**
     * Validates whether a counted quantity is valid (non-negative, finite number).
     */
    public static boolean isValidCountedQuantity(double countedQty) {
        return !Double.isNaN(countedQty) && !Double.isInfinite(countedQty) && countedQty >= 0.0;
    }

    /**
     * Formats the difference string with explicit +/- sign.
     */
    public static String formatDifference(double difference, String unit) {
        String unitStr = (unit != null && !unit.trim().isEmpty()) ? " " + unit.trim() : "";
        if (Math.abs(difference) < 0.00001) {
            return "0" + unitStr + " (No Change)";
        }
        String sign = difference > 0 ? "+" : "";
        return sign + FormatHelper.formatQuantity(difference) + unitStr;
    }
}

