package com.example.barcodepicking.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;

public class DataWedgeConfig {

    private static final String TAG = "DataWedgeConfig";
    private static final String PROFILE_NAME = "BarcodePickingProfile";
    private static final String DATAWEDGE_ACTION = "com.symbol.datawedge.api.ACTION";
    private static final String DATAWEDGE_RESULT_ACTION = "com.symbol.datawedge.api.RESULT_ACTION";

    // Intent Output settings
    public static final String SCAN_INTENT_ACTION = "com.example.barcodepicking.SCAN";
    public static final String SCAN_INTENT_DATA = "com.symbol.datawedge.data_string";
    public static final String SCAN_INTENT_TYPE = "com.symbol.datawedge.label_type";

    private static BroadcastReceiver resultReceiver = null;

    /**
     * ตั้งค่า DataWedge อัตโนมัติ
     * เรียกทุกครั้งที่เปิดแอพ (ใช้ CREATE_IF_NOT_EXIST จะไม่สร้างซ้ำ)
     */
    public static void setupDataWedge(Context context) {
        Log.d(TAG, "=== setupDataWedge called ===");

        // Register receiver เพื่อรับผลลัพธ์จาก DataWedge
        registerResultReceiver(context);

        // Query DataWedge version
        queryDataWedgeVersion(context);

        // Query available profiles
        queryProfiles(context);

        // Create/Update profile (ใช้ CREATE_IF_NOT_EXIST จะไม่สร้างซ้ำ)
        Log.d(TAG, "Creating/updating DataWedge profile...");
        createDataWedgeProfile(context);
    }

    /**
     * สร้าง/อัพเดท DataWedge Profile
     * ใช้ CREATE_IF_NOT_EXIST จะสร้างถ้ายังไม่มี หรืออัพเดทถ้ามีแล้ว
     */
    private static void createDataWedgeProfile(Context context) {
        Log.d(TAG, "Creating/updating DataWedge profile: " + PROFILE_NAME);

        // 1. Create profile with app association (CREATE_IF_NOT_EXIST)
        Bundle profileConfig = new Bundle();
        profileConfig.putString("PROFILE_NAME", PROFILE_NAME);
        profileConfig.putString("PROFILE_ENABLED", "true");
        profileConfig.putString("CONFIG_MODE", "CREATE_IF_NOT_EXIST");

        // Associate profile with this app
        Bundle appConfig = new Bundle();
        appConfig.putString("PACKAGE_NAME", context.getPackageName());
        appConfig.putStringArray("ACTIVITY_LIST", new String[]{"*"});
        profileConfig.putParcelableArray("APP_LIST", new Bundle[]{appConfig});

        sendDataWedgeIntentWithExtra(context, "com.symbol.datawedge.api.SET_CONFIG", profileConfig);
        Log.d(TAG, "✓ Profile with app association sent");

        // 2. Configure plugins
        configurePlugins(context);

        Log.d(TAG, "✓ DataWedge profile configuration complete");
    }

