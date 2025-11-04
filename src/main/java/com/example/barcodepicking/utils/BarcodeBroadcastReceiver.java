package com.example.barcodepicking.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * BroadcastReceiver สำหรับรับข้อมูล barcode จาก DataWedge Intent Output
 */
public class BarcodeBroadcastReceiver extends BroadcastReceiver {

    private static final String TAG = "BarcodeBroadcastReceiver";
    private final ScannerCallback callback;

    public BarcodeBroadcastReceiver(ScannerCallback callback) {
        this.callback = callback;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "=== onReceive called ===");

        if (intent == null) {
            Log.w(TAG, "Intent is null!");
            return;
        }

        String action = intent.getAction();
        Log.d(TAG, "Intent action: " + action);
        Log.d(TAG, "Expected action: " + DataWedgeConfig.SCAN_INTENT_ACTION);

        // Log all extras
        if (intent.getExtras() != null) {
            Log.d(TAG, "Intent extras:");
            for (String key : intent.getExtras().keySet()) {
                Object value = intent.getExtras().get(key);
                Log.d(TAG, "  " + key + " = " + value);
            }
        } else {
            Log.w(TAG, "Intent has no extras!");
        }

        if (DataWedgeConfig.SCAN_INTENT_ACTION.equals(action)) {
            Log.d(TAG, "✓ Action matches! Processing scan data...");
            try {
                // รับข้อมูล barcode จาก Intent
                String scanData = intent.getStringExtra(DataWedgeConfig.SCAN_INTENT_DATA);
                String scanType = intent.getStringExtra(DataWedgeConfig.SCAN_INTENT_TYPE);

                Log.d(TAG, "scanData: " + scanData);
                Log.d(TAG, "scanType: " + scanType);

                if (scanData != null && !scanData.isEmpty()) {
                    Log.d(TAG, "✓ Barcode scanned: " + scanData + ", Type: " + scanType);
                    callback.onBarcodeScanned(scanData, scanType != null ? scanType : "UNKNOWN");
                } else {
                    Log.w(TAG, "✗ Received empty scan data");
                    callback.onScanError("Empty scan data");
                }
            } catch (Exception e) {
                Log.e(TAG, "✗ Error processing scan data", e);
                callback.onScanError("Error: " + e.getMessage());
            }
        } else {
            Log.w(TAG, "✗ Action does not match! Ignoring intent.");
        }
    }

    /**
     * Interface สำหรับ callback เมื่อสแกน barcode
     */
    public interface ScannerCallback {
        void onBarcodeScanned(String data, String type);
        void onScanError(String error);
    }
}
