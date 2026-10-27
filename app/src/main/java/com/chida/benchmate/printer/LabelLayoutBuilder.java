package com.chida.benchmate.printer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.TextPaint;

import com.chida.benchmate.db.LocationRepository;
import com.chida.benchmate.db.UnitRepository;
import com.chida.benchmate.model.InventoryItem;
import com.chida.benchmate.model.Unit;
import com.chida.benchmate.util.FormatHelper;

public class LabelLayoutBuilder {

    // 50mm x 25mm at 203 DPI (8 dots/mm)
    public static final int LABEL_WIDTH_DOTS = 384; 
    public static final int LABEL_HEIGHT_DOTS = 152; // ~19mm active height gives ample room for bottom footer without crossing gap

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

    public static String resolveItemIdentifier(InventoryItem item) {
        if (item == null) {
            return "BM-0";
        }
        if (item.serverId != null && !item.serverId.trim().isEmpty()) {
            return item.serverId.trim();
        }
        if (item.barcode != null && !item.barcode.trim().isEmpty()) {
            return item.barcode.trim();
        }
        if (item.qrCode != null && !item.qrCode.trim().isEmpty()) {
            return item.qrCode.trim();
        }
        return "BM-" + item.id;
    }

    public static String resolveUnit(Context context, InventoryItem item) {
        if (item == null) return "";
        if (item.unit != null && !item.unit.trim().isEmpty()) {
            return item.unit.trim();
        }
        if (item.unitId != null && item.unitId > 0 && context != null) {
            try {
                UnitRepository unitRepo = new UnitRepository(context);
                Unit u = unitRepo.getUnit(item.unitId);
                if (u != null && u.name != null && !u.name.trim().isEmpty()) {
                    return u.name.trim();
                }
            } catch (Exception ignored) {
            }
        }
        return "";
    }

    public static String resolveLocation(Context context, InventoryItem item) {
        if (item == null) return "";
        if (item.locationId != null && item.locationId > 0 && context != null) {
            try {
                LocationRepository locRepo = new LocationRepository(context);
                String path = locRepo.getFullPath(item.locationId);
                if (path != null && !path.trim().isEmpty() && !path.equalsIgnoreCase("Unknown Location")) {
                    return path.trim();
                }
            } catch (Exception ignored) {
            }
        }
        if (item.location != null && !item.location.trim().isEmpty()) {
            return item.location.trim();
        }
        return "";
    }

    public static Bitmap buildLabelBitmap(Context context, InventoryItem item) {
        Bitmap bitmap = Bitmap.createBitmap(LABEL_WIDTH_DOTS, LABEL_HEIGHT_DOTS, Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);

        if (item == null) {
            return bitmap;
        }

        String codeValue = resolveItemIdentifier(item);

        int qrSize = 108;
        Bitmap qrBmp = PrinterProtocolHelper.generateQrCode(codeValue, qrSize);

        int rightMargin = 8;
        int leftMargin = 10;
        int qrX = LABEL_WIDTH_DOTS - qrSize - rightMargin;
        int qrY = 8;

        if (qrBmp != null) {
            canvas.drawBitmap(qrBmp, qrX, qrY, null);
        }

        TextPaint titlePaint = new TextPaint();
        titlePaint.setColor(Color.BLACK);
        titlePaint.setTextSize(21);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setAntiAlias(false);

        TextPaint regularPaint = new TextPaint();
        regularPaint.setColor(Color.BLACK);
        regularPaint.setTextSize(16);
        regularPaint.setTypeface(Typeface.DEFAULT);
        regularPaint.setAntiAlias(false);

        TextPaint smallBoldPaint = new TextPaint();
        smallBoldPaint.setColor(Color.BLACK);
        smallBoldPaint.setTextSize(14);
        smallBoldPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        smallBoldPaint.setAntiAlias(false);

        TextPaint microPaint = new TextPaint();
        microPaint.setColor(Color.BLACK);
        microPaint.setTextSize(12);
        microPaint.setTypeface(Typeface.DEFAULT);
        microPaint.setAntiAlias(false);

        int textMaxWidth = qrBmp != null ? (qrX - leftMargin - 6) : (LABEL_WIDTH_DOTS - leftMargin - rightMargin);

        String name = (item.name != null && !item.name.trim().isEmpty()) ? item.name.trim() : "Unnamed Item";
        int currentY = 22;

        String[] nameLines = wrapText(name, new PaintTextMeasurer(titlePaint), textMaxWidth, 2);
        for (String line : nameLines) {
            canvas.drawText(line, leftMargin, currentY, titlePaint);
            currentY += 23;
        }

        String displayCode = "ID: " + codeValue;
        displayCode = truncateToWidth(displayCode, new PaintTextMeasurer(smallBoldPaint), textMaxWidth);
        canvas.drawText(displayCode, leftMargin, currentY + 3, smallBoldPaint);
        currentY += 21;

        String unitStr = resolveUnit(context, item);
        String stockStr = "Qty: " + FormatHelper.formatQuantity(item.quantity) + (unitStr.isEmpty() ? "" : " " + unitStr);
        stockStr = truncateToWidth(stockStr, new PaintTextMeasurer(regularPaint), textMaxWidth);
        canvas.drawText(stockStr, leftMargin, currentY + 4, regularPaint);

        String locationStr = resolveLocation(context, item);

        if (!locationStr.isEmpty()) {
            Paint linePaint = new Paint();
            linePaint.setColor(Color.BLACK);
            linePaint.setStrokeWidth(2);
            canvas.drawLine(leftMargin, LABEL_HEIGHT_DOTS - 20, LABEL_WIDTH_DOTS - rightMargin, LABEL_HEIGHT_DOTS - 20, linePaint);

            String locDisplay = "Loc: " + locationStr;
            locDisplay = truncateToWidth(locDisplay, new PaintTextMeasurer(microPaint), LABEL_WIDTH_DOTS - leftMargin - rightMargin);
            canvas.drawText(locDisplay, leftMargin, LABEL_HEIGHT_DOTS - 5, microPaint);
        } else {
            canvas.drawText("BenchMate", leftMargin, LABEL_HEIGHT_DOTS - 5, microPaint);
        }

        return bitmap;
    }

    public static String[] wrapText(String text, TextMeasurer measurer, int maxWidth, int maxLines) {
        if (text == null) return new String[]{""};
        String[] words = text.split(" ");
        java.util.List<String> lines = new java.util.ArrayList<String>();
        StringBuilder cur = new StringBuilder();

        for (String w : words) {
            String test = cur.length() == 0 ? w : cur + " " + w;
            if (measurer.measureText(test) <= maxWidth) {
                cur.append(cur.length() == 0 ? "" : " ").append(w);
            } else {
                if (cur.length() > 0) {
                    lines.add(cur.toString());
                    cur = new StringBuilder(w);
                } else {
                    lines.add(truncateToWidth(w, measurer, maxWidth));
                    cur = new StringBuilder();
                }
                if (lines.size() == maxLines - 1) {
                    break;
                }
            }
        }
        if (cur.length() > 0 && lines.size() < maxLines) {
            lines.add(truncateToWidth(cur.toString(), measurer, maxWidth));
        }

        return lines.toArray(new String[lines.size()]);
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
