package com.example.barcodepicking.network;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;

import androidx.annotation.NonNull;

public class CheckConnectNetworks {

    @NonNull
    private final Context applicationContext;
    public CheckConnectNetworks(@NonNull Context applicationContext) {
        this.applicationContext = applicationContext;
    }

    public boolean hasInternetConnection()
    {
        ConnectivityManager cm = (ConnectivityManager) applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null)
        {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M)
            {
                Network network = cm.getActiveNetwork();
                NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
                if (capabilities == null) {
                    return false;
                }
                return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
            }
            else
            {
                NetworkInfo networkInfo = cm.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
                if (networkInfo == null) {
                    return false;
                }
                return networkInfo.isConnected();
            }
        }
        return false;
    }

}