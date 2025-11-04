package com.example.barcodepicking.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Client {

    // public static String BASE_URL = "http://192.168.100.2/BarcodePickingApi/"; //=> ip หน้างาน
    // public static String BASE_URL = "http://192.168.20.104/BarcodePickingApi/";
    // public static String BASE_URL = "http://192.168.0.181/BarcodePickingApi/";
     public static String BASE_URL = "http://192.168.1.42:8080/";



    public static Retrofit retrofit = null;

    public static Retrofit getClient()
    {
        if (retrofit == null)
        {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit;
    }
}