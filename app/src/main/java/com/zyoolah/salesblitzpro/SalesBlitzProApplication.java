package com.zyoolah.salesblitzpro;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Configuration;
import androidx.work.WorkManager;

import com.zyoolah.salesblitzpro.utils.SunmiPrintHelper;

/**
 * Custom Application class for SalesBlitzPro that properly initializes WorkManager
 */
public class SalesBlitzProApplication extends Application implements Configuration.Provider {

    private static final String TAG = "SalesBlitzProApp";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "Initializing SalesBlitzPro Application");
        SunmiPrintHelper.getInstance().initSunmiPrinterService(this);
    }

    @NonNull
    @Override
    public Configuration getWorkManagerConfiguration() {
        return new Configuration.Builder()
                .setMinimumLoggingLevel(android.util.Log.INFO)
                .build();
    }
}
