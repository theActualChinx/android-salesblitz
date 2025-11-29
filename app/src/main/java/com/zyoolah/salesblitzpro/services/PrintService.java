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

import java.sql.Time;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class PrintService {

    Context ctx;

    public PrintService(Context context) {
        this.ctx = context;
    }

    public void printHeader(String documentType, String Line1, String Line2, String Line3, String invoiceNum) {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            Calendar cal = Calendar.getInstance();
            Date date = cal.getTime();

            SimpleDateFormat sdf = new SimpleDateFormat("EEE. dd MMM. yy @ HHmm", Locale.getDefault());

            CompanyDTO company = new CompanyEntity(db).getCompany();
            Bitmap scaledLogo = Bitmap.createScaledBitmap(company.getLogo(), 190, 190, false);
            SunmiPrintHelper.getInstance().setAlign(0);
            SunmiPrintHelper.getInstance().printBitmap(scaledLogo, 0);
            SunmiPrintHelper.getInstance().printText("\n" + company.getName() + "\n", 28, true, true, null);
            if (invoiceNum != null) {
                SunmiPrintHelper.getInstance().printText("\nInvoice No. : " + invoiceNum, 22, false, false, null);
            }
            SunmiPrintHelper.getInstance().printText("\nDate : " + sdf.format(date) + "\n", 22, false, false, null);
            SunmiPrintHelper.getInstance().printText(Line1 + "\n", 22, true, false, null);
            SunmiPrintHelper.getInstance().printText(Line2 + "\n", 20, true, false, null);
            SunmiPrintHelper.getInstance().printText(Line3 + "\n\n", 20, true, false, null);
            SunmiPrintHelper.getInstance().printText(documentType + "\n", 26, true, true, null);
            SunmiPrintHelper.getInstance().printText("--------------------------------------\n", 20, false, false, null);
        }
    }

    public void printLines(List<PrintLineDTO> lines) {
        DecimalFormat form = new DecimalFormat("0.00");
        lines.forEach(line -> {
            SunmiPrintHelper.getInstance().setAlign(0);
            String itemLine = line.getLabel() + " [" + line.getCode() + "]\n";
            SunmiPrintHelper.getInstance().printText(itemLine, 20, true, false, null);
            SunmiPrintHelper.getInstance().setAlign(2);
            String qtyPriceLine = line.getQty() + " @ " + line.getPrice() + " = " + form.format(Double.parseDouble(line.getPrice()) * Double.parseDouble(line.getQty())) + "\n";
            SunmiPrintHelper.getInstance().printText(qtyPriceLine, 20, true, false, null);
        });
        SunmiPrintHelper.getInstance().setAlign(0);
        SunmiPrintHelper.getInstance().printText("--------------------------------------\n", 20, false, false, null);
    }

    public void printLine(String label, String value) {
        SunmiPrintHelper.getInstance().setAlign(0);
        SunmiPrintHelper.getInstance().printText(label + "\n", 20, true, false, null);
        SunmiPrintHelper.getInstance().setAlign(2);
        SunmiPrintHelper.getInstance().printText(value + "\n", 26, true, false, null);
        SunmiPrintHelper.getInstance().setAlign(0);
        SunmiPrintHelper.getInstance().printText("--------------------------------------\n", 20, false, false, null);
    }

    public void printTotal(String label, String amount) {
        DecimalFormat form = new DecimalFormat("0.00");
        SunmiPrintHelper.getInstance().setAlign(2);
        SunmiPrintHelper.getInstance().printText(label + "\n", 14, true, false, null);
        SunmiPrintHelper.getInstance().printText(amount + "\n", 26, true, false, null);
        SunmiPrintHelper.getInstance().setAlign(0);
        SunmiPrintHelper.getInstance().printText("--------------------------------------\n", 20, false, false, null);
    }

    public void printFooter(String Line1, String Line2, String Line3) {
        SunmiPrintHelper.getInstance().printText("\n" + Line1 + "\n", 20, true, false, null);
        SunmiPrintHelper.getInstance().printText(Line2 + "\n", 20, true, false, null);
        SunmiPrintHelper.getInstance().printText(Line3 + "\n", 20, true, false, null);
        SunmiPrintHelper.getInstance().print3Line();
        SunmiPrintHelper.getInstance().feedPaper();
    }


    public static class PrintLineDTO {

        private String label;
        private String code;
        private double qty;
        private double price;

        private DecimalFormat format = new DecimalFormat("0.00");

        public PrintLineDTO(String label, String code, double qty, double price) {
            this.label = label;
            this.code = code;
            this.qty = qty;
            this.price = price;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getQty() {
            return format.format(qty);
        }

        public void setQty(double qty) {
            this.qty = qty;
        }

        public String getPrice() {
            return format.format(price);
        }

        public void setPrice(double price) {
            this.price = price;
        }
    }

}
