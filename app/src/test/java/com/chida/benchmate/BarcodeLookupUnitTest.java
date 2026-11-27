package com.chida.benchmate;

import com.chida.benchmate.model.InventoryItem;
import com.chida.benchmate.util.BarcodeLookupHelper;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests covering BarcodeLookupHelper identifier resolution and stock audit logic.
 * Tests pure JVM functions without requiring Android runtime or physical camera.
 */
public class BarcodeLookupUnitTest {

    @Test
    public void testServerIdPriorityMatch() {
        List<InventoryItem> items = new ArrayList<>();

        InventoryItem item1 = new InventoryItem();
        item1.id = 1;
        item1.name = "Resistor 10K";
        item1.serverId = "SRV-RES-10K";
        item1.barcode = "BAR-DUPLICATE";
        items.add(item1);

        InventoryItem item2 = new InventoryItem();
        item2.id = 2;
        item2.name = "Capacitor 100nF";
        item2.serverId = "BAR-DUPLICATE";
        item2.barcode = "BAR-OTHER";
        items.add(item2);

        // When searching "BAR-DUPLICATE", item2 should match via serverId (highest priority)
        List<InventoryItem> matches = BarcodeLookupHelper.findMatchingItems("BAR-DUPLICATE", items);
        assertEquals(1, matches.size());
        assertEquals("Capacitor 100nF", matches.get(0).name);
    }

    @Test
    public void testBarcodeAndQrCodeMatch() {
        List<InventoryItem> items = new ArrayList<>();

        InventoryItem item1 = new InventoryItem();
        item1.id = 10;
        item1.name = "ESP32 DevKit";
        item1.barcode = "890123456789";
        items.add(item1);

        InventoryItem item2 = new InventoryItem();
        item2.id = 20;
        item2.name = "OLED 0.96 inch";
        item2.qrCode = "QR-OLED-SSD1306";
        items.add(item2);

        List<InventoryItem> matchBarcode = BarcodeLookupHelper.findMatchingItems("890123456789", items);
        assertEquals(1, matchBarcode.size());
        assertEquals(10, matchBarcode.get(0).id);

        List<InventoryItem> matchQr = BarcodeLookupHelper.findMatchingItems("QR-OLED-SSD1306", items);
        assertEquals(1, matchQr.size());
        assertEquals(20, matchQr.get(0).id);
    }

    @Test
    public void testBmPrefixLocalIdFallback() {
        List<InventoryItem> items = new ArrayList<>();

        InventoryItem item1 = new InventoryItem();
        item1.id = 1002;
        item1.name = "ATmega328P-PU";
        items.add(item1);

        // Exact match via BM-1002
        List<InventoryItem> matches = BarcodeLookupHelper.findMatchingItems("BM-1002", items);
        assertEquals(1, matches.size());
        assertEquals("ATmega328P-PU", matches.get(0).name);

        // Case insensitivity & whitespace trimming
        List<InventoryItem> caseMatches = BarcodeLookupHelper.findMatchingItems("  bm-1002  ", items);
        assertEquals(1, caseMatches.size());
        assertEquals(1002, caseMatches.get(0).id);
    }

    @Test
    public void testEmptyNullAndUnknownIdentifiers() {
        List<InventoryItem> items = new ArrayList<>();
        InventoryItem item1 = new InventoryItem();
        item1.id = 1;
        item1.barcode = "12345";
        items.add(item1);

        assertTrue(BarcodeLookupHelper.findMatchingItems(null, items).isEmpty());
        assertTrue(BarcodeLookupHelper.findMatchingItems("", items).isEmpty());
        assertTrue(BarcodeLookupHelper.findMatchingItems("   ", items).isEmpty());
        assertTrue(BarcodeLookupHelper.findMatchingItems("NON-EXISTENT", items).isEmpty());
        assertTrue(BarcodeLookupHelper.findMatchingItems("BM-9999", items).isEmpty());
        assertTrue(BarcodeLookupHelper.findMatchingItems("BM-NOTANUMBER", items).isEmpty());
    }

    @Test
    public void testMultipleAmbiguousMatches() {
        List<InventoryItem> items = new ArrayList<>();

        InventoryItem item1 = new InventoryItem();
        item1.id = 1;
        item1.name = "Standard Red LED";
        item1.barcode = "LED-5MM-GENERIC";
        items.add(item1);

        InventoryItem item2 = new InventoryItem();
        item2.id = 2;
        item2.name = "Standard Green LED";
        item2.barcode = "LED-5MM-GENERIC";
        items.add(item2);

        List<InventoryItem> matches = BarcodeLookupHelper.findMatchingItems("LED-5MM-GENERIC", items);
        assertEquals(2, matches.size());
    }

    @Test
    public void testCalculateStockDifferences() {
        // Zero difference
        assertEquals(0.0, BarcodeLookupHelper.calculateDifference(10.0, 10.0), 0.0001);

        // Positive difference (Stock addition)
        assertEquals(5.0, BarcodeLookupHelper.calculateDifference(10.0, 15.0), 0.0001);

        // Negative difference (Stock reduction)
        assertEquals(-3.0, BarcodeLookupHelper.calculateDifference(10.0, 7.0), 0.0001);

        // Decimal / fractional quantities (e.g. ribbon cable in meters)
        assertEquals(0.5, BarcodeLookupHelper.calculateDifference(2.5, 3.0), 0.0001);
        assertEquals(-0.25, BarcodeLookupHelper.calculateDifference(1.5, 1.25), 0.0001);
    }

    @Test
    public void testCountedQuantityValidation() {
        assertTrue(BarcodeLookupHelper.isValidCountedQuantity(0.0));
        assertTrue(BarcodeLookupHelper.isValidCountedQuantity(100.0));
        assertTrue(BarcodeLookupHelper.isValidCountedQuantity(0.001));

        assertFalse(BarcodeLookupHelper.isValidCountedQuantity(-1.0));
        assertFalse(BarcodeLookupHelper.isValidCountedQuantity(-0.01));
        assertFalse(BarcodeLookupHelper.isValidCountedQuantity(Double.NaN));
        assertFalse(BarcodeLookupHelper.isValidCountedQuantity(Double.POSITIVE_INFINITY));
    }

    @Test
    public void testFormatDifferenceStrings() {
        assertEquals("0 pcs (No Change)", BarcodeLookupHelper.formatDifference(0.0, "pcs"));
        assertEquals("+5 pcs", BarcodeLookupHelper.formatDifference(5.0, "pcs"));
        assertEquals("-3 pcs", BarcodeLookupHelper.formatDifference(-3.0, "pcs"));
        assertEquals("+0.5 m", BarcodeLookupHelper.formatDifference(0.5, "m"));
    }
}

