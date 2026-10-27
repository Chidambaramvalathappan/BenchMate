package com.chida.benchmate.printer;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class PrinterProtocolHelper {

    public static final String PROTOCOL_TSPL = "TSPL";
    public static final String PROTOCOL_ESCPOS = "ESC/POS";

    /**
     * Interface to decouple pixel reading from android.graphics.Bitmap for unit testability on host JVM.
     */
    public interface PixelReader {
        int getWidth();
        int getHeight();
        int getPixel(int x, int y);
    }

    public static class BitmapPixelReader implements PixelReader {
        private final Bitmap bitmap;
        public BitmapPixelReader(Bitmap bitmap) {
            this.bitmap = bitmap;
        }
        @Override
        public int getWidth() {
            return bitmap != null ? bitmap.getWidth() : 0;
        }
        @Override
        public int getHeight() {
            return bitmap != null ? bitmap.getHeight() : 0;
        }
        @Override
        public int getPixel(int x, int y) {
            return bitmap != null ? bitmap.getPixel(x, y) : 0;
        }
    }

    public static byte[] buildTsplLabel(Bitmap bitmap, int copies) throws IOException {
        return buildTsplLabel(new BitmapPixelReader(bitmap), copies);
    }

    public static byte[] buildTsplLabel(PixelReader reader, int copies) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int widthDots = reader.getWidth();
        int heightDots = reader.getHeight();
        int widthBytes = (widthDots + 7) / 8;

        String header = "SIZE 50 mm, 25 mm\r\n" +
                        "GAP 2 mm, 0 mm\r\n" +
                        "DIRECTION 1\r\n" +
                        "CLS\r\n" +
                        "BITMAP 0,0," + widthBytes + "," + heightDots + ",0,";
        baos.write(header.getBytes("US-ASCII"));

        // Raw monochrome bitmap bytes for TSPL:
        // In TSPL BITMAP command: bit 0 = black (print dot), bit 1 = white (no dot)
        for (int y = 0; y < heightDots; y++) {
            for (int byteIdx = 0; byteIdx < widthBytes; byteIdx++) {
                int b = 0;
                for (int bit = 0; bit < 8; bit++) {
                    int x = byteIdx * 8 + bit;
                    if (x < widthDots) {
                        int pixel = reader.getPixel(x, y);
                        int r = (pixel >> 16) & 0xFF;
                        int g = (pixel >> 8) & 0xFF;
                        int bVal = pixel & 0xFF;
                        int luminance = (r * 299 + g * 587 + bVal * 114) / 1000;
                        if (luminance >= 128) {
                            b |= (1 << (7 - bit));
                        }
                    } else {
                        b |= (1 << (7 - bit));
                    }
                }
                baos.write(b);
            }
        }

        String footer = "\r\nPRINT " + Math.max(1, copies) + ",1\r\n";
        baos.write(footer.getBytes("US-ASCII"));
        return baos.toByteArray();
    }

    public static byte[] buildEscPosLabel(Bitmap bitmap, int copies) throws IOException {
        return buildEscPosLabel(new BitmapPixelReader(bitmap), copies);
    }

    public static byte[] buildEscPosLabel(PixelReader reader, int copies) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int widthDots = reader.getWidth();
        int heightDots = reader.getHeight();
        int widthBytes = (widthDots + 7) / 8;

        // Header: Wake up & enable printer (Lujiang / Xiamen Print Future hardware handshake)
        baos.write(new byte[]{0x10, (byte) 0xFF, (byte) 0xF1, 0x03});
        for (int w = 0; w < 12; w++) {
            baos.write(0x00);
        }

        for (int c = 0; c < Math.max(1, copies); c++) {
            // ESC @ (Initialize printer)
            baos.write(new byte[]{0x1B, 0x40});

            // Label mode start position adjustment: 0x1F 0x11 0x51
            baos.write(new byte[]{0x1F, 0x11, 0x51});

            // GS v 0 m xL xH yL yH
            int xL = widthBytes & 0xFF;
            int xH = (widthBytes >> 8) & 0xFF;
            int yL = heightDots & 0xFF;
            int yH = (heightDots >> 8) & 0xFF;

            baos.write(new byte[]{0x1D, 0x76, 0x30, 0x00, (byte) xL, (byte) xH, (byte) yL, (byte) yH});

            // In ESC/POS raster: bit 1 = black (print dot), bit 0 = white (no dot)
            for (int y = 0; y < heightDots; y++) {
                for (int byteIdx = 0; byteIdx < widthBytes; byteIdx++) {
                    int b = 0;
                    for (int bit = 0; bit < 8; bit++) {
                        int x = byteIdx * 8 + bit;
                        if (x < widthDots) {
                            int pixel = reader.getPixel(x, y);
                            int r = (pixel >> 16) & 0xFF;
                            int g = (pixel >> 8) & 0xFF;
                            int bVal = pixel & 0xFF;
                            int luminance = (r * 299 + g * 587 + bVal * 114) / 1000;
                            if (luminance < 128) {
                                b |= (1 << (7 - bit));
                            }
                        }
                    }
                    baos.write(b);
                }
            }

            // Feed to mark / label gap (GS FF = 0x1D 0x0C)
            // Finalize label position adjustment: 0x1F 0x11 0x50
            baos.write(new byte[]{
                    0x1D, 0x0C,
                    0x1F, 0x11, 0x50
            });
        }

        // Job completion stop confirmation sent once after all copies are done
        baos.write(new byte[]{0x10, (byte) 0xFF, (byte) 0xF1, 0x45});

        return baos.toByteArray();
    }

    public static Bitmap generateQrCode(String content, int size) {
        if (content == null || content.trim().isEmpty()) {
            return null;
        }
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size);
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bmp.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            return bmp;
        } catch (Exception e) {
            return null;
        }
    }
}
