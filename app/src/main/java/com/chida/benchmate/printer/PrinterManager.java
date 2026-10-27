package com.chida.benchmate.printer;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.AsyncTask;

import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class PrinterManager {

    private static final String PREF_NAME = "benchmate_printer_prefs";
    private static final String KEY_LAST_DEVICE_ADDRESS = "last_device_address";
    private static final String KEY_PRINTER_PROTOCOL = "printer_protocol";

    // Standard SPP (Serial Port Profile) UUID
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    public interface PrintCallback {
        void onProgress(String message);
        void onSuccess();
        void onError(String error);
    }

    private static PrinterManager sInstance;
    private final Context mContext;
    private final BluetoothAdapter mBluetoothAdapter;

    private PrinterManager(Context context) {
        mContext = context.getApplicationContext();
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    }

    public static synchronized PrinterManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new PrinterManager(context);
        }
        return sInstance;
    }

    public boolean isBluetoothSupported() {
        return mBluetoothAdapter != null;
    }

    public boolean isBluetoothEnabled() {
        return mBluetoothAdapter != null && mBluetoothAdapter.isEnabled();
    }

    public List<BluetoothDevice> getPairedPrinters() {
        List<BluetoothDevice> list = new ArrayList<BluetoothDevice>();
        if (mBluetoothAdapter == null || !mBluetoothAdapter.isEnabled()) {
            return list;
        }
        Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();
        if (pairedDevices != null) {
            for (BluetoothDevice device : pairedDevices) {
                list.add(device);
            }
        }
        return list;
    }

    public String getLastPrinterAddress() {
        SharedPreferences sp = mContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_LAST_DEVICE_ADDRESS, null);
    }

    public void setLastPrinterAddress(String address) {
        SharedPreferences sp = mContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_LAST_DEVICE_ADDRESS, address).commit();
    }

    public String getSavedProtocol() {
        SharedPreferences sp = mContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_PRINTER_PROTOCOL, PrinterProtocolHelper.PROTOCOL_ESCPOS);
    }

    public void setSavedProtocol(String protocol) {
        SharedPreferences sp = mContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_PRINTER_PROTOCOL, protocol).commit();
    }

    /**
     * Sends payload asynchronously to the target Bluetooth device without blocking UI thread.
     */
    public void printAsync(final BluetoothDevice device, final byte[] payload, final int copies, final PrintCallback callback) {
        if (device == null) {
            if (callback != null) callback.onError("No Bluetooth printer selected.");
            return;
        }
        if (payload == null || payload.length == 0) {
            if (callback != null) callback.onError("Print data is empty.");
            return;
        }

        new AsyncTask<Void, String, Exception>() {
            @Override
            protected void onPreExecute() {
                if (callback != null) callback.onProgress("Connecting to " + device.getName() + "...");
            }

            @Override
            protected void onProgressUpdate(String... values) {
                if (callback != null && values.length > 0) {
                    callback.onProgress(values[0]);
                }
            }

            @Override
            protected Exception doInBackground(Void... voids) {
                BluetoothSocket socket = null;
                OutputStream out = null;
                try {
                    // Cancel discovery if running, improves connection performance
                    if (mBluetoothAdapter != null && mBluetoothAdapter.isDiscovering()) {
                        mBluetoothAdapter.cancelDiscovery();
                    }

                    publishProgress("Opening RFCOMM socket...");
                    // Try standard SPP UUID first
                    try {
                        socket = device.createRfcommSocketToServiceRecord(SPP_UUID);
                        socket.connect();
                    } catch (Exception e1) {
                        // Fallback reflection for older Android 4.4 / various BT chips
                        try {
                            Method m = device.getClass().getMethod("createRfcommSocket", new Class[]{int.class});
                            socket = (BluetoothSocket) m.invoke(device, 1);
                            socket.connect();
                        } catch (Exception e2) {
                            throw new Exception("Could not connect to printer. Ensure device is powered ON, paired, and nearby. (" + e1.getMessage() + ")");
                        }
                    }

                    int numCopies = Math.max(1, copies);
                    publishProgress("Sending payload (" + payload.length + " bytes for " + numCopies + " label(s))...");
                    out = socket.getOutputStream();

                    // Chunked streaming with pacing: 512-byte chunks with 15ms pause to prevent RFCOMM credit starvation
                    final int chunkSize = 512;
                    for (int offset = 0; offset < payload.length; offset += chunkSize) {
                        int len = Math.min(chunkSize, payload.length - offset);
                        out.write(payload, offset, len);
                        out.flush();
                        try {
                            Thread.sleep(15);
                        } catch (InterruptedException ignored) {}
                    }

                    publishProgress("Printing " + numCopies + " label(s)...");
                    // Generous dwell time so printer firmware finishes all physical labels and gap feeds:
                    // 3500ms base + 2500ms per extra copy (1 copy = 3.5s, 2 copies = 6.0s, 3 copies = 8.5s)
                    long dwellTimeMs = 3500L + (long)(numCopies - 1) * 2500L;
                    Thread.sleep(dwellTimeMs);
                    return null;
                } catch (Exception ex) {
                    return ex;
                } finally {
                    try {
                        if (out != null) out.close();
                    } catch (Exception ignored) {}
                    try {
                        if (socket != null) socket.close();
                    } catch (Exception ignored) {}
                }
            }

            @Override
            protected void onPostExecute(Exception exception) {
                if (exception == null) {
                    setLastPrinterAddress(device.getAddress());
                    if (callback != null) callback.onSuccess();
                } else {
                    if (callback != null) callback.onError(exception.getMessage());
                }
            }
        }.execute();
    }
}

