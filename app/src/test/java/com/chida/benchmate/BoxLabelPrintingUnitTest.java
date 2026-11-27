package com.chida.benchmate;

import com.chida.benchmate.model.Location;
import com.chida.benchmate.printer.BoxLabelLayoutBuilder;

import org.junit.Test;

import static org.junit.Assert.*;

public class BoxLabelPrintingUnitTest {

    @Test
    public void testBoxLabelDimensions() {
        assertEquals(384, BoxLabelLayoutBuilder.LABEL_WIDTH_DOTS);
        assertEquals(152, BoxLabelLayoutBuilder.LABEL_HEIGHT_DOTS);
    }

    @Test
    public void testResolveBoxIdentifier() {
        // 1. Custom identifier takes top priority
        Location loc1 = new Location();
        loc1.id = 5L;
        loc1.serverId = "SRV-LOC-5";
        assertEquals("CUSTOM-BIN-1", BoxLabelLayoutBuilder.resolveBoxIdentifier(loc1, "CUSTOM-BIN-1"));

        // 2. Location serverId takes second priority if custom is null/empty
        assertEquals("SRV-LOC-5", BoxLabelLayoutBuilder.resolveBoxIdentifier(loc1, null));
        assertEquals("SRV-LOC-5", BoxLabelLayoutBuilder.resolveBoxIdentifier(loc1, "   "));

        // 3. Fallback to BOX-{id} when serverId is null
        Location loc2 = new Location();
        loc2.id = 12L;
        assertEquals("BOX-12", BoxLabelLayoutBuilder.resolveBoxIdentifier(loc2, null));

        // 4. Null location fallback
        assertEquals("BOX-0", BoxLabelLayoutBuilder.resolveBoxIdentifier(null, null));
    }

    @Test
    public void testTruncateToWidth() {
        BoxLabelLayoutBuilder.TextMeasurer mockMeasurer = new BoxLabelLayoutBuilder.TextMeasurer() {
            @Override
            public float measureText(String text) {
                return text.length() * 10f; // 10px per char
            }
        };

        // Text fits under max width 100 (10 chars)
        String shortText = "BenchMate";
        assertEquals("BenchMate", BoxLabelLayoutBuilder.truncateToWidth(shortText, mockMeasurer, 100));

        // Long text exceeds max width 100 -> truncated with ellipsis
        String longText = "Very Long Storage Box Container Title";
        String truncated = BoxLabelLayoutBuilder.truncateToWidth(longText, mockMeasurer, 100);
        assertTrue(truncated.endsWith("..."));
        assertTrue(mockMeasurer.measureText(truncated) <= 100);
    }
}