    /**
     * ตั้งค่า Plugins (Keystroke, Intent, Barcode)
     */
    private static void configurePlugins(Context context) {
        Log.d(TAG, "Configuring plugins...");

        // ตั้งค่า Plugin - Keystroke Output (DISABLE)
        Bundle keystrokePlugin = new Bundle();
        keystrokePlugin.putString("PLUGIN_NAME", "KEYSTROKE");
        keystrokePlugin.putString("RESET_CONFIG", "true");

        Bundle keystrokeParams = new Bundle();
        keystrokeParams.putString("keystroke_output_enabled", "false"); // DISABLE keystroke
        keystrokePlugin.putBundle("PARAM_LIST", keystrokeParams);

        // ตั้งค่า Plugin - Intent Output (ENABLE)
        Bundle intentPlugin = new Bundle();
        intentPlugin.putString("PLUGIN_NAME", "INTENT");
        intentPlugin.putString("RESET_CONFIG", "true");

        Bundle intentParams = new Bundle();
        intentParams.putString("intent_output_enabled", "true");
        intentParams.putString("intent_action", SCAN_INTENT_ACTION);
        intentParams.putString("intent_delivery", "2"); // 2 = Broadcast intent

        intentPlugin.putBundle("PARAM_LIST", intentParams);

        // ตั้งค่า Plugin - Barcode Input
        Bundle barcodePlugin = new Bundle();
        barcodePlugin.putString("PLUGIN_NAME", "BARCODE");
        barcodePlugin.putString("RESET_CONFIG", "true");

        Bundle barcodeParams = new Bundle();
        barcodeParams.putString("scanner_input_enabled", "true");
        barcodeParams.putString("scanner_selection", "auto");
        barcodeParams.putString("decoder_ean8", "true");
        barcodeParams.putString("decoder_ean13", "true");
        barcodeParams.putString("decoder_code128", "true");
        barcodeParams.putString("decoder_code39", "true");
        barcodeParams.putString("decoder_qrcode", "true");

        barcodePlugin.putBundle("PARAM_LIST", barcodeParams);

        // ส่ง config แยกทีละ plugin เพื่อให้แน่ใจว่าถูกต้อง

        // 1. Configure Keystroke plugin (DISABLE)
        Bundle keystrokeConfig = new Bundle();
        keystrokeConfig.putString("PROFILE_NAME", PROFILE_NAME);
        keystrokeConfig.putString("PROFILE_ENABLED", "true");
        keystrokeConfig.putString("CONFIG_MODE", "UPDATE");
        keystrokeConfig.putBundle("PLUGIN_CONFIG", keystrokePlugin);
        sendDataWedgeIntentWithExtra(context, "com.symbol.datawedge.api.SET_CONFIG", keystrokeConfig);
        Log.d(TAG, "✓ Keystroke plugin configured (disabled)");

        // 2. Configure Intent plugin (ENABLE)
        Bundle intentConfig = new Bundle();
        intentConfig.putString("PROFILE_NAME", PROFILE_NAME);
        intentConfig.putString("PROFILE_ENABLED", "true");
        intentConfig.putString("CONFIG_MODE", "UPDATE");
        intentConfig.putBundle("PLUGIN_CONFIG", intentPlugin);
        sendDataWedgeIntentWithExtra(context, "com.symbol.datawedge.api.SET_CONFIG", intentConfig);
        Log.d(TAG, "✓ Intent plugin configured (enabled, action: " + SCAN_INTENT_ACTION + ")");

        // 3. Configure Barcode plugin
        Bundle barcodeConfig = new Bundle();
        barcodeConfig.putString("PROFILE_NAME", PROFILE_NAME);
        barcodeConfig.putString("PROFILE_ENABLED", "true");
        barcodeConfig.putString("CONFIG_MODE", "UPDATE");
        barcodeConfig.putBundle("PLUGIN_CONFIG", barcodePlugin);
        sendDataWedgeIntentWithExtra(context, "com.symbol.datawedge.api.SET_CONFIG", barcodeConfig);
        Log.d(TAG, "✓ Barcode plugin configured");

        Log.d(TAG, "✓ All plugins configured");
    }

    /**
     * Switch ไปใช้ Profile
     */
    public static void switchToProfile(Context context) {
        Bundle switchBundle = new Bundle();
        switchBundle.putString("PROFILE_NAME", PROFILE_NAME);
        sendDataWedgeIntentWithExtra(context, "com.symbol.datawedge.api.SWITCH_TO_PROFILE", switchBundle);
        Log.d(TAG, "Switched to profile: " + PROFILE_NAME);
    }

    /**
     * ส่ง Intent ไปยัง DataWedge
     */
    private static void sendDataWedgeIntent(Context context, String action, String extraKey) {
        Intent dwIntent = new Intent();
        dwIntent.setAction(DATAWEDGE_ACTION);
        dwIntent.putExtra(action, extraKey);
        context.sendBroadcast(dwIntent);
    }

    /**
     * ส่ง Intent พร้อม Bundle ไปยัง DataWedge
     */
    private static void sendDataWedgeIntentWithExtra(Context context, String action, Bundle extras) {
        Intent dwIntent = new Intent();
        dwIntent.setAction(DATAWEDGE_ACTION);
        dwIntent.putExtra(action, extras);
        context.sendBroadcast(dwIntent);
    }

    /**
     * ลบ Profile (ใช้เมื่อ uninstall หรือ reset)
     */
    public static void deleteProfile(Context context) {
        sendDataWedgeIntent(context, "com.symbol.datawedge.api.DELETE_PROFILE", PROFILE_NAME);
        Log.d(TAG, "DataWedge profile deletion requested");
    }

