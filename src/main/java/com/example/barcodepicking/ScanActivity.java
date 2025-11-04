package com.example.barcodepicking;

import androidx.appcompat.app.AppCompatActivity;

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
import com.example.barcodepicking.models.sp_ScanKanban_Result;
import com.example.barcodepicking.models.sp_ScanLabel_Result;
import com.example.barcodepicking.models.sp_UserLogin_Result;
import com.example.barcodepicking.utils.SoundManager;
import com.example.barcodepicking.utils.DataWedgeConfig;
import com.example.barcodepicking.utils.BarcodeBroadcastReceiver;

import java.util.List;

import cn.pedant.SweetAlert.SweetAlertDialog;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.http.Query;

public class ScanActivity extends AppCompatActivity implements BarcodeBroadcastReceiver.ScannerCallback {

    private static final String TAG = "ScanActivity";

    Button btnBack;
    Button btnUnlock;
    Button btnClear;

    FrameLayout kanban_container;
    FrameLayout ok_container;
    FrameLayout ng_container;
    FrameLayout lock_container;
    FrameLayout unlock_container;
    FrameLayout main_container;
    FrameLayout complete_container;

    EditText edtxtBarcode1;
    EditText edtxtBarcode2;
    EditText edtxtUserUnLock;

    TextView txtVBarcodeLabel;
    TextView txtVBarcodeKanban;

    TextView txtVTotalLabel;
    TextView txtVTotalKanban;
    TextView txtMessageNg;
    TextView txtVBarcodeOK;
    TextView txtVComplete;
    TextView txtVLableResult;

    TextView txtVtitle;
    TextView textVUser;

    private static String Label = "";
    private static String Kanban = "";

    private static int DelayTime = 2000;

    private static String PackLine = ""; //=>Check skip
    private static int PackSeq = 0; //=>Check skip

    private static String ZoneCode = "";
    private static String ZoneName = "";
    private static String PlanPickingDate = "";

    private static String UserUpdate = "";
    private static String NameLastName = "";

    private static String PartNo = "";
    private static String Address = "";
    private static int CountLabel = 0;
    private static int CountLabelTotal = 0;

    // Barcode scanner receiver
    private BarcodeBroadcastReceiver barcodeReceiver;
    private boolean isReceiverRegistered = false;
    private boolean waitingForKanban = false; // Track สถานะว่ากำลังรอ scan Kanban หรือเปล่า

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable Fullscreen Mode
        enableFullscreen();

        setContentView(R.layout.activity_scan);

        // Switch to DataWedge profile
        DataWedgeConfig.switchToProfile(this);

        // Initialize barcode receiver
        barcodeReceiver = new BarcodeBroadcastReceiver(this);

        if(GlobalVars.spUserLoginResultLogin != null)
        {
            UserUpdate = GlobalVars.spUserLoginResultLogin.UserName;
            NameLastName = GlobalVars.spUserLoginResultLogin.Name_LastName;
        }
        if(GlobalVars.ZoneCode != null)
        {
            ZoneCode = GlobalVars.ZoneCode;
            ZoneName = GlobalVars.ZoneCode;
        }
        if(GlobalVars.ZoneName != null)
        {
            ZoneName = GlobalVars.ZoneName;
        }

        //TextView
        txtVtitle = (TextView) findViewById(R.id.txtVtitle);
        txtVtitle.setText("Scan" + " : " + ZoneName);
        textVUser = (TextView) findViewById(R.id.textVUser);
        textVUser.setText("User: " + NameLastName);

        txtVTotalKanban = (TextView) findViewById(R.id.txtVTotalKanban);
        txtVTotalLabel = (TextView) findViewById(R.id.txtVTotalLabel);
        txtMessageNg = (TextView) findViewById(R.id.txtMessageNg);
        txtVBarcodeOK = (TextView) findViewById(R.id.txtVBarcodeOK);
        txtVComplete = (TextView) findViewById(R.id.txtVComplete);
        txtVLableResult = (TextView) findViewById(R.id.txtVLableResult);

        txtVBarcodeLabel = (TextView) findViewById(R.id.txtVBarcodeLabel);
        txtVBarcodeKanban = (TextView) findViewById(R.id.txtVBarcodeKanban);

        //btnBack
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

