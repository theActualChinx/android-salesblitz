package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import com.zyoolah.salesblitzpro.persistence.dtos.IdNameValueDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReturnableMovementEntity implements BaseColumns {

    public static final String TABLE_NAME = "returnable_movements";
    public static final String COLUMN_BLITZ_ID = "blitz_id";
    public static final String COLUMN_CUSTOMER_ID = "customer_id";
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
                COLUMN_CUSTOMER_ID + " TEXT NOT NULL, " +
                COLUMN_RETURNABLE_ID + " TEXT NOT NULL, " +
                COLUMN_QUANTITY + " REAL NOT NULL, " +
                "FOREIGN KEY (" + COLUMN_BLITZ_ID + ") REFERENCES " +
                BlitzEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_CUSTOMER_ID + ") REFERENCES " +
                CustomerEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_RETURNABLE_ID + ") REFERENCES " +
                ReturnableEntity.TABLE_NAME + "(" + _ID + ")" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertReturnableMovement(String id, String blitzId, String customerId, String returnableId, Double quantity) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_BLITZ_ID, blitzId);
        values.put(COLUMN_CUSTOMER_ID, customerId);
        values.put(COLUMN_RETURNABLE_ID, returnableId);
        values.put(COLUMN_QUANTITY, quantity);
        db.insert(TABLE_NAME, null, values);
    }

    public List<ReturnableMovement> getReturnableMovementsByCustomer(String customerId) {
        String sql = "SELECT rm." + _ID + ", " +
                "rm." + COLUMN_BLITZ_ID + ", " +
                "rm." + COLUMN_CUSTOMER_ID + ", " +
                "rm." + COLUMN_RETURNABLE_ID + ", " +
                "rm." + COLUMN_QUANTITY + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "r." + ReturnableEntity.COLUMN_CODE + " AS returnable_code, " +
                "r." + ReturnableEntity.COLUMN_NAME + " AS returnable_name " +
                "FROM " + TABLE_NAME + " rm " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON rm." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + ReturnableEntity.TABLE_NAME + " r ON rm." + COLUMN_RETURNABLE_ID + " = r." + _ID + " " +
                "WHERE rm." + COLUMN_CUSTOMER_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{customerId});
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
                        UUID.fromString(customerId), returnable, quantity));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return movements;
    }

    public List<ReturnableMovement> getReturnableMovementsByBlitz(String blitzId) {
        String sql = "SELECT rm." + _ID + ", " +
                "rm." + COLUMN_BLITZ_ID + ", " +
                "rm." + COLUMN_CUSTOMER_ID + ", " +
                "rm." + COLUMN_RETURNABLE_ID + ", " +
                "rm." + COLUMN_QUANTITY + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "r." + ReturnableEntity.COLUMN_CODE + " AS returnable_code, " +
                "r." + ReturnableEntity.COLUMN_NAME + " AS returnable_name, " +
                "c." + CustomerEntity.COLUMN_NAME + " AS customer_name " +
                "FROM " + TABLE_NAME + " rm " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON rm." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "JOIN " + ReturnableEntity.TABLE_NAME + " r ON rm." + COLUMN_RETURNABLE_ID + " = r." + _ID + " " +
                "JOIN " + CustomerEntity.TABLE_NAME + " cv ON rm." + COLUMN_CUSTOMER_ID + " = cv." + _ID + " " +
                "JOIN " + CustomerEntity.TABLE_NAME + " c ON cv." + CustomerVisitEntity.COLUMN_CUSTOMER_ID + " = c." + _ID + " " +
                "WHERE rm." + COLUMN_BLITZ_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{blitzId});
        List<ReturnableMovement> movements = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String customerId = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_ID));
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
                CustomerEntity.Customer customerInfo = new CustomerEntity(this.db).getCustomerById(customerId);

                movements.add(new ReturnableMovement(UUID.fromString(id), blitz,
                        customerInfo, returnable, quantity));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return movements;
    }

    public IdNameValueDTO<Double> getReturnableMovementById(UUID movementId) {
        String sql = "SELECT rm." + _ID + ", " +
                "rm." + COLUMN_RETURNABLE_ID + ", " +
                "rm." + COLUMN_QUANTITY + ", " +
                "r." + ReturnableEntity.COLUMN_NAME + " AS returnable_name " +
                "FROM " + TABLE_NAME + " rm " +
                "JOIN " + ReturnableEntity.TABLE_NAME + " r ON rm." + COLUMN_RETURNABLE_ID + " = r." + _ID + " " +
                "WHERE rm." + _ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{movementId.toString()});

        IdNameValueDTO<Double> result = null;

        if (cursor.moveToFirst()) {
            UUID id = UUID.fromString(cursor.getString(cursor.getColumnIndex(_ID)));
            Double quantity = cursor.getDouble(cursor.getColumnIndex(COLUMN_QUANTITY));
            String returnableName = cursor.getString(cursor.getColumnIndex("returnable_name"));

            result = new IdNameValueDTO<>(
                    id,
                    returnableName,
                    quantity
            );
        }
        cursor.close();
        return result;
    }

    public void clearAll() {
        db.delete(TABLE_NAME, null, null);
    }

    public void deleteById(UUID id) {
        db.delete(TABLE_NAME, _ID + " = ?", new String[]{id.toString()});
    }

    // Simple class to hold visit information with customer name
    public static class VisitInfo {
        private final UUID id;
        private final String customerName;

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
        private final UUID id;
        private final BlitzEntity.Blitz blitz;
        private final Object customer; // Can be UUID or VisitInfo
        private final ReturnableEntity.Returnable returnable;
        private final Double quantity;

        // Constructor for simple visit ID
        public ReturnableMovement(UUID id, BlitzEntity.Blitz blitz, UUID customerId,
                               ReturnableEntity.Returnable returnable, Double quantity) {
            this.id = id;
            this.blitz = blitz;
            this.customer = customerId;
            this.returnable = returnable;
            this.quantity = quantity;
        }

        // Constructor for visit with customer info
        public ReturnableMovement(UUID id, BlitzEntity.Blitz blitz, CustomerEntity.Customer customer,
                               ReturnableEntity.Returnable returnable, Double quantity) {
            this.id = id;
            this.blitz = blitz;
            this.customer = customer;
            this.returnable = returnable;
            this.quantity = quantity;
        }

        public UUID getId() {
            return id;
        }

        public BlitzEntity.Blitz getBlitz() {
            return blitz;
        }

        public Object getCustomer() {
            return customer;
        }

        public ReturnableEntity.Returnable getReturnable() {
            return returnable;
        }

        public Double getQuantity() {
            return quantity;
        }

        // Helper methods to access visit information
        public UUID getVisitId() {
            if (customer instanceof UUID) {
                return (UUID) customer;
            } else if (customer instanceof VisitInfo) {
                return ((VisitInfo) customer).getId();
            }
            return null;
        }

        public String getCustomerName() {
            if (customer instanceof VisitInfo) {
                return ((VisitInfo) customer).getCustomerName();
            }
            return null;
        }
    }
}
