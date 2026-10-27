package com.chida.benchmate;

import com.chida.benchmate.model.InventoryItem;
import com.chida.benchmate.printer.LabelLayoutBuilder;
import com.chida.benchmate.printer.PrinterProtocolHelper;
import com.chida.benchmate.util.FormatHelper;

import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class LabelPrintingUnitTest {

    @Test
    public void testQuantityFormatting() {
        assertEquals("5", FormatHelper.formatQuantity(5.0));
        assertEquals("5.5", FormatHelper.formatQuantity(5.5));
        assertEquals("0.25", FormatHelper.formatQuantity(0.25));
        assertEquals("0", FormatHelper.formatQuantity(0.0));
    }

    @Test
    public void testItemIdentifierFallbackPriority() {
        // 1. Sync serverId takes highest priority
        InventoryItem item1 = new InventoryItem();
        item1.id = 42;
        item1.serverId = "SRV-999";
        item1.barcode = "BAR-123";
        item1.qrCode = "QR-555";
        assertEquals("SRV-999", LabelLayoutBuilder.resolveItemIdentifier(item1));

        // 2. Barcode takes second priority when serverId is null or empty
        InventoryItem item2 = new InventoryItem();
        item2.id = 42;
        item2.barcode = "BAR-123";
        item2.qrCode = "QR-555";
        assertEquals("BAR-123", LabelLayoutBuilder.resolveItemIdentifier(item2));

        // 3. qrCode takes third priority
        InventoryItem item3 = new InventoryItem();
        item3.id = 42;
        item3.qrCode = "QR-555";
        assertEquals("QR-555", LabelLayoutBuilder.resolveItemIdentifier(item3));

        // 4. Fallback to BM-{localId} when no identifiers are populated
        InventoryItem item4 = new InventoryItem();
        item4.id = 42;
        assertEquals("BM-42", LabelLayoutBuilder.resolveItemIdentifier(item4));

        // 5. Null item edge case
        assertEquals("BM-0", LabelLayoutBuilder.resolveItemIdentifier(null));
    }

    @Test
    public void testProtocolConstants() {
        assertEquals("TSPL", PrinterProtocolHelper.PROTOCOL_TSPL);
        assertEquals("ESC/POS", PrinterProtocolHelper.PROTOCOL_ESCPOS);
    }

    @Test
    public void testLabelDimensionConstants() {
        // Label dimensions for 50mm x 25mm at 203 DPI (8 dots/mm)
        // 384 dots width corresponds to 48mm active print line on 58mm printer mechanism
        // 152 dots active height provides generous height without crossing the die-cut gap
        assertEquals(384, LabelLayoutBuilder.LABEL_WIDTH_DOTS);
        assertEquals(152, LabelLayoutBuilder.LABEL_HEIGHT_DOTS);
    }

    @Test
    public void testTsplSerializationStructure() throws IOException {
        // Test pixel reader: 8x2 grid (1 byte wide, 2 dots high)
        // Row 0: All black dots (RGB 0) -> TSPL bit 0 = 0 (black) -> byte 0x00
        // Row 1: All white dots (RGB 0xFFFFFF) -> TSPL bit 1 = 1 (white) -> byte 0xFF
        PrinterProtocolHelper.PixelReader reader = new PrinterProtocolHelper.PixelReader() {
            @Override
            public int getWidth() { return 8; }
            @Override
            public int getHeight() { return 2; }
            @Override
            public int getPixel(int x, int y) {
                return (y == 0) ? 0xFF000000 : 0xFFFFFFFF; // Row 0 black, Row 1 white
            }
        };

        byte[] payload = PrinterProtocolHelper.buildTsplLabel(reader, 2);
        assertNotNull(payload);
        assertTrue(payload.length > 0);

        String payloadStr = new String(payload, "US-ASCII");
        assertTrue(payloadStr.startsWith("SIZE 50 mm, 25 mm\r\nGAP 2 mm, 0 mm\r\nDIRECTION 1\r\nCLS\r\nBITMAP 0,0,1,2,0,"));
        assertTrue(payloadStr.endsWith("\r\nPRINT 2,1\r\n"));

        // Verify the binary payload bytes after header
        int headerLen = "SIZE 50 mm, 25 mm\r\nGAP 2 mm, 0 mm\r\nDIRECTION 1\r\nCLS\r\nBITMAP 0,0,1,2,0,".length();
        assertEquals((byte) 0x00, payload[headerLen]); // Row 0: black -> 0x00
        assertEquals((byte) 0xFF, payload[headerLen + 1]); // Row 1: white -> 0xFF
    }

    @Test
    public void testEscPosSerializationStructure() throws IOException {
        // Test pixel reader: 8x2 grid (1 byte wide, 2 dots high)
        // Row 0: All black dots -> ESC/POS bit 1 = black -> 0xFF
        // Row 1: All white dots -> ESC/POS bit 0 = white -> 0x00
        PrinterProtocolHelper.PixelReader reader = new PrinterProtocolHelper.PixelReader() {
            @Override
            public int getWidth() { return 8; }
            @Override
            public int getHeight() { return 2; }
            @Override
            public int getPixel(int x, int y) {
                return (y == 0) ? 0xFF000000 : 0xFFFFFFFF; // Row 0 black, Row 1 white
            }
        };

        byte[] payload = PrinterProtocolHelper.buildEscPosLabel(reader, 1);
        assertNotNull(payload);

        // 1. Enable printer: 0x10, 0xFF, 0xF1, 0x03
        assertEquals((byte) 0x10, payload[0]);
        assertEquals((byte) 0xFF, payload[1]);
        assertEquals((byte) 0xF1, payload[2]);
        assertEquals((byte) 0x03, payload[3]);

        // 2. 12 null wake bytes (indices 4..15)
        for (int i = 4; i <= 15; i++) {
            assertEquals((byte) 0x00, payload[i]);
        }

        // 3. ESC @ (0x1B, 0x40)
        assertEquals((byte) 0x1B, payload[16]);
        assertEquals((byte) 0x40, payload[17]);

        // 4. Label mode start: 0x1F, 0x11, 0x51
        assertEquals((byte) 0x1F, payload[18]);
        assertEquals((byte) 0x11, payload[19]);
        assertEquals((byte) 0x51, payload[20]);

        // 5. GS v 0 0 (0x1D, 0x76, 0x30, 0x00)
        assertEquals((byte) 0x1D, payload[21]);
        assertEquals((byte) 0x76, payload[22]);
        assertEquals((byte) 0x30, payload[23]);
        assertEquals((byte) 0x00, payload[24]);
        // xL = 1, xH = 0 (1 byte wide)
        assertEquals((byte) 0x01, payload[25]);
        assertEquals((byte) 0x00, payload[26]);
        // yL = 2, yH = 0 (2 dots high)
        assertEquals((byte) 0x02, payload[27]);
        assertEquals((byte) 0x00, payload[28]);

        // Binary data
        assertEquals((byte) 0xFF, payload[29]); // Row 0: black -> 0xFF
        assertEquals((byte) 0x00, payload[30]); // Row 1: white -> 0x00

        // Trailing commands: GS FF (0x1D, 0x0C), 0x1F 0x11 0x50, stop job (0x10, 0xFF, 0xF1, 0x45)
        assertEquals((byte) 0x1D, payload[31]);
        assertEquals((byte) 0x0C, payload[32]);
        assertEquals((byte) 0x1F, payload[33]);
        assertEquals((byte) 0x11, payload[34]);
        assertEquals((byte) 0x50, payload[35]);
        assertEquals((byte) 0x10, payload[36]);
        assertEquals((byte) 0xFF, payload[37]);
        assertEquals((byte) 0xF1, payload[38]);
        assertEquals((byte) 0x45, payload[39]);
    }

    @Test
    public void testTextWrappingAndTruncation() {
        LabelLayoutBuilder.TextMeasurer mockMeasurer = new LabelLayoutBuilder.TextMeasurer() {
            @Override
            public float measureText(String text) {
                // Approximate 8 pixels per character
                return text != null ? text.length() * 8.0f : 0.0f;
            }
        };

        // Test wrap text (max width 120 -> 15 chars)
        String longText = "Heat Shrink Tube Red Assorted Roll Extra Long";
        String[] lines = LabelLayoutBuilder.wrapText(longText, mockMeasurer, 120, 2);
        assertNotNull(lines);
        assertEquals(2, lines.length);

        // Test truncate (max width 80 -> 10 chars)
        String truncated = LabelLayoutBuilder.truncateToWidth("Very Long Location Rack 3", mockMeasurer, 80);
        assertNotNull(truncated);
        assertTrue(truncated.endsWith("..."));
        assertTrue(mockMeasurer.measureText(truncated) <= 80.0f);
    }

    @Test
    public void testPermissionHelperLogic() {
        // On JVM host unit tests (or API < 31), getRequiredBluetoothPermissions returns expected array
        String[] perms = com.chida.benchmate.util.PermissionHelper.getRequiredBluetoothPermissions();
        assertNotNull(perms);
    }
}
