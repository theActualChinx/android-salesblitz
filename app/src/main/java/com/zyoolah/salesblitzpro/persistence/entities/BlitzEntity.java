package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class BlitzEntity implements BaseColumns {

    public static final String TABLE_NAME = "blitzes";
    public static final String COLUMN_CHANNEL = "channel";
    public static final String COLUMN_ROUTE = "route";
    public static final String COLUMN_START_TIME = "start_time";
    public static final String COLUMN_END_TIME = "end_time";
    public static final String COLUMN_COMPLETED = "completed";
    public static final String COLUMN_VISITS = "visits";
    public static final String COLUMN_INVOICES = "invoices";
    public static final String COLUMN_AMOUNT = "amount";
    public static final String COLUMN_LAST_HEARTBEAT = "last_heartbeat";

    private SQLiteDatabase db;

    public BlitzEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_CHANNEL + " TEXT, " +
                COLUMN_ROUTE + " TEXT, " +
                COLUMN_START_TIME + " INTEGER, " +
                COLUMN_END_TIME + " INTEGER, " +
                COLUMN_COMPLETED + " INTEGER, " + // Using INTEGER for boolean (0/1)
                COLUMN_VISITS + " INTEGER, " +
                COLUMN_INVOICES + " INTEGER, " +
                COLUMN_AMOUNT + " REAL, " +
                COLUMN_LAST_HEARTBEAT + " INTEGER" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertBlitz(String id, String channel, String route) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_CHANNEL, channel);
        values.put(COLUMN_ROUTE, route);
        values.put(COLUMN_START_TIME, System.currentTimeMillis() / 1000);
        db.insert(TABLE_NAME, null, values);
    }

    public List<Blitz> getAllBlitzes() {
        String sql = "SELECT * FROM " + TABLE_NAME;
        Cursor cursor = db.rawQuery(sql, null);
        List<Blitz> blitzes = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String channel = cursor.getString(cursor.getColumnIndex(COLUMN_CHANNEL));
                String route = cursor.getString(cursor.getColumnIndex(COLUMN_ROUTE));
                Long startTime = cursor.isNull(cursor.getColumnIndex(COLUMN_START_TIME)) ?
                        null : cursor.getLong(cursor.getColumnIndex(COLUMN_START_TIME));
                Long endTime = cursor.isNull(cursor.getColumnIndex(COLUMN_END_TIME)) ?
                        null : cursor.getLong(cursor.getColumnIndex(COLUMN_END_TIME));
                Boolean completed = cursor.isNull(cursor.getColumnIndex(COLUMN_COMPLETED)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_COMPLETED)) == 1;
                Integer visits = cursor.isNull(cursor.getColumnIndex(COLUMN_VISITS)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_VISITS));
                Integer invoices = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICES)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_INVOICES));
                Double amount = cursor.isNull(cursor.getColumnIndex(COLUMN_AMOUNT)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_AMOUNT));
                Long lastHeartbeat = cursor.isNull(cursor.getColumnIndex(COLUMN_LAST_HEARTBEAT)) ?
                        null : cursor.getLong(cursor.getColumnIndex(COLUMN_LAST_HEARTBEAT));

                blitzes.add(new Blitz(id, channel, route, startTime, endTime,
                                    completed, visits, invoices, amount, lastHeartbeat));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return blitzes;
    }

    public Blitz getCurrentBlitz() {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + COLUMN_END_TIME + " IS NULL";
        Cursor cursor = db.rawQuery(sql, null);
        Blitz blitz = null;
        if (cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndex(_ID));
            String channel = cursor.getString(cursor.getColumnIndex(COLUMN_CHANNEL));
            String route = cursor.getString(cursor.getColumnIndex(COLUMN_ROUTE));
            Long startTime = cursor.isNull(cursor.getColumnIndex(COLUMN_START_TIME)) ?
                    null : cursor.getLong(cursor.getColumnIndex(COLUMN_START_TIME));
            Long endTime = cursor.isNull(cursor.getColumnIndex(COLUMN_END_TIME)) ?
                    null : cursor.getLong(cursor.getColumnIndex(COLUMN_END_TIME));
            Boolean completed = cursor.isNull(cursor.getColumnIndex(COLUMN_COMPLETED)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_COMPLETED)) == 1;
            Integer visits = cursor.isNull(cursor.getColumnIndex(COLUMN_VISITS)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_VISITS));
            Integer invoices = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICES)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_INVOICES));
            Double amount = cursor.isNull(cursor.getColumnIndex(COLUMN_AMOUNT)) ?
                    null : cursor.getDouble(cursor.getColumnIndex(COLUMN_AMOUNT));
            Long lastHeartbeat = cursor.isNull(cursor.getColumnIndex(COLUMN_LAST_HEARTBEAT)) ?
                    null : cursor.getLong(cursor.getColumnIndex(COLUMN_LAST_HEARTBEAT));

            blitz = new Blitz(id, channel, route, startTime, endTime,
                          completed, visits, invoices, amount, lastHeartbeat);
        }
        cursor.close();
        return blitz;
    }

    public Blitz getBlitzById(String id) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + _ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{id});
        Blitz blitz = null;
        if (cursor.moveToFirst()) {
            String blitzId = cursor.getString(cursor.getColumnIndex(_ID));
            String channel = cursor.getString(cursor.getColumnIndex(COLUMN_CHANNEL));
            String route = cursor.getString(cursor.getColumnIndex(COLUMN_ROUTE));
            Long startTime = cursor.isNull(cursor.getColumnIndex(COLUMN_START_TIME)) ?
                    null : cursor.getLong(cursor.getColumnIndex(COLUMN_START_TIME));
            Long endTime = cursor.isNull(cursor.getColumnIndex(COLUMN_END_TIME)) ?
                    null : cursor.getLong(cursor.getColumnIndex(COLUMN_END_TIME));
            Boolean completed = cursor.isNull(cursor.getColumnIndex(COLUMN_COMPLETED)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_COMPLETED)) == 1;
            Integer visits = cursor.isNull(cursor.getColumnIndex(COLUMN_VISITS)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_VISITS));
            Integer invoices = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICES)) ?
                    null : cursor.getInt(cursor.getColumnIndex(COLUMN_INVOICES));
            Double amount = cursor.isNull(cursor.getColumnIndex(COLUMN_AMOUNT)) ?
                    null : cursor.getDouble(cursor.getColumnIndex(COLUMN_AMOUNT));
            Long lastHeartbeat = cursor.isNull(cursor.getColumnIndex(COLUMN_LAST_HEARTBEAT)) ?
                    null : cursor.getLong(cursor.getColumnIndex(COLUMN_LAST_HEARTBEAT));

            blitz = new Blitz(blitzId, channel, route, startTime, endTime,
                          completed, visits, invoices, amount, lastHeartbeat);
        }
        cursor.close();
        return blitz;
    }

    /**
     * Completes a blitz by setting the end time, completed flag, and updating metrics
     * @param blitzId ID of the blitz to complete
     * @return true if blitz was successfully completed, false otherwise
     */
    public boolean completeBlitz(String blitzId) {

        ContentValues values = new ContentValues();
        values.put(COLUMN_END_TIME, System.currentTimeMillis() / 1000);
        values.put(COLUMN_COMPLETED, 1); // true

        int rowsAffected = db.update(TABLE_NAME, values, _ID + " = ?", new String[]{blitzId});

        new CustomerEntity(db).clearAll();
        new CustomerVisitEntity(db).clearAll();
        new InvoiceEntity(db).clearAll();
        new InvoiceLineEntity(db).clearAll();
        new PaymentMethodEntity(db).clearAll();
        new StockMovementEntity(db).clearAll();
        new ProductEntity(db).clearAll();
        new ReturnableEntity(db).clearAll();
        new ReturnableMovementEntity(db).clearAll();
        new CustomerCategoryEntity(db).clearAll();
        new CurrencyEntity(db).clearAll();

        boolean cleared = rowsAffected > 0;;
        if (cleared) {
            this.db.delete(TABLE_NAME, null, null);
        }
        return cleared;
    }

    public static class Blitz {
        private String id;
        private String channel;
        private String route;
        private Long startTime;
        private Long endTime;
        private Boolean completed;
        private Integer visits;
        private Integer invoices;
        private Double amount;
        private Long lastHeartbeat;

        public Blitz(String id, String channel, String route, Long startTime, Long endTime,
                     Boolean completed, Integer visits, Integer invoices,
                     Double amount, Long lastHeartbeat) {
            this.id = id;
            this.channel = channel;
            this.route = route;
            this.startTime = startTime;
            this.endTime = endTime;
            this.completed = completed;
            this.visits = visits;
            this.invoices = invoices;
            this.amount = amount;
            this.lastHeartbeat = lastHeartbeat;
        }

        public String getId() {
            return id;
        }

        public String getChannel() {
            return channel;
        }

        public String getRoute() {
            return route;
        }

        public Long getStartTime() {
            return startTime;
        }

        public Long getEndTime() {
            return endTime;
        }

        public Boolean getCompleted() {
            return completed;
        }

        public Integer getVisits() {
            return visits;
        }

        public Integer getInvoices() {
            return invoices;
        }

        public Double getAmount() {
            return amount;
        }

        public Long getLastHeartbeat() {
            return lastHeartbeat;
        }

        public Date getStartTimeAsDate() {
            return startTime != null ? new Date(startTime) : null;
        }

        public Date getEndTimeAsDate() {
            return endTime != null ? new Date(endTime) : null;
        }

        public Date getLastHeartbeatAsDate() {
            return lastHeartbeat != null ? new Date(lastHeartbeat) : null;
        }
    }
}
