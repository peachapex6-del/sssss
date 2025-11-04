package com.example.barcodepicking;

import android.app.Application;
import android.text.TextUtils;

import com.example.barcodepicking.utils.SoundManager;
import com.example.barcodepicking.utils.DataWedgeConfig;

public class MyApplication extends Application {

    public static final String TAG = MyApplication.class.getSimpleName();

    private static MyApplication mInstance;

    @Override
    public void onCreate() {
        super.onCreate();
        mInstance = this;

        // Initialize Sound Manager
        SoundManager.initialize(getApplicationContext());

        // Setup DataWedge Profile automatically
        DataWedgeConfig.setupDataWedge(getApplicationContext());
    }

    public static synchronized MyApplication getInstance() {
        return mInstance;
    }

//    public ImageLoader getImageLoader() {
//        getRequestQueue();
//        if (mImageLoader == null) {
//            mImageLoader = new ImageLoader(this.mRequestQueue,
//                    new LruBitmapCache());
//        }
//        return this.mImageLoader;
//    }

    @Override
    public void onTerminate() {
        SoundManager.terminate();

        //

        super.onTerminate();
    }
}