    /**
     * Reset configuration (ตั้งค่าใหม่โดยลบ profile แล้วสร้างใหม่)
     */
    public static void resetConfiguration(Context context) {
        deleteProfile(context);
        // รอให้ DataWedge ลบ profile
        android.os.Handler handler = new android.os.Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                setupDataWedge(context);
            }
        }, 1000);
        Log.d(TAG, "DataWedge configuration reset requested");
    }

    /**
     * Register BroadcastReceiver เพื่อรับผลลัพธ์จาก DataWedge
     */
    private static void registerResultReceiver(Context context) {
        if (resultReceiver != null) {
            // Already registered
            return;
        }

        Log.d(TAG, "Registering DataWedge result receiver");

        resultReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();

                if (DATAWEDGE_RESULT_ACTION.equals(action)) {
                    // Log all extras for debugging
                    Bundle extras = intent.getExtras();
                    if (extras != null) {
                        Log.d(TAG, "=== DataWedge Result Received ===");
                        for (String key : extras.keySet()) {
                            Object value = extras.get(key);
                            Log.d(TAG, "  " + key + " = " + value);
                        }
                    }

                    // Get command and result
                    String command = intent.getStringExtra("COMMAND");
                    String result = intent.getStringExtra("RESULT");

                    Bundle resultInfo = intent.getBundleExtra("RESULT_INFO");
                    String resultCode = "";
                    if (resultInfo != null) {
                        resultCode = resultInfo.getString("RESULT_CODE", "");
                    }

                    // Get profile list if available
                    if (intent.hasExtra("com.symbol.datawedge.api.GET_PROFILES_LIST")) {
                        String[] profiles = intent.getStringArrayExtra("com.symbol.datawedge.api.GET_PROFILES_LIST");
                        if (profiles != null) {
                            Log.d(TAG, "Available profiles: " + java.util.Arrays.toString(profiles));
                        }
                    }

                    Log.d(TAG, "Command: " + command + ", Result: " + result + ", Code: " + resultCode);

                    // Handle result
                    if ("FAILURE".equals(result)) {
                        Log.e(TAG, "DataWedge command failed: " + command);
                    } else if ("SUCCESS".equals(result)) {
                        Log.d(TAG, "DataWedge command succeeded: " + command);
                    } else if (result == null) {
                        // Some commands don't return explicit SUCCESS/FAILURE
                        Log.d(TAG, "DataWedge command completed: " + command);
                    }
                }
            }
        };

        IntentFilter filter = new IntentFilter();
        filter.addAction(DATAWEDGE_RESULT_ACTION);
        filter.addCategory(Intent.CATEGORY_DEFAULT);

        try {
            context.getApplicationContext().registerReceiver(resultReceiver, filter);
            Log.d(TAG, "Result receiver registered successfully");
        } catch (Exception e) {
            Log.e(TAG, "Failed to register result receiver: " + e.getMessage());
        }
    }

    /**
     * Unregister BroadcastReceiver (เรียกเมื่อ app ปิด)
     */
    public static void unregisterResultReceiver(Context context) {
        if (resultReceiver != null) {
            try {
                context.getApplicationContext().unregisterReceiver(resultReceiver);
                resultReceiver = null;
                Log.d(TAG, "Result receiver unregistered");
            } catch (Exception e) {
                Log.e(TAG, "Failed to unregister result receiver: " + e.getMessage());
            }
        }
    }

    /**
     * Query DataWedge version
     */
    private static void queryDataWedgeVersion(Context context) {
        Bundle bundle = new Bundle();
        Intent intent = new Intent();
        intent.setAction(DATAWEDGE_ACTION);
        intent.putExtra("com.symbol.datawedge.api.GET_VERSION_INFO", "");
        context.sendBroadcast(intent);
        Log.d(TAG, "Query DataWedge version sent");
    }

    /**
     * Query available profiles
     */
    private static void queryProfiles(Context context) {
        Intent intent = new Intent();
        intent.setAction(DATAWEDGE_ACTION);
        intent.putExtra("com.symbol.datawedge.api.GET_PROFILES_LIST", "");
        context.sendBroadcast(intent);
        Log.d(TAG, "Query profiles list sent");
    }

    /**
     * Query active profile
     */
    public static void queryActiveProfile(Context context) {
        Intent intent = new Intent();
        intent.setAction(DATAWEDGE_ACTION);
        intent.putExtra("com.symbol.datawedge.api.GET_ACTIVE_PROFILE", "");
        context.sendBroadcast(intent);
        Log.d(TAG, "Query active profile sent");
    }
}
