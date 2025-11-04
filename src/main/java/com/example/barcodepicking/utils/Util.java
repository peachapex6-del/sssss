package com.example.barcodepicking.utils;


import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Util {

    public static String getToday(){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd HHmmss", Locale.getDefault());
        return sdf.format(new Date());
    }

    public static int getDateIntToday(){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        String date = sdf.format(new Date());

//        int dateIntToday = Integer.parseInt(date);

        return Integer.parseInt(date);
    }

    public static String getToday_yyMMdd(){
        SimpleDateFormat sdf = new SimpleDateFormat("yyMMdd", Locale.getDefault());
        return sdf.format(new Date());
    }

    public static String getTodayMMddyyyy(){
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    public static String getApplicationVerionName(Context context) {
        PackageInfo packageInfo;
        try {
            packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }


}
