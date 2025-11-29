package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CashbookEntity implements BaseColumns {

    public static final String TABLE_NAME = "cashbook";
    public static final String COLUMN_BLITZ_ID = "blitz_id";
    public static final String COLUMN_VISIT_ID = "visit_id";
    public static final String COLUMN_INVOICE_ID = "invoice_id";
    public static final String COLUMN_PAYMENT_METHOD_ID = "payment_method_id";
    public static final String COLUMN_AMOUNT = "amount";
    public static final String COLUMN_PERCENTAGE_OF_INVOICE = "percentage_of_invoice";
    public static final String COLUMN_SYNCED = "synced";
    public static final String COLUMN_SYNCED_TIME = "synced_time";

    private SQLiteDatabase db;

    public CashbookEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_BLITZ_ID + " TEXT NOT NULL, " +
                COLUMN_VISIT_ID + " TEXT NOT NULL, " +
                COLUMN_INVOICE_ID + " TEXT, " +
                COLUMN_PAYMENT_METHOD_ID + " TEXT NOT NULL, " +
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
                "FOREIGN KEY (" + COLUMN_PAYMENT_METHOD_ID + ") REFERENCES " +
                PaymentMethodEntity.TABLE_NAME + "(" + _ID + ")" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertCashbookEntry(String id, String blitzId, String visitId, String invoiceId,
                                  String paymentMethodId, Double amount, Double percentageOfInvoice) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_BLITZ_ID, blitzId);
        values.put(COLUMN_VISIT_ID, visitId);
        values.put(COLUMN_INVOICE_ID, invoiceId);
        values.put(COLUMN_PAYMENT_METHOD_ID, paymentMethodId);
        values.put(COLUMN_AMOUNT, amount);
        values.put(COLUMN_PERCENTAGE_OF_INVOICE, percentageOfInvoice);
        values.put(COLUMN_SYNCED, 0); // Default to unsynced
        db.insert(TABLE_NAME, null, values);
    }

    public List<CashbookEntry> getCashbookEntriesByBlitz(String blitzId) {
        String sql = "SELECT cb." + _ID + ", " +
                "cb." + COLUMN_BLITZ_ID + ", " +
                "cb." + COLUMN_VISIT_ID + ", " +
                "cb." + COLUMN_INVOICE_ID + ", " +
                "cb." + COLUMN_PAYMENT_METHOD_ID + ", " +
                "cb." + COLUMN_AMOUNT + ", " +
                "cb." + COLUMN_PERCENTAGE_OF_INVOICE + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name " +
                "FROM " + TABLE_NAME + " cb " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON cb." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + COLUMN_PAYMENT_METHOD_ID + " = pm." + _ID + " " +
                "JOIN " + CustomerVisitEntity.TABLE_NAME + " cv ON cb." + COLUMN_VISIT_ID + " = cv." + _ID + " " +
                "JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + CustomerVisitEntity.COLUMN_CUSTOMER_ID + " = c." + _ID + " " +
                "WHERE cb." + COLUMN_BLITZ_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{blitzId});
        List<CashbookEntry> cashbookEntries = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String visitId = cursor.getString(cursor.getColumnIndex(COLUMN_VISIT_ID));
                String invoiceId = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICE_ID)) ?
                        null : cursor.getString(cursor.getColumnIndex(COLUMN_INVOICE_ID));
                String paymentMethodId = cursor.getString(cursor.getColumnIndex(COLUMN_PAYMENT_METHOD_ID));
                Double amount = cursor.getDouble(cursor.getColumnIndex(COLUMN_AMOUNT));
                Double percentageOfInvoice = cursor.isNull(cursor.getColumnIndex(COLUMN_PERCENTAGE_OF_INVOICE)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_PERCENTAGE_OF_INVOICE));

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));
                String paymentMethodName = cursor.getString(cursor.getColumnIndex("payment_method_name"));
                String customerName = cursor.getString(cursor.getColumnIndex("customer_name"));

                // Create simplified objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                PaymentMethodInfo paymentMethod = new PaymentMethodInfo(
                        UUID.fromString(paymentMethodId), paymentMethodName);

                CustomerVisitInfo visit = new CustomerVisitInfo(
                        UUID.fromString(visitId), customerName);

                cashbookEntries.add(new CashbookEntry(UUID.fromString(id), blitz, visit,
                        invoiceId != null ? UUID.fromString(invoiceId) : null,
                        paymentMethod, amount, percentageOfInvoice));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return cashbookEntries;
    }

    public List<CashbookEntry> getCashbookEntriesByInvoice(String invoice) {
        String sql = "SELECT cb." + _ID + ", " +
                "cb." + COLUMN_BLITZ_ID + ", " +
                "cb." + COLUMN_VISIT_ID + ", " +
                "cb." + COLUMN_INVOICE_ID + ", " +
                "cb." + COLUMN_PAYMENT_METHOD_ID + ", " +
                "cb." + COLUMN_AMOUNT + ", " +
                "cb." + COLUMN_PERCENTAGE_OF_INVOICE + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name " +
                "FROM " + TABLE_NAME + " cb " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON cb." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + COLUMN_PAYMENT_METHOD_ID + " = pm." + _ID + " " +
                "JOIN " + CustomerVisitEntity.TABLE_NAME + " cv ON cb." + COLUMN_VISIT_ID + " = cv." + _ID + " " +
                "JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + CustomerVisitEntity.COLUMN_CUSTOMER_ID + " = c." + _ID + " ";

        if (invoice != null && !invoice.isEmpty()) {
            sql +=  String.format("WHERE cb.%s = ?", COLUMN_INVOICE_ID);
        }

        Cursor cursor = db.rawQuery(sql, new String[]{invoice});
        List<CashbookEntry> cashbookEntries = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String blitzId = cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
                String visitId = cursor.getString(cursor.getColumnIndex(COLUMN_VISIT_ID));
                String paymentMethodId = cursor.getString(cursor.getColumnIndex(COLUMN_PAYMENT_METHOD_ID));
                Double amount = cursor.getDouble(cursor.getColumnIndex(COLUMN_AMOUNT));
                Double percentageOfInvoice = cursor.isNull(cursor.getColumnIndex(COLUMN_PERCENTAGE_OF_INVOICE)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_PERCENTAGE_OF_INVOICE));

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));
                String paymentMethodName = cursor.getString(cursor.getColumnIndex("payment_method_name"));
                String customerName = cursor.getString(cursor.getColumnIndex("customer_name"));
                // Create simplified objects with minimal information
                // Create simplified objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                PaymentMethodInfo paymentMethod = new PaymentMethodInfo(
                        UUID.fromString(paymentMethodId), paymentMethodName);

                CustomerVisitInfo visit = new CustomerVisitInfo(
                        UUID.fromString(visitId), customerName);

                cashbookEntries.add(new CashbookEntry(UUID.fromString(id), blitz, visit,
                        invoice != null ? UUID.fromString(invoice) : null,
                        paymentMethod, amount, percentageOfInvoice));
            } while (cursor.moveToNext());
        }
        return cashbookEntries;
    }

    /**
     * Get all unsynced cashbook entries
     * @return List of unsynced cashbook entries
     */
    public List<CashbookEntry> getUnsyncedCashbookEntries() {
        String sql = "SELECT cb." + _ID + ", " +
                "cb." + COLUMN_BLITZ_ID + ", " +
                "cb." + COLUMN_VISIT_ID + ", " +
                "cb." + COLUMN_INVOICE_ID + ", " +
                "cb." + COLUMN_PAYMENT_METHOD_ID + ", " +
                "cb." + COLUMN_AMOUNT + ", " +
                "cb." + COLUMN_PERCENTAGE_OF_INVOICE + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name " +
                "FROM " + TABLE_NAME + " cb " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON cb." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + COLUMN_PAYMENT_METHOD_ID + " = pm." + _ID + " " +
                "JOIN " + CustomerVisitEntity.TABLE_NAME + " cv ON cb." + COLUMN_VISIT_ID + " = cv." + _ID + " " +
                "JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + CustomerVisitEntity.COLUMN_CUSTOMER_ID + " = c." + _ID + " " +
                "JOIN " + InvoiceEntity.TABLE_NAME + " i ON cb." + COLUMN_INVOICE_ID + " = i." + _ID + " " +
                "WHERE cb." + COLUMN_SYNCED + " = 0 OR cb." + COLUMN_SYNCED + " IS NULL AND i." + InvoiceEntity.COLUMN_SYNCED + " = 1";

        Cursor cursor = db.rawQuery(sql, null);
        List<CashbookEntry> cashbookEntries = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String blitzId = cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
                String visitId = cursor.getString(cursor.getColumnIndex(COLUMN_VISIT_ID));
                String invoiceId = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICE_ID)) ?
                        null : cursor.getString(cursor.getColumnIndex(COLUMN_INVOICE_ID));
                String paymentMethodId = cursor.getString(cursor.getColumnIndex(COLUMN_PAYMENT_METHOD_ID));
                Double amount = cursor.getDouble(cursor.getColumnIndex(COLUMN_AMOUNT));
                Double percentageOfInvoice = cursor.isNull(cursor.getColumnIndex(COLUMN_PERCENTAGE_OF_INVOICE)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_PERCENTAGE_OF_INVOICE));

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));
                String paymentMethodName = cursor.getString(cursor.getColumnIndex("payment_method_name"));
                String customerName = cursor.getString(cursor.getColumnIndex("customer_name"));

                // Create simplified objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                PaymentMethodInfo paymentMethod = new PaymentMethodInfo(
                        UUID.fromString(paymentMethodId), paymentMethodName);

                CustomerVisitInfo visit = new CustomerVisitInfo(
                        UUID.fromString(visitId), customerName);

                cashbookEntries.add(new CashbookEntry(UUID.fromString(id), blitz, visit,
                        invoiceId != null ? UUID.fromString(invoiceId) : null,
                        paymentMethod, amount, percentageOfInvoice));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return cashbookEntries;
    }

    /**
     * Mark a cashbook entry as synced
     * @param id The ID of the cashbook entry to mark as synced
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

    // Simple class to hold payment method information
    public static class PaymentMethodInfo {
        private UUID id;
        private String name;

        public PaymentMethodInfo(UUID id, String name) {
            this.id = id;
            this.name = name;
        }

        public UUID getId() {
            return id;
        }

        public String getName() {
            return name;
        }
    }

    // Simple class to hold customer visit information
    public static class CustomerVisitInfo {
        private UUID id;
        private String customerName;

        public CustomerVisitInfo(UUID id, String customerName) {
            this.id = id;
            this.customerName = customerName;
        }

        public UUID getId() {
            return id;
        }

        public String getCustomerName() {
            return customerName;
        }
    }

    public static class CashbookEntry {
        private UUID id;
        private BlitzEntity.Blitz blitz;
        private CustomerVisitInfo visit;
        private UUID invoiceId;
        private PaymentMethodInfo paymentMethod;
        private Double amount;
        private Double percentageOfInvoice;

        public CashbookEntry(UUID id, BlitzEntity.Blitz blitz, CustomerVisitInfo visit, UUID invoiceId, PaymentMethodInfo paymentMethod, Double amount, Double percentageOfInvoice) {
            this.id = id;
            this.blitz = blitz;
            this.visit = visit;
            this.invoiceId = invoiceId;
            this.paymentMethod = paymentMethod;
            this.amount = amount;
            this.percentageOfInvoice = percentageOfInvoice;
        }

        public UUID getId() {
            return id;
        }

        public BlitzEntity.Blitz getBlitz() {
            return blitz;
        }

        public CustomerVisitInfo getVisit() {
            return visit;
        }

        public UUID getInvoiceId() {
            return invoiceId;
        }

        public PaymentMethodInfo getPaymentMethod() {
            return paymentMethod;
        }

        public Double getAmount() {
            return amount;
        }

        public Double getPercentageOfInvoice() {
            return percentageOfInvoice;
        }
    }
}
