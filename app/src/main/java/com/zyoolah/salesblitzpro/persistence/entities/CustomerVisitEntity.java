package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CustomerVisitEntity implements BaseColumns {

    public static final String TABLE_NAME = "customer_visits";
    public static final String COLUMN_BLITZ_ID = "blitz_id";
    public static final String COLUMN_CUSTOMER_ID = "customer_id";
    public static final String COLUMN_START_TIME = "start_time";
    public static final String COLUMN_END_TIME = "end_time";
    public static final String COLUMN_MINUTES = "minutes";
    public static final String COLUMN_INVOICES = "invoices";
    public static final String COLUMN_INVOICE_AMOUNT = "invoice_amount";
    public static final String COLUMN_CURRENTLY_ACTIVE = "currently_active";
    public static final String COLUMN_SYNCED = "synced";
    public static final String COLUMN_SYNCED_TIME = "synced_time";

    private SQLiteDatabase db;

    public CustomerVisitEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
            _ID + " TEXT PRIMARY KEY, " +
            COLUMN_BLITZ_ID + " TEXT NOT NULL, " +
            COLUMN_CUSTOMER_ID + " TEXT NOT NULL, " +
            COLUMN_START_TIME + " INTEGER, " +
            COLUMN_END_TIME + " INTEGER, " +
            COLUMN_MINUTES + " INTEGER, " +
            COLUMN_INVOICES + " INTEGER, " +
            COLUMN_INVOICE_AMOUNT + " REAL, " +
            COLUMN_CURRENTLY_ACTIVE + " INTEGER, " +
            COLUMN_SYNCED + " INTEGER, " +
            COLUMN_SYNCED_TIME + " INTEGER, " +
            "FOREIGN KEY (" + COLUMN_BLITZ_ID + ") REFERENCES " +
            BlitzEntity.TABLE_NAME + "(" + _ID + "), " +
            "FOREIGN KEY (" + COLUMN_CUSTOMER_ID + ") REFERENCES " +
            CustomerEntity.TABLE_NAME + "(" + _ID + ")" +
            ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertCustomerVisit(String id, String blitzId, String customerId, Long startTime, Boolean currentlyActive) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_BLITZ_ID, blitzId);
        values.put(COLUMN_CUSTOMER_ID, customerId);
        values.put(COLUMN_START_TIME, startTime);
        values.put(COLUMN_CURRENTLY_ACTIVE, currentlyActive != null ? (currentlyActive ? 1 : 0) : null);
        values.put(COLUMN_SYNCED, 0); // Default to unsynced
        db.insert(TABLE_NAME, null, values);
    }

    public List<CustomerVisit> getVisitsByBlitz(String blitzId) {
        String sql = "SELECT cv." + _ID + ", " +
                "cv." + COLUMN_BLITZ_ID + ", " +
                "cv." + COLUMN_CUSTOMER_ID + ", " +
                "cv." + COLUMN_START_TIME + ", " +
                "cv." + COLUMN_END_TIME + ", " +
                "cv." + COLUMN_MINUTES + ", " +
                "cv." + COLUMN_INVOICES + ", " +
                "cv." + COLUMN_INVOICE_AMOUNT + ", " +
                "cv." + COLUMN_CURRENTLY_ACTIVE + ", " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name, " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel " +
                "FROM " + TABLE_NAME + " cv " +
                "JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + COLUMN_CUSTOMER_ID + " = c." + _ID + " " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON cv." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "WHERE cv." + COLUMN_BLITZ_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{blitzId});
        List<CustomerVisit> visits = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String customerId = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_ID));
                Long startTime = cursor.isNull(cursor.getColumnIndex(COLUMN_START_TIME)) ?
                        null : cursor.getLong(cursor.getColumnIndex(COLUMN_START_TIME));
                Long endTime = cursor.isNull(cursor.getColumnIndex(COLUMN_END_TIME)) ?
                        null : cursor.getLong(cursor.getColumnIndex(COLUMN_END_TIME));
                Integer minutes = cursor.isNull(cursor.getColumnIndex(COLUMN_MINUTES)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_MINUTES));
                Integer invoices = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICES)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_INVOICES));
                Double invoiceAmount = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICE_AMOUNT)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_INVOICE_AMOUNT));
                Boolean currentlyActive = cursor.isNull(cursor.getColumnIndex(COLUMN_CURRENTLY_ACTIVE)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_CURRENTLY_ACTIVE)) == 1;

                // Get referenced entity information
                String customerName = cursor.getString(cursor.getColumnIndex("customer_name"));
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));

                // Create simplified referenced objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                CustomerInfo customer = new CustomerInfo(
                        customerId, customerName);

                visits.add(new CustomerVisit(id, blitz, customer,
                        startTime, endTime, minutes, invoices, invoiceAmount, currentlyActive));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return visits;
    }

    public CustomerVisit getActiveVisit() {
        String sql = "SELECT cv." + _ID + ", " +
                "cv." + COLUMN_BLITZ_ID + ", " +
                "cv." + COLUMN_CUSTOMER_ID + ", " +
                "cv." + COLUMN_START_TIME + ", " +
                "cv." + COLUMN_END_TIME + ", " +
                "cv." + COLUMN_MINUTES + ", " +
                "cv." + COLUMN_INVOICES + ", " +
                "cv." + COLUMN_INVOICE_AMOUNT + ", " +
                "cv." + COLUMN_CURRENTLY_ACTIVE + ", " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name, " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel " +
                "FROM " + TABLE_NAME + " cv " +
                "JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + COLUMN_CUSTOMER_ID + " = c." + _ID + " " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON cv." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "WHERE cv." + COLUMN_CURRENTLY_ACTIVE + " = 1 " +
                "LIMIT 1";

        Cursor cursor = db.rawQuery(sql, null);
        CustomerVisit visit = null;

        if (cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndex(_ID));
            String blitzId = cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
            String customerId = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_ID));
            Long startTime = cursor.isNull(cursor.getColumnIndex(COLUMN_START_TIME)) ?
                    null : cursor.getLong(cursor.getColumnIndex(COLUMN_START_TIME));
            Long endTime = cursor.isNull(cursor.getColumnIndex(COLUMN_END_TIME)) ?
                    null : cursor.getLong(cursor.getColumnIndex(COLUMN_END_TIME));
            Integer minutes = cursor.isNull(cursor.getColumnIndex(COLUMN_MINUTES)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_MINUTES));
            Integer invoices = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICES)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_INVOICES));
            Double invoiceAmount = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICE_AMOUNT)) ?
                    null : cursor.getDouble(cursor.getColumnIndex(COLUMN_INVOICE_AMOUNT));
            Boolean currentlyActive = cursor.isNull(cursor.getColumnIndex(COLUMN_CURRENTLY_ACTIVE)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_CURRENTLY_ACTIVE)) == 1;

            // Get referenced entity information
            String customerName = cursor.getString(cursor.getColumnIndex("customer_name"));
            String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));

            // Create simplified referenced objects with minimal information
            BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                    blitzId, blitzChannel, null, null, null,
                    null, null, null, null, null);

            CustomerInfo customer = new CustomerInfo(customerId, customerName);

            visit = new CustomerVisit(id, blitz, customer,
                    startTime, endTime, minutes, invoices, invoiceAmount, currentlyActive);
        }
        cursor.close();
        return visit;
    }

    public CustomerVisit getCustomerVisitById(String id) {
        String sql = "SELECT cv." + _ID + ", " +
                "cv." + COLUMN_BLITZ_ID + ", " +
                "cv." + COLUMN_CUSTOMER_ID + ", " +
                "cv." + COLUMN_START_TIME + ", " +
                "cv." + COLUMN_END_TIME + ", " +
                "cv." + COLUMN_MINUTES + ", " +
                "cv." + COLUMN_INVOICES + ", " +
                "cv." + COLUMN_INVOICE_AMOUNT + ", " +
                "cv." + COLUMN_CURRENTLY_ACTIVE + ", " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name, " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel " +
                "FROM " + TABLE_NAME + " cv " +
                "JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + COLUMN_CUSTOMER_ID + " = c." + _ID + " " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON cv." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "WHERE cv." + _ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{id});
        CustomerVisit visit = null;

        if (cursor.moveToFirst()) {
            String blitzId = cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
            String customerId = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_ID));
            Long startTime = cursor.isNull(cursor.getColumnIndex(COLUMN_START_TIME)) ?
                    null : cursor.getLong(cursor.getColumnIndex(COLUMN_START_TIME));
            Long endTime = cursor.isNull(cursor.getColumnIndex(COLUMN_END_TIME)) ?
                    null : cursor.getLong(cursor.getColumnIndex(COLUMN_END_TIME));
            Integer minutes = cursor.isNull(cursor.getColumnIndex(COLUMN_MINUTES)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_MINUTES));
            Integer invoices = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICES)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_INVOICES));
            Double invoiceAmount = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICE_AMOUNT)) ?
                    null : cursor.getDouble(cursor.getColumnIndex(COLUMN_INVOICE_AMOUNT));
            Boolean currentlyActive = cursor.isNull(cursor.getColumnIndex(COLUMN_CURRENTLY_ACTIVE)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_CURRENTLY_ACTIVE)) == 1;

            // Get referenced entity information
            String customerName = cursor.getString(cursor.getColumnIndex("customer_name"));
            String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));
            // Create simplified referenced objects with minimal information
            BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                    blitzId, blitzChannel, null, null, null,
                    null, null, null, null, null);

            CustomerInfo customer = new CustomerInfo(customerId, customerName);
            visit = new CustomerVisit(id, blitz, customer,
                    startTime, endTime, minutes, invoices, invoiceAmount, currentlyActive);

        }
        cursor.close();
        return visit;
    }

    public void endActiveVisit() {
        // Get the active visit first to calculate minutes
        CustomerVisit activeVisit = getActiveVisit();
        if (activeVisit != null && activeVisit.getStartTime() != null) {
            long currentTimeSeconds = System.currentTimeMillis() / 1000;
            long durationMinutes = (currentTimeSeconds - activeVisit.getStartTime()) / 60;

            ContentValues values = new ContentValues();
            values.put(COLUMN_END_TIME, currentTimeSeconds);
            values.put(COLUMN_MINUTES, (int) durationMinutes);
            values.put(COLUMN_CURRENTLY_ACTIVE, 0);

            db.update(TABLE_NAME, values, COLUMN_CURRENTLY_ACTIVE + " = ?", new String[]{"1"});
        }
    }

    public int getUnsyncedVisitCount() {
        String sql = "SELECT COUNT(*) AS unsynced_count FROM " + TABLE_NAME + " WHERE " + COLUMN_SYNCED + " = 0";
        Cursor cursor = db.rawQuery(sql, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(cursor.getColumnIndex("unsynced_count"));
        }
        cursor.close();
        return count;
    }

    /**
     * Get all unsynced customer visits
     * @return List of unsynced customer visits
     */
    public List<CustomerVisit> getVisitsForSync() {
        String sql = "SELECT cv." + _ID + ", " +
                "cv." + COLUMN_BLITZ_ID + ", " +
                "cv." + COLUMN_CUSTOMER_ID + ", " +
                "cv." + COLUMN_START_TIME + ", " +
                "cv." + COLUMN_END_TIME + ", " +
                "cv." + COLUMN_MINUTES + ", " +
                "cv." + COLUMN_INVOICES + ", " +
                "cv." + COLUMN_INVOICE_AMOUNT + ", " +
                "cv." + COLUMN_CURRENTLY_ACTIVE + ", " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name, " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel " +
                "FROM " + TABLE_NAME + " cv " +
                "LEFT OUTER JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + COLUMN_CUSTOMER_ID + " = c." + _ID + " " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON cv." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "WHERE cv." + COLUMN_END_TIME + " IS NOT NULL";

        Cursor cursor = db.rawQuery(sql, null);
        List<CustomerVisit> visits = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String blitzId = cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
                String customerId = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_ID));
                Long startTime = cursor.isNull(cursor.getColumnIndex(COLUMN_START_TIME)) ?
                        null : cursor.getLong(cursor.getColumnIndex(COLUMN_START_TIME));
                Long endTime = cursor.isNull(cursor.getColumnIndex(COLUMN_END_TIME)) ?
                        null : cursor.getLong(cursor.getColumnIndex(COLUMN_END_TIME));
                Integer minutes = cursor.isNull(cursor.getColumnIndex(COLUMN_MINUTES)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_MINUTES));
                Integer invoices = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICES)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_INVOICES));
                Double invoiceAmount = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICE_AMOUNT)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_INVOICE_AMOUNT));
                Boolean currentlyActive = cursor.isNull(cursor.getColumnIndex(COLUMN_CURRENTLY_ACTIVE)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_CURRENTLY_ACTIVE)) == 1;

                // Get referenced entity information
                String customerName = cursor.getString(cursor.getColumnIndex("customer_name"));
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));

                // Create simplified referenced objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                CustomerInfo customer = new CustomerInfo(
                        customerId, customerName);

                visits.add(new CustomerVisit(id, blitz, customer,
                        startTime, endTime, minutes, invoices, invoiceAmount, currentlyActive));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return visits;
    }

    /**
     * Mark a customer visit as synced
     * @param id The ID of the customer visit to mark as synced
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

    public void clearAll() {
        db.delete(TABLE_NAME, COLUMN_SYNCED + " = ?", new String[]{"1"});
    }

    // Simple class to hold customer information
    public static class CustomerInfo {
        private String id;
        private String name;

        public CustomerInfo(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }
    }

    public static class CustomerVisit {
        private String id;
        private BlitzEntity.Blitz blitz;
        private CustomerInfo customer;
        private Long startTime;
        private Long endTime;
        private Integer minutes;
        private Integer invoices;
        private Double invoiceAmount;
        private Boolean currentlyActive;

        public CustomerVisit(String id, BlitzEntity.Blitz blitz, CustomerInfo customer,
                          Long startTime, Long endTime, Integer minutes,
                          Integer invoices, Double invoiceAmount, Boolean currentlyActive) {
            this.id = id;
            this.blitz = blitz;
            this.customer = customer;
            this.startTime = startTime;
            this.endTime = endTime;
            this.minutes = minutes;
            this.invoices = invoices;
            this.invoiceAmount = invoiceAmount;
            this.currentlyActive = currentlyActive;
        }

        public String getId() {
            return id;
        }

        public BlitzEntity.Blitz getBlitz() {
            return blitz;
        }

        public CustomerInfo getCustomer() {
            return customer;
        }

        public Long getStartTime() {
            return startTime;
        }

        public Date getStartTimeAsDate() {
            return startTime != null ? new Date(startTime * 1000) : null;
        }

        public Long getEndTime() {
            return endTime;
        }

        public Date getEndTimeAsDate() {
            return endTime != null ? new Date(endTime * 1000) : null;
        }

        public Integer getMinutes() {
            return minutes;
        }

        public Integer getInvoices() {
            return invoices;
        }

        public Double getInvoiceAmount() {
            return invoiceAmount;
        }

        public Boolean getCurrentlyActive() {
            return currentlyActive;
        }
    }
}
