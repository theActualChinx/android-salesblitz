package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import com.zyoolah.salesblitzpro.persistence.dtos.PaymentDTO;

import java.util.ArrayList;
import java.util.List;

public class PaymentEntity implements BaseColumns {

    public static final String TABLE_NAME = "payments";
    public static final String COLUMN_BLITZ_ID = "blitz_id";
    public static final String COLUMN_VISIT_ID = "visit_id";
    public static final String COLUMN_INVOICE_ID = "invoice_id";
    public static final String COLUMN_CASHBOOK_ID = "cashbook_id";
    public static final String COLUMN_AMOUNT = "amount";
    public static final String COLUMN_PERCENTAGE_OF_INVOICE = "percentage_of_invoice";
    public static final String COLUMN_SYNCED = "synced";
    public static final String COLUMN_SYNCED_TIME = "synced_time";

    private SQLiteDatabase db;

    public PaymentEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_BLITZ_ID + " TEXT NOT NULL, " +
                COLUMN_VISIT_ID + " TEXT NOT NULL, " +
                COLUMN_INVOICE_ID + " TEXT, " +
                COLUMN_CASHBOOK_ID + " TEXT NOT NULL, " +
                COLUMN_AMOUNT + " REAL NOT NULL, " +
                COLUMN_PERCENTAGE_OF_INVOICE + " REAL, " +
                COLUMN_SYNCED + " INTEGER DEFAULT 0, " +
                COLUMN_SYNCED_TIME + " INTEGER, " +
                "FOREIGN KEY (" + COLUMN_BLITZ_ID + ") REFERENCES " +
                BlitzEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_VISIT_ID + ") REFERENCES " +
                CustomerVisitEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_INVOICE_ID + ") REFERENCES " +
                InvoiceEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_CASHBOOK_ID + ") REFERENCES " +
                CashbookEntity.TABLE_NAME + "(" + _ID + ")" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertPayment(String id, String blitzId, String visitId, String invoiceId,
                            String cashbookId, Double amount, Double percentageOfInvoice) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_BLITZ_ID, blitzId);
        values.put(COLUMN_VISIT_ID, visitId);
        values.put(COLUMN_INVOICE_ID, invoiceId);
        values.put(COLUMN_CASHBOOK_ID, cashbookId);
        values.put(COLUMN_AMOUNT, amount);
        values.put(COLUMN_PERCENTAGE_OF_INVOICE, percentageOfInvoice);
        values.put(COLUMN_SYNCED, 0); // Default to unsynced
        db.insert(TABLE_NAME, null, values);
    }

    public List<PaymentDTO> getPaymentsByBlitz(String blitzId) {
        String sql = "SELECT p." + _ID + ", " +
                "p." + COLUMN_BLITZ_ID + ", " +
                "p." + COLUMN_VISIT_ID + ", " +
                "p." + COLUMN_INVOICE_ID + ", " +
                "p." + COLUMN_CASHBOOK_ID + ", " +
                "p." + COLUMN_AMOUNT + ", " +
                "p." + COLUMN_PERCENTAGE_OF_INVOICE + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "cb." + CashbookEntity.COLUMN_NAME + " AS cashbook_name, " +
                "pm." + PaymentMethodEntity._ID + " AS payment_method_id, " +
                "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
                "cur." + CurrencyEntity._ID + " AS currency_id, " +
                "cur." + CurrencyEntity.COLUMN_NAME + " AS currency_name, " +
                "cur." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol, " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name " +
                "FROM " + TABLE_NAME + " p " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON p." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + CashbookEntity.TABLE_NAME + " cb ON p." + COLUMN_CASHBOOK_ID + " = cb." + _ID + " " +
                "JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + CashbookEntity.COLUMN_PAYMENT_METHOD + " = pm." + _ID + " " +
                "JOIN " + CurrencyEntity.TABLE_NAME + " cur ON cb." + CashbookEntity.COLUMN_CURRENCY + " = cur." + _ID + " " +
                "JOIN " + CustomerVisitEntity.TABLE_NAME + " cv ON p." + COLUMN_VISIT_ID + " = cv." + _ID + " " +
                "JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + CustomerVisitEntity.COLUMN_CUSTOMER_ID + " = c." + _ID + " " +
                "WHERE p." + COLUMN_BLITZ_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{blitzId});
        List<PaymentDTO> payments = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(_ID));
                String visitId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VISIT_ID));
                String invoiceId = cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_INVOICE_ID)) ?
                        null : cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INVOICE_ID));
                String cashbookId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CASHBOOK_ID));
                Double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
                Double percentageOfInvoice = cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_PERCENTAGE_OF_INVOICE)) ?
                        null : cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PERCENTAGE_OF_INVOICE));

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndexOrThrow("blitz_channel"));
                String cashbookName = cursor.getString(cursor.getColumnIndexOrThrow("cashbook_name"));
                String paymentMethodId = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_id"));
                String paymentMethodName = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_name"));
                String currencyId = cursor.getString(cursor.getColumnIndexOrThrow("currency_id"));
                String currencyName = cursor.getString(cursor.getColumnIndexOrThrow("currency_name"));
                String currencySymbol = cursor.getString(cursor.getColumnIndexOrThrow("currency_symbol"));
                String customerName = cursor.getString(cursor.getColumnIndexOrThrow("customer_name"));

                payments.add(new PaymentDTO(id, blitzId, blitzChannel, visitId, customerName,
                        invoiceId, cashbookId, cashbookName, paymentMethodId, paymentMethodName,
                        currencyId, currencyName, currencySymbol, amount, percentageOfInvoice));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return payments;
    }

    public List<PaymentDTO> getPaymentsByInvoice(String invoiceId) {
        String sql = "SELECT p." + _ID + ", " +
                "p." + COLUMN_BLITZ_ID + ", " +
                "p." + COLUMN_VISIT_ID + ", " +
                "p." + COLUMN_INVOICE_ID + ", " +
                "p." + COLUMN_CASHBOOK_ID + ", " +
                "p." + COLUMN_AMOUNT + ", " +
                "p." + COLUMN_PERCENTAGE_OF_INVOICE + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "cb." + CashbookEntity.COLUMN_NAME + " AS cashbook_name, " +
                "pm." + PaymentMethodEntity._ID + " AS payment_method_id, " +
                "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
                "cur." + CurrencyEntity._ID + " AS currency_id, " +
                "cur." + CurrencyEntity.COLUMN_NAME + " AS currency_name, " +
                "cur." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol, " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name " +
                "FROM " + TABLE_NAME + " p " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON p." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + CashbookEntity.TABLE_NAME + " cb ON p." + COLUMN_CASHBOOK_ID + " = cb." + _ID + " " +
                "JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + CashbookEntity.COLUMN_PAYMENT_METHOD + " = pm." + _ID + " " +
                "JOIN " + CurrencyEntity.TABLE_NAME + " cur ON cb." + CashbookEntity.COLUMN_CURRENCY + " = cur." + _ID + " " +
                "JOIN " + CustomerVisitEntity.TABLE_NAME + " cv ON p." + COLUMN_VISIT_ID + " = cv." + _ID + " " +
                "JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + CustomerVisitEntity.COLUMN_CUSTOMER_ID + " = c." + _ID + " ";

        if (invoiceId != null && !invoiceId.isEmpty()) {
            sql += "WHERE p." + COLUMN_INVOICE_ID + " = ?";
        }

        Cursor cursor = db.rawQuery(sql, invoiceId != null && !invoiceId.isEmpty() ?
                new String[]{invoiceId} : null);
        List<PaymentDTO> payments = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(_ID));
                String blitzId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BLITZ_ID));
                String visitId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VISIT_ID));
                String invoice = cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_INVOICE_ID)) ?
                        null : cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INVOICE_ID));
                String cashbookId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CASHBOOK_ID));
                Double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
                Double percentageOfInvoice = cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_PERCENTAGE_OF_INVOICE)) ?
                        null : cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PERCENTAGE_OF_INVOICE));

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndexOrThrow("blitz_channel"));
                String cashbookName = cursor.getString(cursor.getColumnIndexOrThrow("cashbook_name"));
                String paymentMethodId = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_id"));
                String paymentMethodName = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_name"));
                String currencyId = cursor.getString(cursor.getColumnIndexOrThrow("currency_id"));
                String currencyName = cursor.getString(cursor.getColumnIndexOrThrow("currency_name"));
                String currencySymbol = cursor.getString(cursor.getColumnIndexOrThrow("currency_symbol"));
                String customerName = cursor.getString(cursor.getColumnIndexOrThrow("customer_name"));

                payments.add(new PaymentDTO(id, blitzId, blitzChannel, visitId, customerName,
                        invoice, cashbookId, cashbookName, paymentMethodId, paymentMethodName,
                        currencyId, currencyName, currencySymbol, amount, percentageOfInvoice));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return payments;
    }

    /**
     * Get all unsynced payments
     * @return List of unsynced payments
     */
    public List<PaymentDTO> getUnsyncedPayments() {
        String sql = "SELECT p." + _ID + ", " +
                "p." + COLUMN_BLITZ_ID + ", " +
                "p." + COLUMN_VISIT_ID + ", " +
                "p." + COLUMN_INVOICE_ID + ", " +
                "p." + COLUMN_CASHBOOK_ID + ", " +
                "p." + COLUMN_AMOUNT + ", " +
                "p." + COLUMN_PERCENTAGE_OF_INVOICE + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "cb." + CashbookEntity.COLUMN_NAME + " AS cashbook_name, " +
                "pm." + PaymentMethodEntity._ID + " AS payment_method_id, " +
                "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
                "cur." + CurrencyEntity._ID + " AS currency_id, " +
                "cur." + CurrencyEntity.COLUMN_NAME + " AS currency_name, " +
                "cur." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol, " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name " +
                "FROM " + TABLE_NAME + " p " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON p." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + CashbookEntity.TABLE_NAME + " cb ON p." + COLUMN_CASHBOOK_ID + " = cb." + _ID + " " +
                "JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + CashbookEntity.COLUMN_PAYMENT_METHOD + " = pm." + _ID + " " +
                "JOIN " + CurrencyEntity.TABLE_NAME + " cur ON cb." + CashbookEntity.COLUMN_CURRENCY + " = cur." + _ID + " " +
                "JOIN " + CustomerVisitEntity.TABLE_NAME + " cv ON p." + COLUMN_VISIT_ID + " = cv." + _ID + " " +
                "JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + CustomerVisitEntity.COLUMN_CUSTOMER_ID + " = c." + _ID + " " +
                "LEFT JOIN " + InvoiceEntity.TABLE_NAME + " i ON p." + COLUMN_INVOICE_ID + " = i." + _ID + " " +
                "WHERE (p." + COLUMN_SYNCED + " = 0 OR p." + COLUMN_SYNCED + " IS NULL) " +
                "AND (p." + COLUMN_INVOICE_ID + " IS NULL OR i." + InvoiceEntity.COLUMN_SYNCED + " = 1)";

        Cursor cursor = db.rawQuery(sql, null);
        List<PaymentDTO> payments = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(_ID));
                String blitzId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BLITZ_ID));
                String visitId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VISIT_ID));
                String invoiceId = cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_INVOICE_ID)) ?
                        null : cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INVOICE_ID));
                String cashbookId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CASHBOOK_ID));
                Double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
                Double percentageOfInvoice = cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_PERCENTAGE_OF_INVOICE)) ?
                        null : cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PERCENTAGE_OF_INVOICE));

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndexOrThrow("blitz_channel"));
                String cashbookName = cursor.getString(cursor.getColumnIndexOrThrow("cashbook_name"));
                String paymentMethodId = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_id"));
                String paymentMethodName = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_name"));
                String currencyId = cursor.getString(cursor.getColumnIndexOrThrow("currency_id"));
                String currencyName = cursor.getString(cursor.getColumnIndexOrThrow("currency_name"));
                String currencySymbol = cursor.getString(cursor.getColumnIndexOrThrow("currency_symbol"));
                String customerName = cursor.getString(cursor.getColumnIndexOrThrow("customer_name"));

                payments.add(new PaymentDTO(id, blitzId, blitzChannel, visitId, customerName,
                        invoiceId, cashbookId, cashbookName, paymentMethodId, paymentMethodName,
                        currencyId, currencyName, currencySymbol, amount, percentageOfInvoice));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return payments;
    }

    /**
     * Mark a payment as synced
     * @param id The ID of the payment to mark as synced
     * @return true if the update was successful, false otherwise
     */
    public boolean markAsSynced(String id) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_SYNCED, 1);
        values.put(COLUMN_SYNCED_TIME, System.currentTimeMillis());

        int rowsAffected = db.update(
            TABLE_NAME,
            values,
            _ID + " = ?",
            new String[]{id}
        );

        return rowsAffected > 0;
    }
}
