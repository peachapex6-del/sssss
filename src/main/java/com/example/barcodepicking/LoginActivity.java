package com.example.barcodepicking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.barcodepicking.api.Service;
import com.example.barcodepicking.models.sp_UserLogin_Result;
import com.example.barcodepicking.network.CheckConnectNetworks;
import com.example.barcodepicking.utils.SoundManager;
import com.example.barcodepicking.utils.Util;
import com.example.barcodepicking.utils.DataWedgeConfig;
import com.example.barcodepicking.utils.BarcodeBroadcastReceiver;
import com.github.javiersantos.appupdater.AppUpdater;
import com.github.javiersantos.appupdater.enums.Display;
import com.github.javiersantos.appupdater.enums.UpdateFrom;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;

import cn.pedant.SweetAlert.SweetAlertDialog;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity implements BarcodeBroadcastReceiver.ScannerCallback {

      private static String urlChangelog_Updater = "http://192.168.100.2/BarcodePickingAppUpdater/update-changelog.json";
    // private static String urlChangelog_Updater = "http://192.168.20.72/BarcodePickingAppUpdater/update-changelog.json";

    private static final String TAG = "LoginActivity";
    private static final String version = "Version %s";

    private EditText txtUsername;
    private EditText edtxtUserUnLock;
    private static String username = "";

    FrameLayout main_container;
    FrameLayout lock_container;
    FrameLayout unlock_container;

    Button btnUnlock;

    TextView txtVtitle;
    private TextView tvVersion;

    // Barcode scanner receiver
    private BarcodeBroadcastReceiver barcodeReceiver;
    private boolean isReceiverRegistered = false;

//    // declare updater class member here (or in the Application)
//    @SuppressWarnings("unused")
//    private AutoUpdateApk aua;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable Fullscreen Mode
        enableFullscreen();

        setContentView(R.layout.activity_login);

        tvVersion = (TextView) findViewById(R.id.version);
        tvVersion.setText(String.format(version, Util.getApplicationVerionName(this)));

        //GlobalVars
        GlobalVars.spUserLoginResultLogin = null;
        GlobalVars.ZoneCode = "";

        txtVtitle = (TextView) findViewById(R.id.txtVtitle);
        txtVtitle.setText("Login");

        txtUsername = (EditText) findViewById(R.id.txtUsername);
        // เพิ่ม KeyListener เพื่อรองรับการพิมพ์ด้วยมือ (กด Enter)
        // Barcode scanning จะมาผ่าน BroadcastReceiver
        txtUsername.setOnKeyListener(new View.OnKeyListener() {
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                // Log เพื่อดู keyCode และ action จริงๆ
                Log.d(TAG, "Key event - Action: " + event.getAction() + ", KeyCode: " + keyCode +
                      " (" + KeyEvent.keyCodeToString(keyCode) + ")");

                // รองรับทั้ง ENTER และ NUMPAD_ENTER
                boolean isEnterKey = (keyCode == KeyEvent.KEYCODE_ENTER ||
                                     keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER);

                if ((event.getAction() == KeyEvent.ACTION_DOWN) && isEnterKey) {
                    Log.d(TAG, "✓ Enter key detected!");
                    String user = txtUsername.getText().toString().trim();
                    if (!user.isEmpty()) {
                        username = user;
                        login(username);
                    } else {
                        Toast.makeText(getApplicationContext(), "!Please input Username", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                return false;
            }
        });

        edtxtUserUnLock = (EditText) findViewById(R.id.edtxtUserUnLock);
        //edtxtUserUnLock.setInputType(InputType.TYPE_NULL); //ปิด keyb
        edtxtUserUnLock.setOnKeyListener(new View.OnKeyListener()
        {
            public boolean onKey(View v, int keyCode, KeyEvent event)
            {

                if ((event.getAction() == KeyEvent.ACTION_DOWN) && (keyCode == KeyEvent.KEYCODE_ENTER)) {

                    String UserUnLock = edtxtUserUnLock.getText().toString().trim();
                    Unlock(UserUnLock);

                    return true;
                }

                return false;
            }
        });

        //btnUnlock
        btnUnlock = findViewById(R.id.btnUnlock);
        btnUnlock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String UserUnLock = edtxtUserUnLock.getText().toString().trim();
                Unlock(UserUnLock);

            }
        });

        //FrameLayout
        main_container = (FrameLayout) findViewById(R.id.main_container);
        lock_container = (FrameLayout) findViewById(R.id.lock_container);
        unlock_container = (FrameLayout) findViewById(R.id.unlock_container);

        checkInternetConnection();

        visibility("Main");

        // Switch to DataWedge profile
        DataWedgeConfig.switchToProfile(this);

        // Initialize barcode receiver
        barcodeReceiver = new BarcodeBroadcastReceiver(this);

        // App Updater - ปิดไว้เพราะไม่มี updater server (404 error)
        // ถ้าต้องการใช้ ต้องสร้าง update-changelog.json ที่ http://192.168.0.181/BarcodePickingAppUpdater/
        /*
        new AppUpdater(this)
                //.setUpdateFrom(UpdateFrom.GITHUB)
                //.setGitHubUserAndRepo("javiersantos", "AppUpdater")
                .setUpdateFrom(UpdateFrom.JSON)
                .setUpdateJSON(urlChangelog_Updater)
                //.setUpdateJSON("http://192.168.20.248/AppUpdater/update-changelog.json")
                .setDisplay(Display.DIALOG)
                .showAppUpdated(false)
                .start();
        */
    }

    public void login(String User)
    {
        Log.d(TAG, "=== Login Request Start ===");
        Log.d(TAG, "User: " + User);
        Log.d(TAG, "API Base URL: " + com.example.barcodepicking.api.Client.BASE_URL);

        Service.Api service = Service.getClient();
        Log.d(TAG, "API Service initialized");

        Call<List<sp_UserLogin_Result>> call = service.Login(User);
        Log.d(TAG, "Full URL: " + call.request().url().toString());

        call.enqueue(new Callback<List<sp_UserLogin_Result>>()
        {
            @Override
            public void onResponse(Call<List<sp_UserLogin_Result>> call, Response<List<sp_UserLogin_Result>> response)
            {
                Log.d(TAG, "=== Login Response Received ===");
                Log.d(TAG, "Response Code: " + response.code());
                Log.d(TAG, "Response Message: " + response.message());
                Log.d(TAG, "Response Success: " + response.isSuccessful());

                if(response.isSuccessful() && response.body() != null)
                {
                    Log.d(TAG, "Response Body Size: " + response.body().size());

                    if(response.body().size() > 0)
                    {
                        Log.d(TAG, "Login successful, going to main panel");
                        goToMainPanel(response.body());
                    }
                    else
                    {
                        Log.w(TAG, "Login failed: No user found");
                        sweetAlertDialog_WARNING_TYPE("Warning", "!Please check Username.");
                    }
                }
                else
                {
                    Log.e(TAG, "Response not successful or body is null");
                    sweetAlertDialog_WARNING_TYPE("Warning", "!Server error. Please try again.");
                }
            }
            @Override
            public void onFailure(Call<List<sp_UserLogin_Result>> call, Throwable t)
            {
                Log.e(TAG, "=== Login Request Failed ===");
                Log.e(TAG, "Error Type: " + t.getClass().getName());
                Log.e(TAG, "Error Message: " + t.getMessage());
                Log.e(TAG, "Full Error: " + t.toString());
                Log.e(TAG, "Stack Trace: ", t);

                // แสดง error message ที่ละเอียดขึ้นบนหน้าจอ
                String errorMsg = "Cannot connect to server";
                if (t.getMessage() != null) {
                    errorMsg += "\n\n" + t.getMessage();
                }
                Log.e(TAG, "Error displayed to user: " + errorMsg);

                // แสดง Toast พร้อม error message
                Toast.makeText(getApplicationContext(),
                    "Connection Error: " + (t.getMessage() != null ? t.getMessage() : "Unknown error"),
                    Toast.LENGTH_LONG).show();

                sweetAlertDialog_WARNING_TYPE("Warning", errorMsg);
            }
        });
    }

    private void clearText()
    {
        //clear txtUsername
        txtUsername.setText("");
        txtUsername.requestFocus();
    }

    private static sp_UserLogin_Result userLoginResul;
    private void goToMainPanel(List<sp_UserLogin_Result> spUserLoginResults)
    {
        userLoginResul = spUserLoginResults.get(0);
        String UsersLock = "";
        UsersLock = userLoginResul.UsersLock;

        if(UsersLock.equals("Lock"))
        {
            visibility("Lock");
        }
        else
        {
            GlobalVars.spUserLoginResultLogin = userLoginResul;

            Intent intent = new Intent(LoginActivity.this, MainPanelActivity.class);
            startActivity(intent);
            finish();
        }
    }

    //=======================================================Unlock=======================================================//
    private void Unlock(String UserUnLock)
    {
        Service.Api service = Service.getClient();
        Call<String> call = service.UsersLock(username, UserUnLock, "");
        call.enqueue(new Callback<String>()
        {
            @Override
            public void onResponse(Call<String> call, Response<String> response)
            {
                if(response.body().equals("Ok"))
                {
                    visibility("Unlock");
                }
                else
                {
                    sweetAlertDialog_WARNING_TYPE("Warning", "!Cannot unlock.");
                    edtxtUserUnLock.setText("");
                    edtxtUserUnLock.requestFocus();
                }
            }
            @Override
            public void onFailure(Call<String> call, Throwable t)
            {
                Log.d("Error", t.getMessage());
                sweetAlertDialog_WARNING_TYPE("Warning", "!Cannot connect to server.");
                edtxtUserUnLock.setText("");
                edtxtUserUnLock.requestFocus();
            }
        });

    }

    //=======================================================Unlock=======================================================//
    private void visibility(String status)
    {
        if(status.equals("Lock")) //==> NG 3 ครั้ง คร้งที่ 4 ขึ้นเป็น LOCK
        {
            //play Sound WariningSound
            SoundManager.getInstance().playWariningSound();

            main_container.setVisibility(View.INVISIBLE);
            lock_container.setVisibility(View.VISIBLE);
            unlock_container.setVisibility(View.INVISIBLE);

            edtxtUserUnLock.setText("");
            edtxtUserUnLock.requestFocus();
        }
        else if(status.equals("Unlock")) //==> กรณ๊ให้หัวหน้างานมาปลด Lock ให้
        {
            SoundManager.getInstance().playOkSound();

            main_container.setVisibility(View.INVISIBLE);
            lock_container.setVisibility(View.INVISIBLE);
            unlock_container.setVisibility(View.VISIBLE);

            //set timedelay => dismiss//
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                public void run() {

                    GlobalVars.spUserLoginResultLogin = userLoginResul;

                    Intent intent = new Intent(LoginActivity.this, MainPanelActivity.class);
                    startActivity(intent);
                    finish();

                }
            }, 3000);  // 3000 seconds

        }
        else //==> Main
        {
            main_container.setVisibility(View.VISIBLE);
            lock_container.setVisibility(View.INVISIBLE);
            unlock_container.setVisibility(View.INVISIBLE);

            //clearText
            clearText();
        }
    }

    //checkInternetConnection
    private boolean checkInternetConnection() {
        CheckConnectNetworks serverAdapter = new CheckConnectNetworks(getApplicationContext());
        boolean checkWIFI = serverAdapter.hasInternetConnection();
        if(!checkWIFI)
        {
            new SweetAlertDialog(LoginActivity.this, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText("Warning")
                    .setContentText("Wifi is not connecting. Please open wifi to connect network.")
                    .setConfirmText("OK")
                    .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener()
                    {
                        @Override
                        public void onClick(SweetAlertDialog sweetAlertDialog) {

                            sweetAlertDialog.dismiss();
                        }
                    })
                    .show();

            return false;
        }
        return true;
    }

    private void sweetAlertDialog(String magess)
    {
        new SweetAlertDialog(LoginActivity.this, SweetAlertDialog.WARNING_TYPE)
                .setTitleText(magess)
                .setConfirmText("OK")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {

                    @Override
                    public void onClick(SweetAlertDialog sweetAlertDialog) {
                        sweetAlertDialog.dismiss();
                    }

                }).show();
    }

    private void sweetAlertDialog_WARNING_TYPE(String title, String magess)
    {
        //clearText
        clearText();

        //sweetAlertDialog
        SweetAlertDialog sweetAlertDialog = new SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE);
        sweetAlertDialog
                .setConfirmText("OK")
                .setTitleText(title)
                .setContentText(magess)
                .show();

        //set timedelay => dismiss//
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            public void run() {
                sweetAlertDialog.dismiss();
            }
        }, 5000);  // 5000 seconds
    }

    private void sweetAlertDialog_SUCCESS_TYPE()
    {
        //https://github.com/pedant/sweet-alert-dialog
        SweetAlertDialog sweetAlertDialog = new SweetAlertDialog(this, SweetAlertDialog.SUCCESS_TYPE);
        sweetAlertDialog
                .setTitleText("OK")
                .setContentText("You clicked the button!")
                .show();

        //set timedelay => dismiss//
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            public void run() {
                sweetAlertDialog.dismiss();
            }
        }, 5000);  // 5000 seconds
    }

    // Updater

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "=== LoginActivity onResume ===");

        // Re-enable fullscreen (in case it was disabled)
        enableFullscreen();

        // Force switch to DataWedge profile
        DataWedgeConfig.switchToProfile(this);

        // Query active profile to verify
        DataWedgeConfig.queryActiveProfile(this);

        // Register barcode receiver
        registerBarcodeReceiver();
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterBarcodeReceiver();
    }

    /**
     * Register BroadcastReceiver เพื่อรับข้อมูล barcode
     */
    private void registerBarcodeReceiver() {
        Log.d(TAG, "registerBarcodeReceiver called");
        Log.d(TAG, "isReceiverRegistered: " + isReceiverRegistered);
        Log.d(TAG, "barcodeReceiver: " + (barcodeReceiver != null ? "not null" : "null"));
        Log.d(TAG, "SCAN_INTENT_ACTION: " + DataWedgeConfig.SCAN_INTENT_ACTION);

        if (!isReceiverRegistered && barcodeReceiver != null) {
            try {
                android.content.IntentFilter filter = new android.content.IntentFilter(DataWedgeConfig.SCAN_INTENT_ACTION);
                filter.addCategory(android.content.Intent.CATEGORY_DEFAULT);
                registerReceiver(barcodeReceiver, filter);
                isReceiverRegistered = true;
                Log.d(TAG, "✓ Barcode receiver registered successfully!");
            } catch (Exception e) {
                Log.e(TAG, "✗ Error registering barcode receiver", e);
            }
        } else {
            Log.w(TAG, "Barcode receiver NOT registered - already registered or receiver is null");
        }
    }

    /**
     * Unregister BroadcastReceiver
     */
    private void unregisterBarcodeReceiver() {
        if (isReceiverRegistered && barcodeReceiver != null) {
            try {
                unregisterReceiver(barcodeReceiver);
                isReceiverRegistered = false;
                Log.d(TAG, "Barcode receiver unregistered");
            } catch (Exception e) {
                Log.e(TAG, "Error unregistering barcode receiver", e);
            }
        }
    }

    // ScannerCallback Implementation
    @Override
    public void onBarcodeScanned(String data, String type) {
        Log.d(TAG, "Barcode scanned via Intent: " + data + ", Type: " + type);

        // แสดงใน EditText
        txtUsername.setText(data);

        // Login ทันที
        username = data.trim();
        if (!username.isEmpty()) {
            login(username);
        } else {
            Toast.makeText(getApplicationContext(), "!Please input Username", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onScanError(String error) {
        Log.e(TAG, "Scan error: " + error);
        Toast.makeText(getApplicationContext(), "Scan error: " + error, Toast.LENGTH_SHORT).show();
    }

    /**
     * Enable Fullscreen Mode
     * - Hide Status Bar (top)
     * - Hide Navigation Bar (bottom)
     * - Immersive fullscreen
     */
    private void enableFullscreen() {
        android.util.Log.d(TAG, "Enabling fullscreen mode...");

        // Hide Action Bar first
        try {
            if (getSupportActionBar() != null) {
                getSupportActionBar().hide();
            }
        } catch (Exception e) {
            android.util.Log.e(TAG, "Error hiding ActionBar", e);
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            // Android 11 (API 30) and above
            android.util.Log.d(TAG, "Using Android 11+ fullscreen API");
            try {
                getWindow().setDecorFitsSystemWindows(false);
                android.view.WindowInsetsController controller = getWindow().getInsetsController();
                if (controller != null) {
                    controller.hide(android.view.WindowInsets.Type.statusBars() | android.view.WindowInsets.Type.navigationBars());
                    controller.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    android.util.Log.d(TAG, "Fullscreen enabled (Android 11+)");
                }
            } catch (Exception e) {
                android.util.Log.e(TAG, "Error enabling fullscreen (Android 11+)", e);
            }
        } else {
            // Android 10 (API 29) and below
            android.util.Log.d(TAG, "Using legacy fullscreen API");
            try {
                android.view.View decorView = getWindow().getDecorView();
                int uiOptions = android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                        | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                decorView.setSystemUiVisibility(uiOptions);
                android.util.Log.d(TAG, "Fullscreen enabled (legacy API)");

                // Set listener to re-apply fullscreen if user swipes
                decorView.setOnSystemUiVisibilityChangeListener(new android.view.View.OnSystemUiVisibilityChangeListener() {
                    @Override
                    public void onSystemUiVisibilityChange(int visibility) {
                        if ((visibility & android.view.View.SYSTEM_UI_FLAG_FULLSCREEN) == 0) {
                            // UI became visible, hide it again
                            android.util.Log.d(TAG, "System UI became visible, hiding again...");
                            decorView.setSystemUiVisibility(uiOptions);
                        }
                    }
                });
            } catch (Exception e) {
                android.util.Log.e(TAG, "Error enabling fullscreen (legacy API)", e);
            }
        }
    }

}