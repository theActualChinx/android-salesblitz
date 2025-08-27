package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReturnableMovementEntity implements BaseColumns {

    public static final String TABLE_NAME = "returnable_movements";
    public static final String COLUMN_BLITZ_ID = "blitz_id";
    public static final String COLUMN_VISIT_ID = "visit_id";
    public static final String COLUMN_RETURNABLE_ID = "returnable_id";
    public static final String COLUMN_QUANTITY = "quantity";

    private SQLiteDatabase db;

    public ReturnableMovementEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_BLITZ_ID + " TEXT NOT NULL, " +
                COLUMN_VISIT_ID + " TEXT NOT NULL, " +
                COLUMN_RETURNABLE_ID + " TEXT NOT NULL, " +
                COLUMN_QUANTITY + " REAL NOT NULL, " +
                "FOREIGN KEY (" + COLUMN_BLITZ_ID + ") REFERENCES " +
                BlitzEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_VISIT_ID + ") REFERENCES " +
                CustomerVisitEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_RETURNABLE_ID + ") REFERENCES " +
                ReturnableEntity.TABLE_NAME + "(" + _ID + ")" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertReturnableMovement(String id, String blitzId, String visitId,
                                       String returnableId, Double quantity) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_BLITZ_ID, blitzId);
        values.put(COLUMN_VISIT_ID, visitId);
        values.put(COLUMN_RETURNABLE_ID, returnableId);
        values.put(COLUMN_QUANTITY, quantity);
        db.insert(TABLE_NAME, null, values);
    }

    public List<ReturnableMovement> getReturnableMovementsByVisit(String visitId) {
        String sql = "SELECT rm." + _ID + ", " +
                "rm." + COLUMN_BLITZ_ID + ", " +
                "rm." + COLUMN_VISIT_ID + ", " +
                "rm." + COLUMN_RETURNABLE_ID + ", " +
                "rm." + COLUMN_QUANTITY + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "r." + ReturnableEntity.COLUMN_CODE + " AS returnable_code, " +
                "r." + ReturnableEntity.COLUMN_NAME + " AS returnable_name " +
                "FROM " + TABLE_NAME + " rm " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON rm." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + ReturnableEntity.TABLE_NAME + " r ON rm." + COLUMN_RETURNABLE_ID + " = r." + _ID + " " +
                "WHERE rm." + COLUMN_VISIT_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{visitId});
        List<ReturnableMovement> movements = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String blitzId = cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
                String returnableId = cursor.getString(cursor.getColumnIndex(COLUMN_RETURNABLE_ID));
                Double quantity = cursor.getDouble(cursor.getColumnIndex(COLUMN_QUANTITY));

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));
                String returnableCode = cursor.getString(cursor.getColumnIndex("returnable_code"));
                String returnableName = cursor.getString(cursor.getColumnIndex("returnable_name"));

                // Create simplified objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                ReturnableEntity.Returnable returnable = new ReturnableEntity.Returnable(
                        UUID.fromString(returnableId), returnableCode, returnableName);

                movements.add(new ReturnableMovement(UUID.fromString(id), blitz,
                        UUID.fromString(visitId), returnable, quantity));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return movements;
    }

    public List<ReturnableMovement> getReturnableMovementsByBlitz(String blitzId) {
        String sql = "SELECT rm." + _ID + ", " +
                "rm." + COLUMN_BLITZ_ID + ", " +
                "rm." + COLUMN_VISIT_ID + ", " +
                "rm." + COLUMN_RETURNABLE_ID + ", " +
                "rm." + COLUMN_QUANTITY + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "r." + ReturnableEntity.COLUMN_CODE + " AS returnable_code, " +
                "r." + ReturnableEntity.COLUMN_NAME + " AS returnable_name, " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name " +
                "FROM " + TABLE_NAME + " rm " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON rm." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + ReturnableEntity.TABLE_NAME + " r ON rm." + COLUMN_RETURNABLE_ID + " = r." + _ID + " " +
                "JOIN " + CustomerVisitEntity.TABLE_NAME + " cv ON rm." + COLUMN_VISIT_ID + " = cv." + _ID + " " +
                "JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + CustomerVisitEntity.COLUMN_CUSTOMER_ID + " = c." + _ID + " " +
                "WHERE rm." + COLUMN_BLITZ_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{blitzId});
        List<ReturnableMovement> movements = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String visitId = cursor.getString(cursor.getColumnIndex(COLUMN_VISIT_ID));
                String returnableId = cursor.getString(cursor.getColumnIndex(COLUMN_RETURNABLE_ID));
                Double quantity = cursor.getDouble(cursor.getColumnIndex(COLUMN_QUANTITY));

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));
                String returnableCode = cursor.getString(cursor.getColumnIndex("returnable_code"));
                String returnableName = cursor.getString(cursor.getColumnIndex("returnable_name"));
                String customerName = cursor.getString(cursor.getColumnIndex("customer_name"));

                // Create simplified objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                ReturnableEntity.Returnable returnable = new ReturnableEntity.Returnable(
                        UUID.fromString(returnableId), returnableCode, returnableName);

                // Add customer information to the visit ID
                VisitInfo visit = new VisitInfo(UUID.fromString(visitId), customerName);

                movements.add(new ReturnableMovement(UUID.fromString(id), blitz,
                        visit, returnable, quantity));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return movements;
    }

    // Simple class to hold visit information with customer name
    public static class VisitInfo {
        private UUID id;
        private String customerName;

        public VisitInfo(UUID id, String customerName) {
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

    public static class ReturnableMovement {
        private UUID id;
        private BlitzEntity.Blitz blitz;
        private Object visit; // Can be UUID or VisitInfo
        private ReturnableEntity.Returnable returnable;
        private Double quantity;

        // Constructor for simple visit ID
        public ReturnableMovement(UUID id, BlitzEntity.Blitz blitz, UUID visitId,
                               ReturnableEntity.Returnable returnable, Double quantity) {
            this.id = id;
            this.blitz = blitz;
            this.visit = visitId;
            this.returnable = returnable;
            this.quantity = quantity;
        }

        // Constructor for visit with customer info
        public ReturnableMovement(UUID id, BlitzEntity.Blitz blitz, VisitInfo visit,
                               ReturnableEntity.Returnable returnable, Double quantity) {
            this.id = id;
            this.blitz = blitz;
            this.visit = visit;
            this.returnable = returnable;
            this.quantity = quantity;
        }

        public UUID getId() {
            return id;
        }

        public BlitzEntity.Blitz getBlitz() {
            return blitz;
        }

        public Object getVisit() {
            return visit;
        }

        public ReturnableEntity.Returnable getReturnable() {
            return returnable;
        }

        public Double getQuantity() {
            return quantity;
        }

        // Helper methods to access visit information
        public UUID getVisitId() {
            if (visit instanceof UUID) {
                return (UUID) visit;
            } else if (visit instanceof VisitInfo) {
                return ((VisitInfo) visit).getId();
            }
            return null;
        }

        public String getCustomerName() {
            if (visit instanceof VisitInfo) {
                return ((VisitInfo) visit).getCustomerName();
            }
            return null;
        }
    }
}
