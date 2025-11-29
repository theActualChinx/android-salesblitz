package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class InvoiceEntity implements BaseColumns {

    public static final String TABLE_NAME = "invoices";
    public static final String COLUMN_BLITZ_ID = "blitz_id";
    public static final String COLUMN_VISIT_ID = "visit_id";
    public static final String COLUMN_CURRENCY_ID = "currency_id";
    public static final String COLUMN_PRINTED = "printed";
    public static final String COLUMN_TOTAL = "total";
    public static final String COLUMN_COMPLETED = "completed";
    public static final String COLUMN_CANCELLED = "cancelled";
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
                COLUMN_CURRENCY_ID + " TEXT NOT NULL, " +
                COLUMN_PRINTED + " INTEGER, " +
                COLUMN_TOTAL + " REAL NOT NULL, " +
                COLUMN_COMPLETED + " INTEGER DEFAULT 0, " +
                COLUMN_CANCELLED + " INTEGER DEFAULT 0, " +
                COLUMN_SYNCED + " INTEGER DEFAULT 0, " +
                COLUMN_SYNCED_TIME + " INTEGER, " +
                "FOREIGN KEY (" + COLUMN_BLITZ_ID + ") REFERENCES " +
                BlitzEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_VISIT_ID + ") REFERENCES " +
                CustomerVisitEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_CURRENCY_ID + ") REFERENCES " +
                CurrencyEntity.TABLE_NAME + "(" + _ID + ")" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertInvoice(String id, String blitzId, String visitId, String currencyId,
                            Boolean printed, Double total, Boolean completed, Boolean cancelled) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_BLITZ_ID, blitzId);
        values.put(COLUMN_VISIT_ID, visitId);
        values.put(COLUMN_CURRENCY_ID, currencyId);
        values.put(COLUMN_PRINTED, printed != null ? (printed ? 1 : 0) : null);
        values.put(COLUMN_TOTAL, total);
        values.put(COLUMN_COMPLETED, completed != null ? (completed ? 1 : 0) : 0);
        values.put(COLUMN_CANCELLED, cancelled != null ? (cancelled ? 1 : 0) : 0);
        values.put(COLUMN_SYNCED, 0); // Default to unsynced
        db.insert(TABLE_NAME, null, values);
    }

    public void insertInvoice(String id, String blitzId, String visitId, String currencyId,
                            Boolean printed, Double total, Boolean completed) {
        insertInvoice(id, blitzId, visitId, currencyId, printed, total, completed, false);
    }

    public void insertInvoice(String id, String blitzId, String visitId, String currencyId,
                            Boolean printed, Double total) {
        insertInvoice(id, blitzId, visitId, currencyId, printed, total, false, false);
    }

    public void insertInvoice(String id, String blitzId, String visitId, String currencyId) {
        insertInvoice(id, blitzId, visitId, currencyId, null, 0.0, false, false);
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
                "i." + COLUMN_CURRENCY_ID + ", " +
                "i." + COLUMN_PRINTED + ", " +
                "i." + COLUMN_TOTAL + ", " +
                "i." + COLUMN_COMPLETED + ", " +
                "i." + COLUMN_CANCELLED + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "c." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol, " +
                "c." + CurrencyEntity.COLUMN_NAME + " AS currency_name " +
                "FROM " + TABLE_NAME + " i " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON i." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + CurrencyEntity.TABLE_NAME + " c ON i." + COLUMN_CURRENCY_ID + " = c." + _ID + " " +
                "JOIN " + CustomerVisitEntity.TABLE_NAME + " v ON i." + COLUMN_VISIT_ID + " = v." + _ID + " " +
                "WHERE NOT v." + CustomerVisitEntity.COLUMN_END_TIME + " IS NULL";

        Cursor cursor = db.rawQuery(sql, null);
        List<Invoice> invoices = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String blitzId = cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
                String visitId = cursor.getString(cursor.getColumnIndex(COLUMN_VISIT_ID));
                String currencyId = cursor.getString(cursor.getColumnIndex(COLUMN_CURRENCY_ID));
                Boolean printed = cursor.isNull(cursor.getColumnIndex(COLUMN_PRINTED)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_PRINTED)) == 1;
                Double total = cursor.getDouble(cursor.getColumnIndex(COLUMN_TOTAL));
                Boolean completed = cursor.getInt(cursor.getColumnIndex(COLUMN_COMPLETED)) == 1;
                Boolean cancelled = cursor.getInt(cursor.getColumnIndex(COLUMN_CANCELLED)) == 1;

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));
                String currencySymbol = cursor.getString(cursor.getColumnIndex("currency_symbol"));
                String currencyName = cursor.getString(cursor.getColumnIndex("currency_name"));

                // Create simplified referenced objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                CurrencyEntity.Currency currency = new CurrencyEntity.Currency(
                        UUID.fromString(currencyId), currencyName, currencySymbol);

                invoices.add(new Invoice(id, blitz, visitId,
                                      currency, printed, total, completed, cancelled));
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

    public List<Invoice> getInvoicesByVisit(String visitId) {
        String sql = "SELECT i." + _ID + ", " +
                "i." + COLUMN_BLITZ_ID + ", " +
                "i." + COLUMN_VISIT_ID + ", " +
                "i." + COLUMN_CURRENCY_ID + ", " +
                "i." + COLUMN_PRINTED + ", " +
                "i." + COLUMN_TOTAL + ", " +
                "i." + COLUMN_COMPLETED + ", " +
                "i." + COLUMN_CANCELLED + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "c." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol, " +
                "c." + CurrencyEntity.COLUMN_NAME + " AS currency_name " +
                "FROM " + TABLE_NAME + " i " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON i." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + CurrencyEntity.TABLE_NAME + " c ON i." + COLUMN_CURRENCY_ID + " = c." + _ID + " " +
                "WHERE i." + COLUMN_VISIT_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{visitId});
        List<Invoice> invoices = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String blitzId = cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
                String currencyId = cursor.getString(cursor.getColumnIndex(COLUMN_CURRENCY_ID));
                Boolean printed = cursor.isNull(cursor.getColumnIndex(COLUMN_PRINTED)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_PRINTED)) == 1;
                Double total = cursor.getDouble(cursor.getColumnIndex(COLUMN_TOTAL));
                Boolean completed = cursor.getInt(cursor.getColumnIndex(COLUMN_COMPLETED)) == 1;
                Boolean cancelled = cursor.getInt(cursor.getColumnIndex(COLUMN_CANCELLED)) == 1;

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));
                String currencySymbol = cursor.getString(cursor.getColumnIndex("currency_symbol"));
                String currencyName = cursor.getString(cursor.getColumnIndex("currency_name"));

                // Create simplified referenced objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                CurrencyEntity.Currency currency = new CurrencyEntity.Currency(
                        UUID.fromString(currencyId), currencyName, currencySymbol);

                invoices.add(new Invoice(id, blitz, visitId,
                                       currency, printed, total, completed, cancelled));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoices;
    }

    public Invoice getCurrentInvoice() {
        String sql = "SELECT i." + _ID + ", " +
                "i." + COLUMN_BLITZ_ID + ", " +
                "i." + COLUMN_VISIT_ID + ", " +
                "i." + COLUMN_CURRENCY_ID + ", " +
                "i." + COLUMN_PRINTED + ", " +
                "i." + COLUMN_TOTAL + ", " +
                "i." + COLUMN_COMPLETED + ", " +
                "i." + COLUMN_CANCELLED + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "c." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol, " +
                "c." + CurrencyEntity.COLUMN_NAME + " AS currency_name " +
                "FROM " + TABLE_NAME + " i " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON i." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + CurrencyEntity.TABLE_NAME + " c ON i." + COLUMN_CURRENCY_ID + " = c." + _ID +
                " WHERE i." + COLUMN_COMPLETED + " = 0 AND i." + COLUMN_CANCELLED + " = 0 " +
                "ORDER BY i." + _ID + " DESC LIMIT 1";

        Cursor cursor = db.rawQuery(sql, null);
        Invoice invoice = null;

        if (cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndex(_ID));
            String blitzId = cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
            String visitId = cursor.getString(cursor.getColumnIndex(COLUMN_VISIT_ID));
            String currencyId = cursor.getString(cursor.getColumnIndex(COLUMN_CURRENCY_ID));
            Boolean printed = cursor.isNull(cursor.getColumnIndex(COLUMN_PRINTED)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_PRINTED)) == 1;
            Double total = cursor.getDouble(cursor.getColumnIndex(COLUMN_TOTAL));
            Boolean completed = cursor.getInt(cursor.getColumnIndex(COLUMN_COMPLETED)) == 1;
            Boolean cancelled = cursor.getInt(cursor.getColumnIndex(COLUMN_CANCELLED)) == 1;

            // Get referenced entity information
            String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));
            String currencySymbol = cursor.getString(cursor.getColumnIndex("currency_symbol"));
            String currencyName = cursor.getString(cursor.getColumnIndex("currency_name"));

            // Create simplified referenced objects with minimal information
            BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                    blitzId, blitzChannel, null, null, null,
                    null, null, null, null, null);

            CurrencyEntity.Currency currency = new CurrencyEntity.Currency(
                    UUID.fromString(currencyId), currencyName, currencySymbol);

            invoice = new Invoice(id, blitz, visitId,
                                  currency, printed, total, completed, cancelled);

            return invoice;
        }
        return null;
    }

    public Invoice getInvoiceById(String invoiceId) {
        String sql = "SELECT i." + _ID + ", " +
                "i." + COLUMN_BLITZ_ID + ", " +
                "i." + COLUMN_VISIT_ID + ", " +
                "i." + COLUMN_CURRENCY_ID + ", " +
                "i." + COLUMN_PRINTED + ", " +
                "i." + COLUMN_TOTAL + ", " +
                "i." + COLUMN_COMPLETED + ", " +
                "i." + COLUMN_CANCELLED + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "c." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol, " +
                "c." + CurrencyEntity.COLUMN_NAME + " AS currency_name " +
                "FROM " + TABLE_NAME + " i " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON i." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + CurrencyEntity.TABLE_NAME + " c ON i." + COLUMN_CURRENCY_ID + " = c." + _ID +
                " WHERE i." + _ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{invoiceId});
        Invoice invoice = null;

        if (cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndex(_ID));
            String blitzId = cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
            String visitId = cursor.getString(cursor.getColumnIndex(COLUMN_VISIT_ID));
            String currencyId = cursor.getString(cursor.getColumnIndex(COLUMN_CURRENCY_ID));
            Boolean printed = cursor.isNull(cursor.getColumnIndex(COLUMN_PRINTED)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_PRINTED)) == 1;
            Double total = cursor.getDouble(cursor.getColumnIndex(COLUMN_TOTAL));
            Boolean completed = cursor.getInt(cursor.getColumnIndex(COLUMN_COMPLETED)) == 1;
            Boolean cancelled = cursor.getInt(cursor.getColumnIndex(COLUMN_CANCELLED)) == 1;

            // Get referenced entity information
            String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));
            String currencySymbol = cursor.getString(cursor.getColumnIndex("currency_symbol"));
            String currencyName = cursor.getString(cursor.getColumnIndex("currency_name"));

            // Create simplified referenced objects with minimal information
            BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                    blitzId, blitzChannel, null, null,
                    null, null, null, null, null, null);

            CurrencyEntity.Currency currency = new CurrencyEntity.Currency(
                    UUID.fromString(currencyId), currencyName, currencySymbol);

            invoice = new Invoice(id, blitz, visitId,
                    currency, printed, total, completed, cancelled);

            return invoice;
        }
        return null;
    }

    public List<Invoice> getInvoiceByBlitz(String id) {
        String sql = "SELECT i." + _ID + ", " +
            "i." + COLUMN_BLITZ_ID + ", " +
            "i." + COLUMN_VISIT_ID + ", " +
            "i." + COLUMN_CURRENCY_ID + ", " +
            "i." + COLUMN_PRINTED + ", " +
            "i." + COLUMN_TOTAL + ", " +
            "i." + COLUMN_COMPLETED + ", " +
            "i." + COLUMN_CANCELLED + ", " +
            "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
            "c." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol, " +
            "c." + CurrencyEntity.COLUMN_NAME + " AS currency_name " +
            "FROM " + TABLE_NAME + " i " +
            "JOIN " + BlitzEntity.TABLE_NAME + " b ON i." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
            "JOIN " + CurrencyEntity.TABLE_NAME + " c ON i." + COLUMN_CURRENCY_ID + " = c." + _ID +
            " WHERE i." + COLUMN_BLITZ_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{id});
        List<Invoice> invoices = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String invoiceId = cursor.getString(cursor.getColumnIndex(_ID));
                String blitzId = cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
                String visitId = cursor.getString(cursor.getColumnIndex(COLUMN_VISIT_ID));
                String currencyId = cursor.getString(cursor.getColumnIndex(COLUMN_CURRENCY_ID));
                Boolean printed = cursor.isNull(cursor.getColumnIndex(COLUMN_PRINTED)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_PRINTED)) == 1;
                Double total = cursor.getDouble(cursor.getColumnIndex(COLUMN_TOTAL));
                Boolean completed = cursor.getInt(cursor.getColumnIndex(COLUMN_COMPLETED)) == 1;
                Boolean cancelled = cursor.getInt(cursor.getColumnIndex(COLUMN_CANCELLED)) == 1;

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));
                String currencySymbol = cursor.getString(cursor.getColumnIndex("currency_symbol"));
                String currencyName = cursor.getString(cursor.getColumnIndex("currency_name"));

                // Create simplified referenced objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                CurrencyEntity.Currency currency = new CurrencyEntity.Currency(
                        UUID.fromString(currencyId), currencyName, currencySymbol);

                invoices.add(new Invoice(invoiceId, blitz, visitId,
                        currency, printed, total, completed, cancelled));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoices;
    }

    public static class Invoice {
        private String id;
        private BlitzEntity.Blitz blitz;
        private String visitId;
        private CurrencyEntity.Currency currency;
        private Boolean printed;
        private Double total;
        private Boolean completed;
        private Boolean cancelled;

        public Invoice(String id, BlitzEntity.Blitz blitz, String visitId,
                 CurrencyEntity.Currency currency, Boolean printed, Double total,
                 Boolean completed, Boolean cancelled) {
            this.id = id;
            this.blitz = blitz;
            this.visitId = visitId;
            this.currency = currency;
            this.printed = printed;
            this.total = total;
            this.completed = completed;
            this.cancelled = cancelled;
        }

        public Invoice(String id, BlitzEntity.Blitz blitz, String visitId,
                     CurrencyEntity.Currency currency, Boolean printed, Double total,
                     Boolean completed) {
            this(id, blitz, visitId, currency, printed, total, completed, false);
        }

        public Invoice(String id, BlitzEntity.Blitz blitz, String visitId,
                     CurrencyEntity.Currency currency, Boolean printed, Double total) {
            this(id, blitz, visitId, currency, printed, total, false, false);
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

        public CurrencyEntity.Currency getCurrency() {
            return currency;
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
    }
}
