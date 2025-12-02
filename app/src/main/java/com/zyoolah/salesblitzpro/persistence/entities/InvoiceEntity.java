package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import com.zyoolah.salesblitzpro.persistence.dtos.CashbookDTO;

import java.util.ArrayList;
import java.util.List;

public class InvoiceEntity implements BaseColumns {

    public static final String TABLE_NAME = "invoices";
    public static final String COLUMN_BLITZ_ID = "blitz_id";
    public static final String COLUMN_VISIT_ID = "visit_id";
    public static final String COLUMN_CASH_BOOK_ID = "cashbook_id";
    public static final String COLUMN_PRINTED = "printed";
    public static final String COLUMN_TOTAL = "total";
    public static final String COLUMN_COMPLETED = "completed";
    public static final String COLUMN_CANCELLED = "cancelled";
    public static final String COLUMN_FULLY_PAID = "fully_paid";
    public static final String COLUMN_SYNCED = "synced";
    public static final String COLUMN_SYNCED_TIME = "synced_time";

    private SQLiteDatabase db;

    public InvoiceEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_BLITZ_ID + " TEXT NOT NULL, " +
                COLUMN_VISIT_ID + " TEXT NOT NULL, " +
                COLUMN_CASH_BOOK_ID + " TEXT NOT NULL, " +
                COLUMN_PRINTED + " INTEGER, " +
                COLUMN_TOTAL + " REAL NOT NULL, " +
                COLUMN_COMPLETED + " INTEGER DEFAULT 0, " +
                COLUMN_CANCELLED + " INTEGER DEFAULT 0, " +
                COLUMN_FULLY_PAID + " INTEGER DEFAULT 0, " +
                COLUMN_SYNCED + " INTEGER DEFAULT 0, " +
                COLUMN_SYNCED_TIME + " INTEGER, " +
                "FOREIGN KEY (" + COLUMN_BLITZ_ID + ") REFERENCES " +
                BlitzEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_VISIT_ID + ") REFERENCES " +
                CustomerVisitEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_CASH_BOOK_ID + ") REFERENCES " +
                CashbookEntity.TABLE_NAME + "(" + _ID + ")" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertInvoice(String id, String blitzId, String visitId, String cashbookId,
                            Boolean printed, Double total, Boolean completed, Boolean cancelled, Boolean fullyPaid) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_BLITZ_ID, blitzId);
        values.put(COLUMN_VISIT_ID, visitId);
        values.put(COLUMN_CASH_BOOK_ID, cashbookId);
        values.put(COLUMN_PRINTED, printed != null ? (printed ? 1 : 0) : null);
        values.put(COLUMN_TOTAL, total);
        values.put(COLUMN_COMPLETED, completed != null ? (completed ? 1 : 0) : 0);
        values.put(COLUMN_CANCELLED, cancelled != null ? (cancelled ? 1 : 0) : 0);
        values.put(COLUMN_FULLY_PAID, fullyPaid != null ? (fullyPaid ? 1 : 0) : 0);
        values.put(COLUMN_SYNCED, 0); // Default to unsynced
        db.insert(TABLE_NAME, null, values);
    }

    public void insertInvoice(String id, String blitzId, String visitId, String cashbookId,
                            Boolean printed, Double total, Boolean completed, Boolean cancelled) {
        insertInvoice(id, blitzId, visitId, cashbookId, printed, total, completed, cancelled, false);
    }

    public void insertInvoice(String id, String blitzId, String visitId, String cashbookId,
                            Boolean printed, Double total, Boolean completed) {
        insertInvoice(id, blitzId, visitId, cashbookId, printed, total, completed, false);
    }

    public void insertInvoice(String id, String blitzId, String visitId, String cashbookId,
                            Boolean printed, Double total) {
        insertInvoice(id, blitzId, visitId, cashbookId, printed, total, false, false);
    }

    public void insertInvoice(String id, String blitzId, String visitId, String cashbookId) {
        insertInvoice(id, blitzId, visitId, cashbookId, null, 0.0, false, false);
    }

    /**
     * Mark an invoice as completed
     * @param invoiceId The ID of the invoice to mark as completed
     * @return true if the update was successful, false otherwise
     */
    public boolean markInvoiceAsCompleted(String invoiceId) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_COMPLETED, 1);

        int rowsAffected = db.update(
            TABLE_NAME,
            values,
            _ID + " = ?",
            new String[]{invoiceId}
        );

        return rowsAffected > 0;
    }

    /**
     * Mark an invoice as cancelled
     * @param invoiceId The ID of the invoice to mark as cancelled
     * @return true if the update was successful, false otherwise
     */
    public boolean markInvoiceAsCancelled(String invoiceId) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_CANCELLED, 1);
        values.put(COLUMN_COMPLETED, 1);

        int rowsAffected = db.update(
            TABLE_NAME,
            values,
            _ID + " = ?",
            new String[]{invoiceId}
        );

        return rowsAffected > 0;
    }

    /**
     * Mark an invoice as fully paid
     * @param invoiceId The ID of the invoice to mark as fully paid
     * @return true if the update was successful, false otherwise
     */
    public boolean markInvoiceAsFullyPaid(String invoiceId) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_FULLY_PAID, 1);

        int rowsAffected = db.update(
            TABLE_NAME,
            values,
            _ID + " = ?",
            new String[]{invoiceId}
        );

        return rowsAffected > 0;
    }

    /**
     * Mark an invoice as not fully paid
     * @param invoiceId The ID of the invoice to mark as not fully paid
     * @return true if the update was successful, false otherwise
     */
    public boolean markInvoiceAsNotFullyPaid(String invoiceId) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_FULLY_PAID, 0);

        int rowsAffected = db.update(
            TABLE_NAME,
            values,
            _ID + " = ?",
            new String[]{invoiceId}
        );

        return rowsAffected > 0;
    }

    public int getUnsyncedInvoiceCount() {
        String sql = "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE " + COLUMN_SYNCED + " = 0";
        Cursor cursor = db.rawQuery(sql, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    /**
     * Get all unsynced invoices
     * @return List of unsynced invoices
     */
    public List<Invoice> getInvoicesForSync() {
        String sql = "SELECT i." + _ID + ", " +
                "i." + COLUMN_BLITZ_ID + ", " +
                "i." + COLUMN_VISIT_ID + ", " +
                "i." + COLUMN_CASH_BOOK_ID + ", " +
                "i." + COLUMN_PRINTED + ", " +
                "i." + COLUMN_TOTAL + ", " +
                "i." + COLUMN_COMPLETED + ", " +
                "i." + COLUMN_CANCELLED + ", " +
                "i." + COLUMN_FULLY_PAID + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "cb." + CashbookEntity.COLUMN_NAME + " AS cashbook_name, " +
                "pm." + PaymentMethodEntity._ID + " AS payment_method_id, " +
                "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
                "cur." + CurrencyEntity._ID + " AS currency_id, " +
                "cur." + CurrencyEntity.COLUMN_NAME + " AS currency_name, " +
                "cur." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol " +
                "FROM " + TABLE_NAME + " i " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON i." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + CashbookEntity.TABLE_NAME + " cb ON i." + COLUMN_CASH_BOOK_ID + " = cb." + _ID + " " +
                "JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + CashbookEntity.COLUMN_PAYMENT_METHOD + " = pm." + _ID + " " +
                "JOIN " + CurrencyEntity.TABLE_NAME + " cur ON cb." + CashbookEntity.COLUMN_CURRENCY + " = cur." + _ID + " " +
                "JOIN " + CustomerVisitEntity.TABLE_NAME + " v ON i." + COLUMN_VISIT_ID + " = v." + _ID + " " +
                "WHERE NOT v." + CustomerVisitEntity.COLUMN_END_TIME + " IS NULL";

        Cursor cursor = db.rawQuery(sql, null);
        List<Invoice> invoices = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(_ID));
                String blitzId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BLITZ_ID));
                String visitId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VISIT_ID));
                String cashbookId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CASH_BOOK_ID));
                Boolean printed = cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_PRINTED)) ?
                        null : cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRINTED)) == 1;
                Double total = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL));
                Boolean completed = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLETED)) == 1;
                Boolean cancelled = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CANCELLED)) == 1;
                Boolean fullyPaid = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FULLY_PAID)) == 1;

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndexOrThrow("blitz_channel"));
                String cashbookName = cursor.getString(cursor.getColumnIndexOrThrow("cashbook_name"));
                String paymentMethodId = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_id"));
                String paymentMethodName = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_name"));
                String currencyId = cursor.getString(cursor.getColumnIndexOrThrow("currency_id"));
                String currencyName = cursor.getString(cursor.getColumnIndexOrThrow("currency_name"));
                String currencySymbol = cursor.getString(cursor.getColumnIndexOrThrow("currency_symbol"));

                // Create simplified referenced objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                CashbookDTO cashbookDTO = new CashbookDTO(cashbookId, cashbookName,
                        paymentMethodId, paymentMethodName,
                        currencyId, currencyName, currencySymbol);

                invoices.add(new Invoice(id, blitz, visitId,
                        cashbookDTO, printed, total, completed, cancelled, fullyPaid));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoices;
    }

    /**
     * Mark an invoice as synced
     * @param id The ID of the invoice to mark as synced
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

    public boolean clearAll() {
        int rowsDeleted = db.delete(TABLE_NAME, COLUMN_SYNCED + " = ?", new String[]{"1"});
        return rowsDeleted > 0;
    }

    public Invoice getCurrentInvoice() {
        String sql = "SELECT i." + _ID + ", " +
                "i." + COLUMN_BLITZ_ID + ", " +
                "i." + COLUMN_VISIT_ID + ", " +
                "i." + COLUMN_CASH_BOOK_ID + ", " +
                "i." + COLUMN_PRINTED + ", " +
                "i." + COLUMN_TOTAL + ", " +
                "i." + COLUMN_COMPLETED + ", " +
                "i." + COLUMN_CANCELLED + ", " +
                "i." + COLUMN_FULLY_PAID + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "cb." + CashbookEntity.COLUMN_NAME + " AS cashbook_name, " +
                "pm." + PaymentMethodEntity._ID + " AS payment_method_id, " +
                "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
                "cur." + CurrencyEntity._ID + " AS currency_id, " +
                "cur." + CurrencyEntity.COLUMN_NAME + " AS currency_name, " +
                "cur." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol " +
                "FROM " + TABLE_NAME + " i " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON i." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + CashbookEntity.TABLE_NAME + " cb ON i." + COLUMN_CASH_BOOK_ID + " = cb." + _ID + " " +
                "JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + CashbookEntity.COLUMN_PAYMENT_METHOD + " = pm." + _ID + " " +
                "JOIN " + CurrencyEntity.TABLE_NAME + " cur ON cb." + CashbookEntity.COLUMN_CURRENCY + " = cur." + _ID +
                " WHERE i." + COLUMN_COMPLETED + " = 0 AND i." + COLUMN_CANCELLED + " = 0 " +
                "ORDER BY i." + _ID + " DESC LIMIT 1";

        Cursor cursor = db.rawQuery(sql, null);
        Invoice invoice = null;

        if (cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndexOrThrow(_ID));
            String blitzId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BLITZ_ID));
            String visitId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VISIT_ID));
            String cashbookId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CASH_BOOK_ID));
            Boolean printed = cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_PRINTED)) ?
                    null : cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRINTED)) == 1;
            Double total = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL));
            Boolean completed = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLETED)) == 1;
            Boolean cancelled = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CANCELLED)) == 1;
            Boolean fullyPaid = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FULLY_PAID)) == 1;

            // Get referenced entity information
            String blitzChannel = cursor.getString(cursor.getColumnIndexOrThrow("blitz_channel"));
            String cashbookName = cursor.getString(cursor.getColumnIndexOrThrow("cashbook_name"));
            String paymentMethodId = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_id"));
            String paymentMethodName = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_name"));
            String currencyId = cursor.getString(cursor.getColumnIndexOrThrow("currency_id"));
            String currencyName = cursor.getString(cursor.getColumnIndexOrThrow("currency_name"));
            String currencySymbol = cursor.getString(cursor.getColumnIndexOrThrow("currency_symbol"));

            // Create simplified referenced objects with minimal information
            BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                    blitzId, blitzChannel, null, null, null,
                    null, null, null, null, null);

            CashbookDTO cashbook = new CashbookDTO(cashbookId, cashbookName,
                    paymentMethodId, paymentMethodName,
                    currencyId, currencyName, currencySymbol);

            invoice = new Invoice(id, blitz, visitId,
                                  cashbook, printed, total, completed, cancelled, fullyPaid);
        }
        cursor.close();
        return invoice;
    }

    public Invoice getInvoiceById(String invoiceId) {
        String sql = "SELECT i." + _ID + ", " +
                "i." + COLUMN_BLITZ_ID + ", " +
                "i." + COLUMN_VISIT_ID + ", " +
                "i." + COLUMN_CASH_BOOK_ID + ", " +
                "i." + COLUMN_PRINTED + ", " +
                "i." + COLUMN_TOTAL + ", " +
                "i." + COLUMN_COMPLETED + ", " +
                "i." + COLUMN_CANCELLED + ", " +
                "i." + COLUMN_FULLY_PAID + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "cb." + CashbookEntity.COLUMN_NAME + " AS cashbook_name, " +
                "pm." + PaymentMethodEntity._ID + " AS payment_method_id, " +
                "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
                "cur." + CurrencyEntity._ID + " AS currency_id, " +
                "cur." + CurrencyEntity.COLUMN_NAME + " AS currency_name, " +
                "cur." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol " +
                "FROM " + TABLE_NAME + " i " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON i." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + CashbookEntity.TABLE_NAME + " cb ON i." + COLUMN_CASH_BOOK_ID + " = cb." + _ID + " " +
                "JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + CashbookEntity.COLUMN_PAYMENT_METHOD + " = pm." + _ID + " " +
                "JOIN " + CurrencyEntity.TABLE_NAME + " cur ON cb." + CashbookEntity.COLUMN_CURRENCY + " = cur." + _ID +
                " WHERE i." + _ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{invoiceId});
        Invoice invoice = null;

        if (cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndexOrThrow(_ID));
            String blitzId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BLITZ_ID));
            String visitId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VISIT_ID));
            String cashbookId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CASH_BOOK_ID));
            Boolean printed = cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_PRINTED)) ?
                    null : cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRINTED)) == 1;
            Double total = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL));
            Boolean completed = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLETED)) == 1;
            Boolean cancelled = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CANCELLED)) == 1;
            Boolean fullyPaid = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FULLY_PAID)) == 1;

            // Get referenced entity information
            String blitzChannel = cursor.getString(cursor.getColumnIndexOrThrow("blitz_channel"));
            String cashbookName = cursor.getString(cursor.getColumnIndexOrThrow("cashbook_name"));
            String paymentMethodId = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_id"));
            String paymentMethodName = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_name"));
            String currencyId = cursor.getString(cursor.getColumnIndexOrThrow("currency_id"));
            String currencyName = cursor.getString(cursor.getColumnIndexOrThrow("currency_name"));
            String currencySymbol = cursor.getString(cursor.getColumnIndexOrThrow("currency_symbol"));

            // Create simplified referenced objects with minimal information
            BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                    blitzId, blitzChannel, null, null,
                    null, null, null, null, null, null);

            CashbookDTO cashbook = new CashbookDTO(cashbookId, cashbookName,
                    paymentMethodId, paymentMethodName,
                    currencyId, currencyName, currencySymbol);

            invoice = new Invoice(id, blitz, visitId,
                    cashbook, printed, total, completed, cancelled, fullyPaid);
        }
        cursor.close();
        return invoice;
    }

    public List<Invoice> getInvoiceByBlitz(String id) {
        String sql = "SELECT i." + _ID + ", " +
            "i." + COLUMN_BLITZ_ID + ", " +
            "i." + COLUMN_VISIT_ID + ", " +
            "i." + COLUMN_CASH_BOOK_ID + ", " +
            "i." + COLUMN_PRINTED + ", " +
            "i." + COLUMN_TOTAL + ", " +
            "i." + COLUMN_COMPLETED + ", " +
            "i." + COLUMN_CANCELLED + ", " +
            "i." + COLUMN_FULLY_PAID + ", " +
            "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
            "cb." + CashbookEntity.COLUMN_NAME + " AS cashbook_name, " +
            "pm." + PaymentMethodEntity._ID + " AS payment_method_id, " +
            "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
            "cur." + CurrencyEntity._ID + " AS currency_id, " +
            "cur." + CurrencyEntity.COLUMN_NAME + " AS currency_name, " +
            "cur." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol " +
            "FROM " + TABLE_NAME + " i " +
            "JOIN " + BlitzEntity.TABLE_NAME + " b ON i." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
            "JOIN " + CashbookEntity.TABLE_NAME + " cb ON i." + COLUMN_CASH_BOOK_ID + " = cb." + _ID + " " +
            "JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + CashbookEntity.COLUMN_PAYMENT_METHOD + " = pm." + _ID + " " +
            "JOIN " + CurrencyEntity.TABLE_NAME + " cur ON cb." + CashbookEntity.COLUMN_CURRENCY + " = cur." + _ID +
            " WHERE i." + COLUMN_BLITZ_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{id});
        List<Invoice> invoices = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String invoiceId = cursor.getString(cursor.getColumnIndexOrThrow(_ID));
                String blitzId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BLITZ_ID));
                String visitId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VISIT_ID));
                String cashbookId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CASH_BOOK_ID));
                Boolean printed = cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_PRINTED)) ?
                        null : cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRINTED)) == 1;
                Double total = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL));
                Boolean completed = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLETED)) == 1;
                Boolean cancelled = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CANCELLED)) == 1;
                Boolean fullyPaid = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FULLY_PAID)) == 1;

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndexOrThrow("blitz_channel"));
                String cashbookName = cursor.getString(cursor.getColumnIndexOrThrow("cashbook_name"));
                String paymentMethodId = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_id"));
                String paymentMethodName = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_name"));
                String currencyId = cursor.getString(cursor.getColumnIndexOrThrow("currency_id"));
                String currencyName = cursor.getString(cursor.getColumnIndexOrThrow("currency_name"));
                String currencySymbol = cursor.getString(cursor.getColumnIndexOrThrow("currency_symbol"));

                // Create simplified referenced objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                CashbookDTO cashbook = new CashbookDTO(cashbookId, cashbookName,
                        paymentMethodId, paymentMethodName,
                        currencyId, currencyName, currencySymbol);

                invoices.add(new Invoice(invoiceId, blitz, visitId,
                        cashbook, printed, total, completed, cancelled, fullyPaid));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoices;
    }

    /**
     * Get invoices by payment status
     * @param blitzId The ID of the blitz to filter by (optional, can be null for all blitzes)
     * @param fullyPaidFilter null = all invoices, true = fully paid only, false = not fully paid only
     * @return List of invoices matching the criteria
     */
    public List<Invoice> getInvoicesByPaymentStatus(String blitzId, Boolean fullyPaidFilter) {
        StringBuilder sqlBuilder = new StringBuilder("SELECT i." + _ID + ", " +
                "i." + COLUMN_BLITZ_ID + ", " +
                "i." + COLUMN_VISIT_ID + ", " +
                "i." + COLUMN_CASH_BOOK_ID + ", " +
                "i." + COLUMN_PRINTED + ", " +
                "i." + COLUMN_TOTAL + ", " +
                "i." + COLUMN_COMPLETED + ", " +
                "i." + COLUMN_CANCELLED + ", " +
                "i." + COLUMN_FULLY_PAID + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "cb." + CashbookEntity.COLUMN_NAME + " AS cashbook_name, " +
                "pm." + PaymentMethodEntity._ID + " AS payment_method_id, " +
                "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
                "cur." + CurrencyEntity._ID + " AS currency_id, " +
                "cur." + CurrencyEntity.COLUMN_NAME + " AS currency_name, " +
                "cur." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol " +
                "FROM " + TABLE_NAME + " i " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON i." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + CashbookEntity.TABLE_NAME + " cb ON i." + COLUMN_CASH_BOOK_ID + " = cb." + _ID + " " +
                "JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + CashbookEntity.COLUMN_PAYMENT_METHOD + " = pm." + _ID + " " +
                "JOIN " + CurrencyEntity.TABLE_NAME + " cur ON cb." + CashbookEntity.COLUMN_CURRENCY + " = cur." + _ID + " " +
                "WHERE 1=1");

        List<String> selectionArgs = new ArrayList<>();

        // Add blitz filter if provided
        if (blitzId != null) {
            sqlBuilder.append(" AND i.").append(COLUMN_BLITZ_ID).append(" = ?");
            selectionArgs.add(blitzId);
        }

        // Add payment status filter if provided
        if (fullyPaidFilter != null) {
            sqlBuilder.append(" AND i.").append(COLUMN_FULLY_PAID).append(" = ?");
            selectionArgs.add(fullyPaidFilter ? "1" : "0");
        }

        sqlBuilder.append(" ORDER BY i.").append(_ID).append(" DESC");

        Cursor cursor = db.rawQuery(sqlBuilder.toString(),
                selectionArgs.toArray(new String[0]));
        List<Invoice> invoices = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String invoiceId = cursor.getString(cursor.getColumnIndexOrThrow(_ID));
                String returnedBlitzId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BLITZ_ID));
                String visitId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VISIT_ID));
                String cashbookId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CASH_BOOK_ID));
                Boolean printed = cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_PRINTED)) ?
                        null : cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRINTED)) == 1;
                Double total = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL));
                Boolean completed = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLETED)) == 1;
                Boolean cancelled = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CANCELLED)) == 1;
                Boolean fullyPaid = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FULLY_PAID)) == 1;

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndexOrThrow("blitz_channel"));
                String cashbookName = cursor.getString(cursor.getColumnIndexOrThrow("cashbook_name"));
                String paymentMethodId = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_id"));
                String paymentMethodName = cursor.getString(cursor.getColumnIndexOrThrow("payment_method_name"));
                String currencyId = cursor.getString(cursor.getColumnIndexOrThrow("currency_id"));
                String currencyName = cursor.getString(cursor.getColumnIndexOrThrow("currency_name"));
                String currencySymbol = cursor.getString(cursor.getColumnIndexOrThrow("currency_symbol"));

                // Create simplified referenced objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        returnedBlitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                CashbookDTO cashbook = new CashbookDTO(cashbookId, cashbookName,
                        paymentMethodId, paymentMethodName,
                        currencyId, currencyName, currencySymbol);

                invoices.add(new Invoice(invoiceId, blitz, visitId,
                        cashbook, printed, total, completed, cancelled, fullyPaid));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoices;
    }

    /**
     * Get all fully paid invoices
     * @param blitzId The ID of the blitz to filter by (optional, can be null for all blitzes)
     * @return List of fully paid invoices
     */
    public List<Invoice> getFullyPaidInvoices(String blitzId) {
        return getInvoicesByPaymentStatus(blitzId, true);
    }

    /**
     * Get all non-fully paid invoices
     * @param blitzId The ID of the blitz to filter by (optional, can be null for all blitzes)
     * @return List of non-fully paid invoices
     */
    public List<Invoice> getNonFullyPaidInvoices(String blitzId) {
        return getInvoicesByPaymentStatus(blitzId, false);
    }

    /**
     * Get all invoices (regardless of payment status)
     * @param blitzId The ID of the blitz to filter by (optional, can be null for all blitzes)
     * @return List of all invoices
     */
    public List<Invoice> getAllInvoices(String blitzId) {
        return getInvoicesByPaymentStatus(blitzId, null);
    }

    public static class Invoice {
        private String id;
        private BlitzEntity.Blitz blitz;
        private String visitId;
        private CashbookDTO cashbook;
        private Boolean printed;
        private Double total;
        private Boolean completed;
        private Boolean cancelled;
        private Boolean fullyPaid;

        public Invoice(String id, BlitzEntity.Blitz blitz, String visitId,
                 CashbookDTO cashbook, Boolean printed, Double total,
                 Boolean completed, Boolean cancelled, Boolean fullyPaid) {
            this.id = id;
            this.blitz = blitz;
            this.visitId = visitId;
            this.cashbook = cashbook;
            this.printed = printed;
            this.total = total;
            this.completed = completed;
            this.cancelled = cancelled;
            this.fullyPaid = fullyPaid;
        }

        public Invoice(String id, BlitzEntity.Blitz blitz, String visitId,
                 CashbookDTO cashbook, Boolean printed, Double total,
                 Boolean completed, Boolean cancelled) {
            this(id, blitz, visitId, cashbook, printed, total, completed, cancelled, false);
        }

        public Invoice(String id, BlitzEntity.Blitz blitz, String visitId,
                     CashbookDTO cashbook, Boolean printed, Double total,
                     Boolean completed) {
            this(id, blitz, visitId, cashbook, printed, total, completed, false);
        }

        public Invoice(String id, BlitzEntity.Blitz blitz, String visitId,
                     CashbookDTO cashbook, Boolean printed, Double total) {
            this(id, blitz, visitId, cashbook, printed, total, false, false);
        }

        public String getId() {
            return id;
        }

        public BlitzEntity.Blitz getBlitz() {
            return blitz;
        }

        public String getVisitId() {
            return visitId;
        }

        public CashbookDTO getCashbook() {
            return cashbook;
        }

        // Legacy getter for backward compatibility
        @Deprecated
        public CashbookDTO getCurrency() {
            return cashbook;
        }

        public Boolean getPrinted() {
            return printed;
        }

        public Double getTotal() {
            return total;
        }

        public Boolean getCompleted() {
            return completed;
        }

        public void setCompleted(Boolean completed) {
            this.completed = completed;
        }

        public Boolean getCancelled() {
            return cancelled;
        }

        public void setCancelled(Boolean cancelled) {
            this.cancelled = cancelled;
        }

        public Boolean getFullyPaid() {
            return fullyPaid;
        }

        public void setFullyPaid(Boolean fullyPaid) {
            this.fullyPaid = fullyPaid;
        }
    }
}