               Back();

            }
        });

        //btnUnlock
        btnUnlock = findViewById(R.id.btnUnlock);
        btnUnlock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String username = edtxtUserUnLock.getText().toString().trim();

                if(username != "" && username.length() > 0)
                {
                    Unlock(username);
                }
                else
                {
                    Toast.makeText(getApplicationContext(), "!Please input user code.", Toast.LENGTH_SHORT).show();
                }
            }
        });

       // btnClear
        btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                visibility("Main");
            }
        });

        //FrameLayout
        kanban_container = (FrameLayout) findViewById(R.id.kanban_container);
        ok_container = (FrameLayout) findViewById(R.id.ok_container);
        ng_container = (FrameLayout) findViewById(R.id.ng_container);
        lock_container = (FrameLayout) findViewById(R.id.lock_container);
        unlock_container = (FrameLayout) findViewById(R.id.unlock_container);
        main_container = (FrameLayout) findViewById(R.id.main_container);
        complete_container = (FrameLayout) findViewById(R.id.complete_container);

        //EditText - รองรับทั้งพิมพ์ด้วยมือ (กด Enter) และสแกน barcode (Intent Output)
        edtxtBarcode1 = (EditText) findViewById(R.id.edtxtBarcode1);
        edtxtBarcode1.setEnabled(true); // เปิดให้พิมพ์ได้
        edtxtBarcode1.setOnKeyListener(new View.OnKeyListener() {
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                // Log เพื่อดู keyCode
                android.util.Log.d(TAG, "Barcode1 Key event - Action: " + event.getAction() + ", KeyCode: " + keyCode +
                      " (" + KeyEvent.keyCodeToString(keyCode) + ")");

                // รองรับทั้ง ENTER และ NUMPAD_ENTER
                boolean isEnterKey = (keyCode == KeyEvent.KEYCODE_ENTER ||
                                     keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER);

                if ((event.getAction() == KeyEvent.ACTION_DOWN) && isEnterKey) {
                    android.util.Log.d(TAG, "✓ Enter key detected on Barcode1!");
                    String barcode = edtxtBarcode1.getText().toString().trim();
                    if (!barcode.isEmpty()) {
                        Label = barcode;
                        ScanLabel(); // จะตั้ง waitingForKanban = true เองถ้าสำเร็จ
                    } else {
                        Toast.makeText(getApplicationContext(), "!Please input Label.", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                return false;
            }
        });

        edtxtBarcode2 = (EditText) findViewById(R.id.edtxtBarcode2);
        edtxtBarcode2.setEnabled(true); // เปิดให้พิมพ์ได้
        edtxtBarcode2.setOnKeyListener(new View.OnKeyListener() {
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                // Log เพื่อดู keyCode
                android.util.Log.d(TAG, "Barcode2 Key event - Action: " + event.getAction() + ", KeyCode: " + keyCode +
                      " (" + KeyEvent.keyCodeToString(keyCode) + ")");

                // รองรับทั้ง ENTER และ NUMPAD_ENTER
                boolean isEnterKey = (keyCode == KeyEvent.KEYCODE_ENTER ||
                                     keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER);

                if ((event.getAction() == KeyEvent.ACTION_DOWN) && isEnterKey) {
                    android.util.Log.d(TAG, "✓ Enter key detected on Barcode2!");
                    // เช็คว่าสแกน Label ไปแล้วหรือยัง (ต้องสแกน Label ก่อน)
                    if (Label == null || Label.isEmpty()) {
                        Toast.makeText(getApplicationContext(), "!Please scan Label first.", Toast.LENGTH_SHORT).show();
                        return true;
                    }

                    String barcode = edtxtBarcode2.getText().toString().trim();
                    if (!barcode.isEmpty()) {
                        Kanban = barcode;
                        ScanKanban(); // จะตั้ง waitingForKanban = false เองถ้าสำเร็จ
                    } else {
                        Toast.makeText(getApplicationContext(), "!Please input Kanban.", Toast.LENGTH_SHORT).show();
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

                    String username = edtxtUserUnLock.getText().toString().trim();

                    if(username != "" && username.length() > 0)
                    {
                        Unlock(username);
                    }
                    else
                    {
                        Toast.makeText(getApplicationContext(), "!Please input user code.", Toast.LENGTH_SHORT).show();
                    }

                    return true;
                }

                return false;
            }
        });

        visibility("Main");

    }

    //=======================================================ScanLabel=======================================================//

    private void ScanLabel()
    {
        Service.Api service = Service.getClient();
        Call<List<sp_ScanLabel_Result>> call = service.ScanLabel(ZoneCode, Label, UserUpdate);
        call.enqueue(new Callback<List<sp_ScanLabel_Result>>()
        {
            @Override
            public void onResponse(Call<List<sp_ScanLabel_Result>> call, Response<List<sp_ScanLabel_Result>> response)
            {
                if(response.body().size() > 0)
                {
                    checkLabel(response.body());
                }
                else
                {
                    sweetAlertDialog_WARNING_TYPE("Warning", "!No data in VPR.");

                    txtVBarcodeLabel.setText("Label: " + Label);
                    edtxtBarcode1.setText("");
                    edtxtBarcode1.requestFocus();
                }
            }
            @Override
            public void onFailure(Call<List<sp_ScanLabel_Result>> call, Throwable t)
            {
                Log.d("Error", t.getMessage());
                sweetAlertDialog_WARNING_TYPE("Warning", "!Cannot connect to server.");

                txtVBarcodeLabel.setText("Label: " + Label);
                edtxtBarcode1.setText("");
                edtxtBarcode1.requestFocus();
            }
        });
    }

    private void checkLabel(List<sp_ScanLabel_Result> ListLabel)
    {
        sp_ScanLabel_Result Label_Result = ListLabel.get(0);
        String ShowLabel = "";
        String LabelStatus = "";

        LabelStatus = Label_Result.LabelStatus; //--> 1.Checked, 2.Ok, 3.NoAddress, 4.Ng, 5.ZoneIsWrong, 6.BarcodeWrong <--

        if(LabelStatus.equals("Ok"))
        {
            PackLine = Label_Result.PackLine;
            PackSeq = Label_Result.PackSeq;
            PlanPickingDate = Label_Result.PlanPickingDate;

            PartNo = Label_Result.PartNo;
            Address = Label_Result.Address;
            CountLabel = Label_Result.CountLabel;
            CountLabelTotal = Label_Result.CountLabelTotal;

            //ShowLabel
            ShowLabel = "PLine:" + PackLine + " Seq:" + String.valueOf(PackSeq) + " Zone:" + ZoneCode + " ( " + String.valueOf(CountLabel)  + "/" + String.valueOf(CountLabelTotal) + " ) ";
            txtVLableResult.setText(ShowLabel);
            txtVTotalLabel.setText("PartNo: " + PartNo  + " Address: " + Address);

            kanban_container.setVisibility(View.VISIBLE);

            txtVBarcodeKanban.setText("Kanban: " + Kanban);
            edtxtBarcode2.setText("");

            // เปลี่ยนสถานะเป็นรอสแกน Kanban
            waitingForKanban = true;
            android.util.Log.d(TAG, "Label scanned successfully, waiting for Kanban scan");

        }
        else if(LabelStatus.equals("IsSkip"))
        {
            // ข้าม Seq ตามที่กำหนด - แสดง Dialog ถาม Skip
            PackLine = Label_Result.PackLine;
            PackSeq = Label_Result.PackSeq;
            PlanPickingDate = Label_Result.PlanPickingDate;
            PartNo = Label_Result.PartNo;
            Address = Label_Result.Address;

            showSkipConfirmationDialog();
        }
        else if(LabelStatus.equals("NotSkip"))
        {
            // แสดง Warning และ Lock User ทันที (ไม่มี Dialog)
            SoundManager.getInstance().playWariningSound();
            sweetAlertDialog_WARNING_TYPE("Warning", "!Not Skip");

            // Lock User
            callApiLockUser();

            txtVBarcodeLabel.setText("Label: " + Label);
            edtxtBarcode1.setText("");
            edtxtBarcode1.requestFocus();
        }
        else if(LabelStatus.equals("NotMapJob"))
        {
            sweetAlertDialog_WARNING_TYPE("Warning", "!Can not scan another seq. You match Skipped.");

            txtVBarcodeLabel.setText("Label: " + Label);
            edtxtBarcode1.setText("");
            edtxtBarcode1.requestFocus();
        }
        else if(LabelStatus.equals("Checked"))
        {
            visibility("LabelMessageNg");
            txtMessageNg.setText("!Scan label ซ้ำ");
        }
        else if(LabelStatus.equals("NoAddress"))
        {
            visibility("LabelMessageNg");
            txtMessageNg.setText("!No Address.");
        }
        else if(LabelStatus.equals("ZoneIsWrong"))
        {
            visibility("LabelMessageNg");
            txtMessageNg.setText("!Zone Is Wrong.");
        }
        else if(LabelStatus.equals("BarcodeWrong"))
        {
            visibility("LabelMessageNg");
            txtMessageNg.setText("!Barcode Is Wrong.");
        }
        else //=>NotFound
        {
            visibility("LabelMessageNg");
            txtMessageNg.setText("!No data in VPR.");
        }
    }

    //=======================================================ScanKanban=======================================================//

    private void ScanKanban()
    {
        String LabelKanban = "";
        if (Kanban.length() >= 75) //ถ้า length === 78 คือ QRCode
        {
            //Convert QRCode To Barcode
            LabelKanban = ConvertQRCodeToBarcode(Kanban);
        }
        else
        {
            LabelKanban = Kanban;
        };

        // Check OrderNo vs PlanPickingDate
        if (!validateOrderNoDate(LabelKanban)) {
            return; // Stop processing if validation fails
        }

        Service.Api service = Service.getClient();
        Call<List<sp_ScanKanban_Result>> call = service.ScanKanban(ZoneCode, Label, LabelKanban, UserUpdate);
        call.enqueue(new Callback<List<sp_ScanKanban_Result>>()
        {
            @Override
            public void onResponse(Call<List<sp_ScanKanban_Result>> call, Response<List<sp_ScanKanban_Result>> response)
            {
                if(response.body().size() > 0)
                {
                    checkKanban(response.body());
                }
                else
                {
                    sweetAlertDialog_WARNING_TYPE("Warning", "!No data in VPR.");

                    txtVBarcodeKanban.setText("Kanban: " + Kanban);
                    edtxtBarcode2.setText("");
                    edtxtBarcode2.requestFocus();
                }
            }
            @Override
            public void onFailure(Call<List<sp_ScanKanban_Result>> call, Throwable t)
            {
                Log.d("Error", t.getMessage());
                sweetAlertDialog_WARNING_TYPE("Warning", "!Cannot connect to server.");

                txtVBarcodeKanban.setText("Kanban: " + Kanban);
                edtxtBarcode2.setText("");
                edtxtBarcode2.requestFocus();
            }
        });
    };

    /**
     * Validate OrderNo date against PlanPickingDate
     * @param barcode The barcode to validate (22 or 24 characters)
     * @return true if valid, false if OrderNo < PlanPickingDate
     */
    private boolean validateOrderNoDate(String barcode) {
        try {
            Log.d(TAG, "=== validateOrderNoDate START ===");
            Log.d(TAG, "Barcode: " + barcode);
            Log.d(TAG, "Barcode length: " + barcode.length());
            Log.d(TAG, "PlanPickingDate: " + PlanPickingDate);

            // Extract OrderNo from barcode
            String orderNo = "";

            if (barcode.length() == 24) {
                // Format: Dock(3) + Kbn(4) + OrderNo(8=YYYYMMDD) + ...
                // Example: APGT89420250721  030001T
                //          Position 7-14 = 20250721 (YYYYMMDD)
                orderNo = barcode.substring(7, 15); // YYYYMMDD (8 digits)
            } else if (barcode.length() == 22) {
                // Old format: Dock(3) + Kbn(4) + MMDDYY(6) + ...
                // Example: APGC225072005  030001T
                //          Position 7-12 = 072005 (MMDDYY)
                //          MM=07, DD=20, YY=05
                String mmddyy = barcode.substring(7, 13); // 072005
                String mm = mmddyy.substring(0, 2);       // 07
                String dd = mmddyy.substring(2, 4);       // 20
                String yy = mmddyy.substring(4, 6);       // 05
                orderNo = "20" + yy + mm + dd;            // 20050720 (YYYYMMDD)
            } else {
                // Invalid barcode length
                Log.w(TAG, "Invalid barcode length: " + barcode.length() + " - skipping validation");
                return true; // Let backend handle this
            }

            Log.d(TAG, "Extracted OrderNo: " + orderNo);

            // Parse OrderNo date (YYYYMMDD)
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd");
            sdf.setLenient(false);
            java.util.Date orderDate = sdf.parse(orderNo);
            Log.d(TAG, "Parsed OrderDate: " + orderDate);

            // Parse PlanPickingDate (format might be dd/MM/yyyy or yyyyMMdd)
            java.util.Date planDate = null;
            if (PlanPickingDate != null && !PlanPickingDate.isEmpty()) {
                Log.d(TAG, "Attempting to parse PlanPickingDate: " + PlanPickingDate);
                // Try multiple date formats
                String[] formats = {"dd/MM/yyyy", "yyyyMMdd", "yyyy-MM-dd"};
                for (String format : formats) {
                    try {
                        java.text.SimpleDateFormat planSdf = new java.text.SimpleDateFormat(format);
                        planSdf.setLenient(false);
                        planDate = planSdf.parse(PlanPickingDate);
                        Log.d(TAG, "Successfully parsed PlanPickingDate with format: " + format + " = " + planDate);
                        break;
                    } catch (Exception e) {
                        // Try next format
                        Log.d(TAG, "Failed to parse with format: " + format);
                    }
                }
            } else {
                Log.w(TAG, "PlanPickingDate is null or empty - skipping date validation");
            }

            // Compare dates
            Log.d(TAG, "Comparing dates - OrderDate: " + orderDate + " vs PlanDate: " + planDate);
            if (planDate != null && orderDate.before(planDate)) {
                Log.w(TAG, "VALIDATION FAILED: OrderDate < PlanDate");
                // OrderNo < PlanPickingDate -> Show Warning
                SoundManager.getInstance().playWariningSound();

                sweetAlertDialog_WARNING_TYPE("Warning",
                    "!Order Date < Packing Date");

                // Clear Kanban data
                Kanban = ""; // Clear the Kanban variable
                waitingForKanban = true; // Keep waiting for valid Kanban
                txtVBarcodeKanban.setText("Kanban: -");
                edtxtBarcode2.setText("");
                edtxtBarcode2.requestFocus();

                return false; // Validation failed
            }

            Log.d(TAG, "VALIDATION PASSED: OrderDate >= PlanDate");
            return true; // Validation passed

        } catch (Exception e) {
            Log.e(TAG, "Error validating OrderNo date", e);
            Log.e(TAG, "Exception details: " + e.getMessage());
            // If parsing fails, allow it to proceed (backend will handle)
            return true;
        }
    }

    //ConvertQRCodeToBarcode//
    // BBU2022080404  538050K320000001/00010000030BKF1A   05/08/202203:0604O0987D1-16
    //=> ABUO098080404  0400017
    private String ConvertQRCodeToBarcode(String QRCode)
    {
        String Barcode = "";
        // ให้ตัด digit1-3 + kbn + digit8-13 + วรรค + digit2ตัวหน้า kbn + 4digitหน้า/ + conv => (Req คุณต่อ 19/10/2020)
        // QRCode = 'BBN2020101902  58804KK290C10001/00010000002TGT1C   11/10/202003:3106K594ZDIRECT';
        // B BN 2020 101902  58804KK290C10001/00010000002TGT1C   11/10/202003:31 06 K594 Z DIRECT
        // BBN + K594 + 20201019 + ' ' + 06 + 0001 + Z
        // BBNK59420201019  060001Z (24 characters)

        //Substring QRCode
        String Dock = QRCode.substring(0, 3); //BBN
        String Kbn = QRCode.substring(68, 72); //K594
        String OrderNo = QRCode.substring(3, 11); //20201019 (YYYYMMDD - 8 digits)
        String MrosNo = QRCode.substring(66, 68); //06
        String Running = QRCode.substring(27, 31); //0001
        String XZY = QRCode.substring(72, 73);

        //Set Barcode
        Barcode = Dock + Kbn + OrderNo + "  " + MrosNo + Running + XZY;

        // BBNK594101902  060001Z
        // CBNK594101902  060001Z
        // DBNI492052417  1700111
        return Barcode;
    }

    private void checkKanban(List<sp_ScanKanban_Result> ListKanban )
    {
        sp_ScanKanban_Result Kanban_Result = ListKanban.get(0);
        String ShowLabel = "";
        String KanbanStatus = "";

        CountLabel = Kanban_Result.CountLabel;
        CountLabelTotal = Kanban_Result.CountLabelTotal;
        KanbanStatus = Kanban_Result.KanbanStatus; //-->1.Lock, 2.PartExpire, 3.NoPrepack, 4.Complete, 5.Ok, 6.Ng

        //ShowLabel
        ShowLabel = "PLine:" + PackLine + " Seq:" + String.valueOf(PackSeq) + " Zone:" + ZoneCode + " ( " + String.valueOf(CountLabel)  + "/" + String.valueOf(CountLabelTotal) + " ) ";

        txtVTotalKanban.setText(KanbanStatus); //==>KanbanStatus

        if(KanbanStatus.equals("Ok"))
        {
            waitingForKanban = false; // Reset state - scan completed successfully
            visibility("Ok");
            txtVBarcodeOK.setText(String.valueOf(CountLabel)  + "/" + String.valueOf(CountLabelTotal));
            txtVLableResult.setText(ShowLabel);
        }
        else if(KanbanStatus.equals("Ng"))
        {
            waitingForKanban = true; // Keep waiting for valid Kanban
            visibility("Ng");
            txtMessageNg.setText("!No data in ScanData");
        }
        else if(KanbanStatus.equals("Lock"))
        {
            waitingForKanban = true; // Keep waiting for unlock
            visibility("Lock");
        }
        else if(KanbanStatus.equals("Complete"))
        {
            waitingForKanban = false; // Reset state - scan completed successfully
            visibility("Complete");
            txtVComplete.setText(String.valueOf(CountLabel)  + "/" + String.valueOf(CountLabelTotal));
            txtVLableResult.setText(ShowLabel);
        }
        else if(KanbanStatus.equals("PartExpire"))
        {
            waitingForKanban = true; // Keep waiting for valid Kanban
            visibility("KanbanMessageNg");
            txtMessageNg.setText("!Part Expire.");
        }
        else if(KanbanStatus.equals("NoPrepack"))
        {
            waitingForKanban = true; // Keep waiting for valid Kanban
            visibility("KanbanMessageNg");
            txtMessageNg.setText("!No data in Prepack.");
        }
        else if(KanbanStatus.equals("BarcodeWrong"))
        {
            waitingForKanban = true; // Keep waiting for valid Kanban
            visibility("KanbanMessageNg");
            txtMessageNg.setText("!Barcode Is Wrong.");
        }
        else
        {
            waitingForKanban = true; // Keep waiting for valid Kanban
            visibility("Ng");
            txtMessageNg.setText("!No data in ScanData");
        }
    }

    //=======================================================Unlock=======================================================//
    private void Unlock(String username)
    {
        Service.Api service = Service.getClient();
        Call<String> call = service.UsersLock(UserUpdate, username, Label);
        call.enqueue(new Callback<String>()
        {
            @Override
            public void onResponse(Call<String> call, Response<String> response)
            {
                if(response.body().equals("Ok"))
                {
                    visibility("UnLock");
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

    //=======================================================SkipData=======================================================//

    /**
     * แสดง Dialog ยืนยันการ Skip
     */
    private void showSkipConfirmationDialog() {
        new SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                .setTitleText("Skip Confirmation")
                .setContentText("Cannot scan this sequence. Do you want to Skip?")
                .showCancelButton(true)
                .setCancelText("No")
                .setConfirmText("Yes")
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        // กลับไปหน้า Scan Label
                        visibility("Main");
                    }
                })
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sweetAlertDialog) {
                        sweetAlertDialog.dismiss();
                        // เรียก API Skip
                        callApiSkip();
                    }
                })
                .show();
    }

    /**
     * เรียก API Skip
     */
    private void callApiSkip() {
        Log.d(TAG, "=== callApiSkip START ===");
        Log.d(TAG, "Action: Skip");
        Log.d(TAG, "PackLine: " + PackLine);
        Log.d(TAG, "PackSeq: " + PackSeq);
        Log.d(TAG, "ZoneCode: " + ZoneCode);
        Log.d(TAG, "PlanPickingDate: " + PlanPickingDate);
        Log.d(TAG, "IsSkip: 1");
        Log.d(TAG, "UserUpdate: " + UserUpdate);

        Service.Api service = Service.getClient();
        Call<String> call = service.Skip("Skip", PackLine, PackSeq, ZoneCode, PlanPickingDate, "1", UserUpdate);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                Log.d(TAG, "=== API Skip Response ===");
                Log.d(TAG, "Response Code: " + response.code());
                Log.d(TAG, "Response Body: " + response.body());

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().equals("Ok") || response.body().contains("Ok")) {
                        // Skip สำเร็จ - เก็บ Label ไว้และแสดงหน้าสแกน Kanban
                        Log.d(TAG, "Skip successful - show Kanban scan");

                        // แสดงข้อมูล Label
                        String showLabel = "PLine:" + PackLine + " Seq:" + String.valueOf(PackSeq) + " Zone:" + ZoneCode;
                        txtVLableResult.setText(showLabel);
                        txtVTotalLabel.setText("PartNo: " + PartNo  + " Address: " + Address);
                        txtVBarcodeLabel.setText("Label: " + Label);

                        // แสดงหน้า Kanban
                        kanban_container.setVisibility(View.VISIBLE);
                        txtVBarcodeKanban.setText("Kanban: " + Kanban);
                        edtxtBarcode2.setText("");
                        edtxtBarcode2.requestFocus();

                        // เปลี่ยนสถานะเป็นรอสแกน Kanban
                        waitingForKanban = true;
                        Log.d(TAG, "Waiting for Kanban scan after Skip");

                        // เล่นเสียง OK
                        SoundManager.getInstance().playOkSound();
                    } else {
                        // API ตอบกลับมาแต่ไม่ใช่ Ok
                        Log.w(TAG, "Skip failed: " + response.body());
                        showSkipErrorDialog("Skip failed. Please try again.");
                    }
                } else {
                    // Response ไม่สำเร็จไ
                    Log.e(TAG, "Response not successful");
                    showSkipErrorDialog("Cannot skip. Server error.");
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                Log.e(TAG, "=== API Skip Failed ===");
                Log.e(TAG, "Error: " + t.getMessage());
                Log.e(TAG, "Stack Trace: ", t);

                // แสดง Error
                showSkipErrorDialog("Cannot connect to server.\n" + t.getMessage());
            }
        });
    }

    /**
     * แสดง Error Dialog สำหรับ Skip
     */
    private void showSkipErrorDialog(String message) {
        SoundManager.getInstance().playWariningSound();
        new SweetAlertDialog(this, SweetAlertDialog.ERROR_TYPE)
                .setTitleText("Error")
                .setContentText(message)
                .setConfirmText("OK")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        // กลับไปหน้า Scan Label
                        visibility("Main");
                    }
                })
                .show();
    }

    /**
     * Lock User เมื่อข้าม Seq เกิน
     */
    private void callApiLockUser() {
        Log.d(TAG, "=== Lock User ===");
        Log.d(TAG, "UserName: " + UserUpdate);
        Log.d(TAG, "Label: " + Label);

        Service.Api service = Service.getClient();
        Call<String> call = service.UsersLock("Lock", UserUpdate, Label);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Lock User Response: " + response.body());
                    // User ถูก Lock แล้ว - แสดงหน้า Lock
                    visibility("Lock");
                } else {
                    Log.w(TAG, "Lock User Failed - Response: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                Log.e(TAG, "Lock User API Failed: " + t.getMessage());
            }
        });
    }

    private void sweetAlertDialog_SUCCESS_TYPE(String title, String magess)
    {
        SweetAlertDialog sweetAlertDialog = new SweetAlertDialog(this, SweetAlertDialog.SUCCESS_TYPE);
        sweetAlertDialog
                .setTitleText(title)
                .setContentText(magess)
                .show();

        //set timedelay => dismiss//
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            public void run() {

                sweetAlertDialog.dismiss();
                visibility("Main");

            }
        }, DelayTime);
    }

    //=======================================================Unlock=======================================================//
    private void visibility(String status) //Ok, Ng, Lock, Unlock, Main
    {
        if(status.equals("Ok"))
        {
            SoundManager.getInstance().playOkSound();

            main_container.setVisibility(View.INVISIBLE);
            complete_container.setVisibility(View.INVISIBLE);
            kanban_container.setVisibility(View.INVISIBLE);
            ok_container.setVisibility(View.VISIBLE);
            ng_container.setVisibility(View.INVISIBLE);
            lock_container.setVisibility(View.INVISIBLE);
            unlock_container.setVisibility(View.INVISIBLE);

            //set timedelay => dismiss//
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                public void run() {

                    visibility("Main");
                }
            }, DelayTime);
        }
        else if(status.equals("Complete"))
        {
            SoundManager.getInstance().playCompleteSound();

            main_container.setVisibility(View.INVISIBLE);
            complete_container.setVisibility(View.VISIBLE);
            kanban_container.setVisibility(View.INVISIBLE);
            ok_container.setVisibility(View.INVISIBLE);
            ng_container.setVisibility(View.INVISIBLE);
            lock_container.setVisibility(View.INVISIBLE);
            unlock_container.setVisibility(View.INVISIBLE);

            //set timedelay => dismiss//
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                public void run() {

                    visibility("Main");
                }
            }, DelayTime);

        }
        else if(status.equals("LabelMessageNg"))
        {
            SoundManager.getInstance().playWariningSound();

            main_container.setVisibility(View.INVISIBLE);
            complete_container.setVisibility(View.INVISIBLE);
            kanban_container.setVisibility(View.INVISIBLE);
            ok_container.setVisibility(View.INVISIBLE);
            ng_container.setVisibility(View.VISIBLE);
            lock_container.setVisibility(View.INVISIBLE);
            unlock_container.setVisibility(View.INVISIBLE);

            //set timedelay => dismiss//
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                public void run() {

                    main_container.setVisibility(View.VISIBLE);
                    ng_container.setVisibility(View.INVISIBLE);

                    txtVBarcodeLabel.setText("Label: " + Label);
                    edtxtBarcode1.setText("");
                    edtxtBarcode1.requestFocus();
                }
            }, DelayTime);

        }
        else if(status.equals("KanbanMessageNg"))
        {
            SoundManager.getInstance().playWariningSound();

            main_container.setVisibility(View.INVISIBLE);
            complete_container.setVisibility(View.INVISIBLE);
            kanban_container.setVisibility(View.INVISIBLE);
            ok_container.setVisibility(View.INVISIBLE);
            ng_container.setVisibility(View.VISIBLE);
            lock_container.setVisibility(View.INVISIBLE);
            unlock_container.setVisibility(View.INVISIBLE);

            //set timedelay => dismiss//
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                public void run() {

                    main_container.setVisibility(View.VISIBLE);
                    kanban_container.setVisibility(View.VISIBLE);
                    ng_container.setVisibility(View.INVISIBLE);

                    txtVBarcodeKanban.setText("Kanban: " + Kanban);
                    edtxtBarcode2.setText("");
                    edtxtBarcode2.requestFocus();
                }
            }, DelayTime);
        }
        else if(status.equals("Ng"))
        {
            SoundManager.getInstance().playWariningSound();

            main_container.setVisibility(View.INVISIBLE);
            complete_container.setVisibility(View.INVISIBLE);
            kanban_container.setVisibility(View.INVISIBLE);
            ok_container.setVisibility(View.INVISIBLE);
            ng_container.setVisibility(View.VISIBLE);
            lock_container.setVisibility(View.INVISIBLE);
            unlock_container.setVisibility(View.INVISIBLE);

            //set timedelay => dismiss//
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                public void run() {

                    main_container.setVisibility(View.VISIBLE);
                    kanban_container.setVisibility(View.VISIBLE);
                    ng_container.setVisibility(View.INVISIBLE);

                    txtVBarcodeKanban.setText("Kanban: " + Kanban);
                    edtxtBarcode2.setText("");
                    edtxtBarcode2.requestFocus();
                }
            }, DelayTime);

        }
        else if(status.equals("Lock") && status.length() == 4) //==> NG 3 ครั้ง คร้งที่ 4 ขึ้นเป็น Lock
        {
            SoundManager.getInstance().playWariningSound();

            main_container.setVisibility(View.INVISIBLE);
            complete_container.setVisibility(View.INVISIBLE);
            kanban_container.setVisibility(View.INVISIBLE);
            ok_container.setVisibility(View.INVISIBLE);
            ng_container.setVisibility(View.INVISIBLE);
            lock_container.setVisibility(View.VISIBLE);
            unlock_container.setVisibility(View.INVISIBLE);

            edtxtUserUnLock.setText("");
            edtxtUserUnLock.requestFocus();
        }
        else if(status.equals("UnLock") && status.length() >= 6) //==> กรณ๊ให้หัวหน้างานมาปลด Lock ให้
        {
            SoundManager.getInstance().playOkSound();

            main_container.setVisibility(View.INVISIBLE);
            complete_container.setVisibility(View.INVISIBLE);
            kanban_container.setVisibility(View.INVISIBLE);
            ok_container.setVisibility(View.INVISIBLE);
            ng_container.setVisibility(View.INVISIBLE);
            lock_container.setVisibility(View.INVISIBLE);
            unlock_container.setVisibility(View.VISIBLE);

            //set timedelay => dismiss//
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                public void run() {

                    // ล้างค่า Label และกลับไปหน้า Scan Label ใหม่
                    main_container.setVisibility(View.VISIBLE);
                    kanban_container.setVisibility(View.INVISIBLE);
                    unlock_container.setVisibility(View.INVISIBLE);

                    // ล้างค่าทั้งหมด
                    clearText();

                    // Reset waiting flag
                    waitingForKanban = false;

                    // Focus ที่ Label scan
                    edtxtBarcode1.requestFocus();
                }
            }, DelayTime);

        }
        else //==> Main
        {
            main_container.setVisibility(View.VISIBLE);
            complete_container.setVisibility(View.INVISIBLE);
            kanban_container.setVisibility(View.INVISIBLE);
            ok_container.setVisibility(View.INVISIBLE);
            ng_container.setVisibility(View.INVISIBLE);
            lock_container.setVisibility(View.INVISIBLE);
            unlock_container.setVisibility(View.INVISIBLE);

            clearText();
        }
    }

    private void clearText()
    {
        edtxtBarcode1.setText("");
        edtxtBarcode2.setText("");
        edtxtUserUnLock.setText("");

        txtVTotalLabel.setText("-");
        txtVTotalKanban.setText("-");
        txtMessageNg.setText("");
        txtVBarcodeOK.setText("");
        txtVComplete.setText("");
        txtVLableResult.setText("-");

        txtVBarcodeLabel.setText("Label: " + "-");
        txtVBarcodeKanban.setText("Kanban: " + "-");

        edtxtBarcode1.requestFocus();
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
        }, DelayTime);
    }

    private void Back()
    {
        new SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                .setTitleText("Are you sure to back?")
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

                sweetAlertDialog.dismiss();

                Intent intent = new Intent(ScanActivity.this, MainPanelActivity.class);
                startActivity(intent);
                finish();
            }
        }).show();
    }


    @Override
    protected void onResume() {
        super.onResume();
        android.util.Log.d(TAG, "=== ScanActivity onResume ===");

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
        android.util.Log.d(TAG, "registerBarcodeReceiver called");
        android.util.Log.d(TAG, "isReceiverRegistered: " + isReceiverRegistered);
        android.util.Log.d(TAG, "barcodeReceiver: " + (barcodeReceiver != null ? "not null" : "null"));
        android.util.Log.d(TAG, "SCAN_INTENT_ACTION: " + DataWedgeConfig.SCAN_INTENT_ACTION);

        if (!isReceiverRegistered && barcodeReceiver != null) {
            try {
                android.content.IntentFilter filter = new android.content.IntentFilter(DataWedgeConfig.SCAN_INTENT_ACTION);
                filter.addCategory(android.content.Intent.CATEGORY_DEFAULT);
                registerReceiver(barcodeReceiver, filter);
                isReceiverRegistered = true;
                android.util.Log.d(TAG, "✓ Barcode receiver registered successfully!");
            } catch (Exception e) {
                android.util.Log.e(TAG, "✗ Error registering barcode receiver", e);
            }
        } else {
            android.util.Log.w(TAG, "Barcode receiver NOT registered - already registered or receiver is null");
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
                android.util.Log.d(TAG, "Barcode receiver unregistered");
            } catch (Exception e) {
                android.util.Log.e(TAG, "Error unregistering barcode receiver", e);
            }
        }
    }

    // ScannerCallback Implementation
    @Override
    public void onBarcodeScanned(String data, String type) {
        android.util.Log.d(TAG, "Barcode scanned via Intent: " + data + ", Type: " + type);

        // ตรวจสอบว่าปัจจุบันกำลังรอสแกน Label หรือ Kanban
        if (!waitingForKanban) {
            // สแกน Label
            Label = data.trim();
            edtxtBarcode1.setText(Label);
            txtVBarcodeLabel.setText("Label: " + Label);

            if (!Label.isEmpty()) {
                ScanLabel();
            } else {
                Toast.makeText(getApplicationContext(), "!Please input label.", Toast.LENGTH_SHORT).show();
            }
        } else {
            // สแกน Kanban
            Kanban = data.trim();
            edtxtBarcode2.setText(Kanban);
            txtVBarcodeKanban.setText("Kanban: " + Kanban);

            if (!Kanban.isEmpty()) {
                ScanKanban(); // This will call validateOrderNoDate() inside
                // Note: waitingForKanban will be reset in ScanKanban() if validation passes
                // or in validateOrderNoDate() if validation fails
            } else {
                Toast.makeText(getApplicationContext(), "!Please input kanban.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onScanError(String error) {
        android.util.Log.e(TAG, "Scan error: " + error);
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