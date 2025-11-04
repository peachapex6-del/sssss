package com.example.barcodepicking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.barcodepicking.api.Service;
import com.example.barcodepicking.models.sp_GetZone_Result;

import java.util.ArrayList;
import java.util.List;

import cn.pedant.SweetAlert.SweetAlertDialog;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainPanelActivity extends AppCompatActivity {

    Spinner spnZone;
    Button btnBack;
    Button btnSelectZone;
    String zoneCode = "";
    String zoneName = "";

    TextView txtVtitle;
    TextView textVUser;
    TextView txtVJobNow;

    private static String UserUpdate = "";
    private static String NameLastName = "";

    //part Old
    private static String ZoneCodeOld = "-";
    private static String PackLineOld = "-";
    private static String PackSeqOld = "-";
    private static String PlanPickingDateOld = "-";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable Fullscreen Mode
        enableFullscreen();

        setContentView(R.layout.activity_main_panel);

        if(GlobalVars.spUserLoginResultLogin != null)
        {
            UserUpdate = GlobalVars.spUserLoginResultLogin.UserName;
            NameLastName = GlobalVars.spUserLoginResultLogin.Name_LastName;
        }

        //Set Job Old
        if(GlobalVars.spUserLoginResultLogin.ZoneCode != "")
        {
            ZoneCodeOld = GlobalVars.spUserLoginResultLogin.ZoneCode;
        }
        if(GlobalVars.spUserLoginResultLogin.PackLine != "")
        {
            PackLineOld = GlobalVars.spUserLoginResultLogin.PackLine;
        }
        if(GlobalVars.spUserLoginResultLogin.PackSeq > 0)
        {
            PackSeqOld = String.valueOf(GlobalVars.spUserLoginResultLogin.PackSeq);
        }

        txtVtitle = (TextView) findViewById(R.id.txtVtitle);
        txtVtitle.setText("Zone");
        textVUser = (TextView) findViewById(R.id.textVUser);
        textVUser.setText("User: " + NameLastName);

        txtVJobNow = (TextView) findViewById(R.id.txtVJobNow);
        txtVJobNow.setText("ข้อมูลก่อนหน้า" + " PLine:" + PackLineOld + " Seq:" + PackSeqOld + " Zone:" + ZoneCodeOld);

        //spnZone
        spnZone = (Spinner)findViewById(R.id.spnZone);

        //btnBack
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Logout();
            }
        });

        //ZoneSS
        btnSelectZone = findViewById(R.id.btnSelectZone);
        btnSelectZone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                goToScan();
            }
        });

        //getZone
        getZone();
    }

    private List<sp_GetZone_Result> sList;
    public void getZone()
    {
        sList = new ArrayList<>();

        Service.Api service = Service.getClient();
        Call<List<sp_GetZone_Result>> call = service.GetZone("All");
        call.enqueue(new Callback<List<sp_GetZone_Result>>()
        {
            @Override
            public void onResponse(Call<List<sp_GetZone_Result>> call, Response<List<sp_GetZone_Result>> response)
            {
                sList = response.body();
                showZone(sList);
//                showZone(response.body());
            }
            @Override
            public void onFailure(Call<List<sp_GetZone_Result>> call, Throwable t)
            {
                Log.d("Error", t.getMessage());

                runOnUiThread(new Runnable()
                {
                    @Override
                    public void run() {
                        Toast.makeText(getApplicationContext(), "!Please check NextWork for sync data.", Toast.LENGTH_SHORT).show();
                    }
                });

            }
        });
    }

    //showZone
    private void showZone(final List<sp_GetZone_Result> sList)
    {
        if (sList == null)
        {
            Toast.makeText(getApplicationContext(), "!No data Zone.", Toast.LENGTH_SHORT).show();
        }
        else
        {
            List<sp_GetZone_Result> ListZone = new ArrayList<>();
            ListZone.add(new sp_GetZone_Result ("","=Please Select Zone="));
            ListZone.addAll(sList);

            ArrayAdapter<sp_GetZone_Result> arrayAdapterS = new ArrayAdapter(MainPanelActivity.this, android.R.layout.simple_spinner_item, ListZone);
            arrayAdapterS.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spnZone.setAdapter(arrayAdapterS);

            spnZone.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l)
                {
                    zoneCode = ListZone.get(i).getStrCode();
                    zoneName = ListZone.get(i).getStrDesc();
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView)
                {

                }

            });
        }
    }

    private void goToScan()
    {
        if (zoneCode == "")
        {
            sweetAlertDialog_WARNING_TYPE("Warning", "!Please select zone.");
            //Toast.makeText(getApplicationContext(), "!Please select zone.", Toast.LENGTH_SHORT).show();
        }
        else
        {
            GlobalVars.ZoneCode = zoneCode;
            GlobalVars.ZoneName = zoneName;

            Intent intent = new Intent(MainPanelActivity.this, ScanActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void Logout()
    {
        new SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                .setTitleText("Are you sure to log out?")
                .showCancelButton(true)
                .setCancelText("No")
                .setConfirmText("YES")
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.cancel();
                    }
                }).setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {

                    @Override
                    public void onClick(SweetAlertDialog sweetAlertDialog) {

                        GlobalVars.spUserLoginResultLogin = null;
                        GlobalVars.ZoneCode = "";
                        GlobalVars.ZoneName = "";

                        Intent intent = new Intent(MainPanelActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();

                    }
                }).show();
    }

    private void sweetAlertDialog_WARNING_TYPE(String title, String magess)
    {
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
        }, 3000);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-enable fullscreen (in case it was disabled)
        enableFullscreen();
    }

    /**
     * Enable Fullscreen Mode
     * - Hide Status Bar (top)
     * - Hide Navigation Bar (bottom)
     * - Immersive fullscreen
     */
    private void enableFullscreen() {
        android.util.Log.d("MainPanelActivity", "Enabling fullscreen mode...");

        // Hide Action Bar first
        try {
            if (getSupportActionBar() != null) {
                getSupportActionBar().hide();
            }
        } catch (Exception e) {
            android.util.Log.e("MainPanelActivity", "Error hiding ActionBar", e);
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            // Android 11 (API 30) and above
            android.util.Log.d("MainPanelActivity", "Using Android 11+ fullscreen API");
            try {
                getWindow().setDecorFitsSystemWindows(false);
                android.view.WindowInsetsController controller = getWindow().getInsetsController();
                if (controller != null) {
                    controller.hide(android.view.WindowInsets.Type.statusBars() | android.view.WindowInsets.Type.navigationBars());
                    controller.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    android.util.Log.d("MainPanelActivity", "Fullscreen enabled (Android 11+)");
                }
            } catch (Exception e) {
                android.util.Log.e("MainPanelActivity", "Error enabling fullscreen (Android 11+)", e);
            }
        } else {
            // Android 10 (API 29) and below
            android.util.Log.d("MainPanelActivity", "Using legacy fullscreen API");
            try {
                android.view.View decorView = getWindow().getDecorView();
                int uiOptions = android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                        | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                decorView.setSystemUiVisibility(uiOptions);
                android.util.Log.d("MainPanelActivity", "Fullscreen enabled (legacy API)");

                // Set listener to re-apply fullscreen if user swipes
                decorView.setOnSystemUiVisibilityChangeListener(new android.view.View.OnSystemUiVisibilityChangeListener() {
                    @Override
                    public void onSystemUiVisibilityChange(int visibility) {
                        if ((visibility & android.view.View.SYSTEM_UI_FLAG_FULLSCREEN) == 0) {
                            // UI became visible, hide it again
                            android.util.Log.d("MainPanelActivity", "System UI became visible, hiding again...");
                            decorView.setSystemUiVisibility(uiOptions);
                        }
                    }
                });
            } catch (Exception e) {
                android.util.Log.e("MainPanelActivity", "Error enabling fullscreen (legacy API)", e);
            }
        }
    }

}