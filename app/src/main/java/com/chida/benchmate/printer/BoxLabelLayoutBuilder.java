package com.chida.benchmate.printer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.TextPaint;

import com.chida.benchmate.db.LocationRepository;
import com.chida.benchmate.model.Location;

/**
 * Generates compact 50 mm x 25 mm physical thermal labels for storage boxes, containers, and bin organizers.
 * Active canvas dimensions: 384 x 152 dots at 203 DPI (8 dots/mm) with 0 dot bleed over 2 mm gap.
 */
public class BoxLabelLayoutBuilder {

    public static final int LABEL_WIDTH_DOTS = 384;
    public static final int LABEL_HEIGHT_DOTS = 152;

    public interface TextMeasurer {
        float measureText(String text);
    }

    public static class PaintTextMeasurer implements TextMeasurer {
        private final Paint paint;
        public PaintTextMeasurer(Paint paint) {
            this.paint = paint;
        }
        @Override
        public float measureText(String text) {
            return paint.measureText(text);
        }
    }

    public static class BoxLabelModel {
        public String boxIdentifier; // e.g. "BOX-001", "BIN-12"
        public String boxTitle;      // e.g. "Fasteners & Screws", "Sensors"
        public String category;      // e.g. "Hardware", "Passives"
        public String description;   // e.g. "M3 & M4 Stainless Hardware"
        public int itemCount = -1;   // optional item count if positive, e.g. 18 items
        public String locationPath;  // optional parent path, e.g. "Lab > Shelf 2"
    }

    public static String resolveBoxIdentifier(Location location, String customIdentifier) {
        if (customIdentifier != null && !customIdentifier.trim().isEmpty()) {
            return customIdentifier.trim();
        }
        if (location != null) {
            if (location.serverId != null && !location.serverId.trim().isEmpty()) {
                return location.serverId.trim();
            }
            return "BOX-" + location.id;
        }
        return "BOX-0";
    }

    public static Bitmap buildBoxLabelBitmap(Context context, BoxLabelModel model) {
        Bitmap bitmap = Bitmap.createBitmap(LABEL_WIDTH_DOTS, LABEL_HEIGHT_DOTS, Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);

        if (model == null) {
            return bitmap;
        }

        String codeValue = (model.boxIdentifier != null && !model.boxIdentifier.trim().isEmpty())
                ? model.boxIdentifier.trim()
                : "BOX-0";

        // QR Code on right side: 108 x 108 dots
        int qrSize = 108;
        Bitmap qrBmp = PrinterProtocolHelper.generateQrCode(codeValue, qrSize);

        int rightMargin = 8;
        int leftMargin = 10;
        int qrX = LABEL_WIDTH_DOTS - qrSize - rightMargin;
        int qrY = 8;

        if (qrBmp != null) {
            canvas.drawBitmap(qrBmp, qrX, qrY, null);
        }

        // Paints for typography
        TextPaint headerIdPaint = new TextPaint();
        headerIdPaint.setColor(Color.BLACK);
        headerIdPaint.setTextSize(22);
        headerIdPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        headerIdPaint.setAntiAlias(false);

        TextPaint titlePaint = new TextPaint();
        titlePaint.setColor(Color.BLACK);
        titlePaint.setTextSize(17);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setAntiAlias(false);

        TextPaint regularPaint = new TextPaint();
        regularPaint.setColor(Color.BLACK);
        regularPaint.setTextSize(14);
        regularPaint.setTypeface(Typeface.DEFAULT);
        regularPaint.setAntiAlias(false);

        TextPaint microPaint = new TextPaint();
        microPaint.setColor(Color.BLACK);
        microPaint.setTextSize(12);
        microPaint.setTypeface(Typeface.DEFAULT);
        microPaint.setAntiAlias(false);

        int textMaxWidth = qrBmp != null ? (qrX - leftMargin - 6) : (LABEL_WIDTH_DOTS - leftMargin - rightMargin);

        int currentY = 22;

        // Line 1: Primary Box Identifier (e.g. "BOX-001")
        String displayId = truncateToWidth(codeValue, new PaintTextMeasurer(headerIdPaint), textMaxWidth);
        canvas.drawText(displayId, leftMargin, currentY, headerIdPaint);
        currentY += 22;

        // Line 2: Box Title / Container Name (e.g. "Fasteners & Screws")
        String titleStr = (model.boxTitle != null && !model.boxTitle.trim().isEmpty())
                ? model.boxTitle.trim()
                : "Storage Container";
        String displayTitle = truncateToWidth(titleStr, new PaintTextMeasurer(titlePaint), textMaxWidth);
        canvas.drawText(displayTitle, leftMargin, currentY, titlePaint);
        currentY += 20;

        // Line 3: Contents / Category or Item Count
        StringBuilder subInfo = new StringBuilder();
        if (model.category != null && !model.category.trim().isEmpty()) {
            subInfo.append(model.category.trim());
        }
        if (model.itemCount >= 0) {
            if (subInfo.length() > 0) subInfo.append(" | ");
            subInfo.append(model.itemCount).append(" item").append(model.itemCount == 1 ? "" : "s");
        }
        if (subInfo.length() == 0 && model.description != null && !model.description.trim().isEmpty()) {
            subInfo.append(model.description.trim());
        }

        if (subInfo.length() > 0) {
            String displaySub = truncateToWidth(subInfo.toString(), new PaintTextMeasurer(regularPaint), textMaxWidth);
            canvas.drawText(displaySub, leftMargin, currentY, regularPaint);
            currentY += 19;
        }

        // Line 4: Secondary Description or Notes if available
        if (subInfo.length() > 0 && model.description != null && !model.description.trim().isEmpty() && !model.description.trim().equals(subInfo.toString())) {
            String descDisplay = truncateToWidth(model.description.trim(), new PaintTextMeasurer(regularPaint), textMaxWidth);
            canvas.drawText(descDisplay, leftMargin, currentY, regularPaint);
        }

        // Bottom Divider & Location Path / Footer
        Paint linePaint = new Paint();
        linePaint.setColor(Color.BLACK);
        linePaint.setStrokeWidth(2);
        canvas.drawLine(leftMargin, LABEL_HEIGHT_DOTS - 20, LABEL_WIDTH_DOTS - rightMargin, LABEL_HEIGHT_DOTS - 20, linePaint);

        String footerText = "BenchMate Box Identifier";
        if (model.locationPath != null && !model.locationPath.trim().isEmpty()) {
            footerText = "Loc: " + model.locationPath.trim();
        }
        footerText = truncateToWidth(footerText, new PaintTextMeasurer(microPaint), LABEL_WIDTH_DOTS - leftMargin - rightMargin);
        canvas.drawText(footerText, leftMargin, LABEL_HEIGHT_DOTS - 5, microPaint);

        return bitmap;
    }

    public static String truncateToWidth(String text, TextMeasurer measurer, int maxWidth) {
        if (text == null) return "";
        if (measurer.measureText(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        float ellWidth = measurer.measureText(ellipsis);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (measurer.measureText(sb.toString() + c) + ellWidth <= maxWidth) {
                sb.append(c);
            } else {
                break;
            }
        }
        return sb.toString() + ellipsis;
    }
}

