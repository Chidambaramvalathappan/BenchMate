package com.chida.benchmate.scanner;

import android.content.Context;
import android.graphics.ImageFormat;
import android.hardware.Camera;
import android.util.AttributeSet;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;

import java.io.IOException;
import java.util.List;

/**
 * Robust SurfaceView-based Camera Preview and continuous frame scanner.
 * Fully compatible with Android 4.4.x / API 19 and modern devices.
 */
public class CameraPreview extends SurfaceView implements SurfaceHolder.Callback, Camera.PreviewCallback {

    private static final String TAG = "CameraPreview";

    public interface ScanCallback {
        void onBarcodeScanned(String result, String formatName);
    }

    private SurfaceHolder holder;
    private Camera camera;
    private ScanCallback scanCallback;
    private MultiFormatReader multiFormatReader;

    private boolean isScanning = true;
    private boolean isProcessingFrame = false;
    private boolean isTorchOn = false;
    private long lastScanTime = 0;
    private String lastScannedCode = null;
    private static final long SCAN_COOLDOWN_MS = 2000;

    public CameraPreview(Context context) {
        super(context);
        init();
    }

    public CameraPreview(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CameraPreview(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    @SuppressWarnings("deprecation")
    private void init() {
        holder = getHolder();
        holder.addCallback(this);
        // Deprecated but required for Android versions prior to 3.0 (API 11)
        holder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);
        multiFormatReader = new MultiFormatReader();
    }

    public void setScanCallback(ScanCallback callback) {
        this.scanCallback = callback;
    }

    public void setScanning(boolean scanning) {
        this.isScanning = scanning;
    }

    public boolean isScanning() {
        return isScanning;
    }

    public void resetCooldown() {
        this.lastScannedCode = null;
        this.lastScanTime = 0;
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        openCamera();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        releaseCamera();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        if (holder.getSurface() == null || camera == null) {
            return;
        }

        try {
            camera.stopPreview();
        } catch (Exception ignored) {
        }

        try {
            Camera.Parameters parameters = camera.getParameters();
            Camera.Size bestSize = getBestPreviewSize(parameters.getSupportedPreviewSizes(), width, height);
            if (bestSize != null) {
                parameters.setPreviewSize(bestSize.width, bestSize.height);
            }

            // Continuous picture/video autofocus if available
            List<String> focusModes = parameters.getSupportedFocusModes();
            if (focusModes != null) {
                if (focusModes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE)) {
                    parameters.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE);
                } else if (focusModes.contains(Camera.Parameters.FOCUS_MODE_AUTO)) {
                    parameters.setFocusMode(Camera.Parameters.FOCUS_MODE_AUTO);
                }
            }

            camera.setParameters(parameters);
            camera.setDisplayOrientation(90);
            camera.setPreviewDisplay(holder);
            camera.setPreviewCallback(this);
            camera.startPreview();
            safeAutoFocus();
        } catch (Exception e) {
            Log.e(TAG, "Error configuring camera preview: " + e.getMessage());
        }
    }

    public synchronized void openCamera() {
        if (camera != null) {
            return;
        }
        try {
            camera = Camera.open();
            if (camera != null) {
                camera.setDisplayOrientation(90);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to open camera: " + e.getMessage());
        }
    }

    public synchronized void releaseCamera() {
        if (camera != null) {
            try {
                camera.setPreviewCallback(null);
                camera.stopPreview();
                camera.release();
            } catch (Exception e) {
                Log.e(TAG, "Error releasing camera: " + e.getMessage());
            } finally {
                camera = null;
            }
        }
    }

    public boolean toggleTorch() {
        if (camera == null) return false;
        try {
            Camera.Parameters params = camera.getParameters();
            List<String> flashModes = params.getSupportedFlashModes();
            if (flashModes == null || !flashModes.contains(Camera.Parameters.FLASH_MODE_TORCH)) {
                return false;
            }
            if (isTorchOn) {
                params.setFlashMode(Camera.Parameters.FLASH_MODE_OFF);
                isTorchOn = false;
            } else {
                params.setFlashMode(Camera.Parameters.FLASH_MODE_TORCH);
                isTorchOn = true;
            }
            camera.setParameters(params);
            return isTorchOn;
        } catch (Exception e) {
            Log.e(TAG, "Error toggling torch: " + e.getMessage());
            return false;
        }
    }

    public boolean isTorchOn() {
        return isTorchOn;
    }

    public void triggerAutoFocus() {
        safeAutoFocus();
    }

    private void safeAutoFocus() {
        if (camera != null) {
            try {
                Camera.Parameters params = camera.getParameters();
                if (Camera.Parameters.FOCUS_MODE_AUTO.equals(params.getFocusMode())) {
                    camera.autoFocus(new Camera.AutoFocusCallback() {
                        @Override
                        public void onAutoFocus(boolean success, Camera camera) {
                        }
                    });
                }
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public void onPreviewFrame(final byte[] data, final Camera camera) {
        if (!isScanning || isProcessingFrame || data == null || camera == null) {
            return;
        }

        isProcessingFrame = true;

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Camera.Size size = camera.getParameters().getPreviewSize();
                    int width = size.width;
                    int height = size.height;

                    // Camera sensor image is landscape; rotate 90 degrees clockwise for portrait analysis
                    byte[] rotatedData = new byte[data.length];
                    for (int y = 0; y < height; y++) {
                        for (int x = 0; x < width; x++) {
                            rotatedData[x * height + height - y - 1] = data[x + y * width];
                        }
                    }
                    int tmp = width;
                    width = height;
                    height = tmp;

                    // PlanarYUVLuminanceSource
                    PlanarYUVLuminanceSource source = new PlanarYUVLuminanceSource(
                            rotatedData, width, height, 0, 0, width, height, false);
                    BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

                    final Result result = multiFormatReader.decodeWithState(bitmap);
                    if (result != null && result.getText() != null) {
                        final String text = result.getText().trim();
                        long now = System.currentTimeMillis();

                        if (!text.equals(lastScannedCode) || (now - lastScanTime) > SCAN_COOLDOWN_MS) {
                            lastScannedCode = text;
                            lastScanTime = now;

                            post(new Runnable() {
                                @Override
                                public void run() {
                                    if (scanCallback != null && isScanning) {
                                        scanCallback.onBarcodeScanned(text, result.getBarcodeFormat().toString());
                                    }
                                }
                            });
                        }
                    }
                } catch (Exception ignored) {
                    // Frame decode failed / no barcode found in frame
                } finally {
                    multiFormatReader.reset();
                    isProcessingFrame = false;
                }
            }
        }).start();
    }

    private Camera.Size getBestPreviewSize(List<Camera.Size> sizes, int targetWidth, int targetHeight) {
        if (sizes == null || sizes.isEmpty()) {
            return null;
        }

        // Favor resolution around 640x480 or 800x480 for fast decoding without frame lag
        Camera.Size best = null;
        int minDiff = Integer.MAX_VALUE;
        for (Camera.Size s : sizes) {
            int diff = Math.abs(s.width - 640) + Math.abs(s.height - 480);
            if (diff < minDiff) {
                minDiff = diff;
                best = s;
            }
        }
        return best != null ? best : sizes.get(0);
    }
}

