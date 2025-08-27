package com.zyoolah.salesblitzpro.services;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.widget.Toast;

import com.sunmi.peripheral.printer.InnerLcdCallback;
import com.sunmi.peripheral.printer.InnerPrinterCallback;
import com.sunmi.peripheral.printer.InnerPrinterException;
import com.sunmi.peripheral.printer.InnerPrinterManager;
import com.sunmi.peripheral.printer.InnerResultCallback;
import com.sunmi.peripheral.printer.InnerTaxCallback;
import com.sunmi.peripheral.printer.SunmiPrinterService;
import com.sunmi.peripheral.printer.TransBean;
import com.zyoolah.salesblitzpro.persistence.dtos.CompanyDTO;
import com.zyoolah.salesblitzpro.persistence.entities.CompanyEntity;
import com.zyoolah.salesblitzpro.utils.SunmiPrintHelper;


public class PrintService {

    Context ctx;

    public PrintService(Context context) {
        this.ctx = context;
    }

    public void printHeader() {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            CompanyDTO company = new CompanyEntity(db).getCompany();
            SunmiPrintHelper.getInstance().setAlign(1);
            SunmiPrintHelper.getInstance().printBitmap(company.getLogo(), 0);
            SunmiPrintHelper.getInstance().printText(company.getName() + "\n", 36, true, true, null);
            //SunmiPrintHelper.getInstance().printText()
        }
    }

}
