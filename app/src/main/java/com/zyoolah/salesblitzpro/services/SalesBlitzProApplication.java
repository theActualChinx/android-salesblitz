package com.zyoolah.salesblitzpro.services;

import android.app.Application;

import com.zyoolah.salesblitzpro.utils.SunmiPrintHelper;

public class SalesBlitzProApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        init();
    }

    private void init(){
        SunmiPrintHelper.getInstance().initSunmiPrinterService(this);
    }

}
