package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class CustomerEntity implements BaseColumns {

    public static final String TABLE_NAME = "customers";
    public static final String COLUMN_BLITZ_ID = "blitz_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_TYPE_ID = "type_id";
    public static final String COLUMN_PHONE_NUMBER = "phone_number";
    public static final String COLUMN_GEO_LOCATION = "geo_location";
    public static final String COLUMN_CREATION_TIME = "creation_time";
    public static final String COLUMN_CREDIT_LIMIT = "credit_limit";
    public static final String COLUMN_BALANCE = "balance";
    public static final String COLUMN_SYNCED = "synced";
    public static final String COLUMN_SYNCED_TIME = "synced_time";

    private SQLiteDatabase db;

    public CustomerEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_BLITZ_ID + " TEXT, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_TYPE_ID + " TEXT, " +
                COLUMN_PHONE_NUMBER + " TEXT, " +
                COLUMN_GEO_LOCATION + " TEXT, " +
                COLUMN_CREATION_TIME + " INTEGER, " +
                COLUMN_CREDIT_LIMIT + " REAL, " +
                COLUMN_BALANCE + " REAL, " +
                COLUMN_SYNCED + " INTEGER, " +
                COLUMN_SYNCED_TIME + " INTEGER, " +
                "FOREIGN KEY (" + COLUMN_BLITZ_ID + ") REFERENCES " +
                BlitzEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_TYPE_ID + ") REFERENCES " +
                CustomerCategoryEntity.TABLE_NAME + "(" + _ID + ")" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertCustomer(String id, String blitzId, String name, String typeId,
                              String phoneNumber, String geoLocation, Long creationTime,
                              Double creditLimit, Double balance) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_BLITZ_ID, blitzId);
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_TYPE_ID, typeId);
        values.put(COLUMN_PHONE_NUMBER, phoneNumber);
        values.put(COLUMN_GEO_LOCATION, geoLocation);
        values.put(COLUMN_CREATION_TIME, creationTime);
        values.put(COLUMN_CREDIT_LIMIT, creditLimit);
        values.put(COLUMN_BALANCE, balance);
        values.put(COLUMN_SYNCED, 0); // Default to unsynced
        db.insert(TABLE_NAME, null, values);
    }

    public List<Customer> getAllCustomers() {
        String sql = "SELECT c." + _ID + ", " +
                "c." + COLUMN_BLITZ_ID + ", " +
                "c." + COLUMN_NAME + ", " +
                "c." + COLUMN_TYPE_ID + ", " +
                "c." + COLUMN_PHONE_NUMBER + ", " +
                "c." + COLUMN_GEO_LOCATION + ", " +
                "c." + COLUMN_CREATION_TIME + ", " +
                "c." + COLUMN_CREDIT_LIMIT + ", " +
                "c." + COLUMN_BALANCE + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "cc." + CustomerCategoryEntity.COLUMN_NAME + " AS category_name " +
                "FROM " + TABLE_NAME + " c " +
                "LEFT JOIN " + BlitzEntity.TABLE_NAME + " b ON c." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "LEFT JOIN " + CustomerCategoryEntity.TABLE_NAME + " cc ON c." + COLUMN_TYPE_ID + " = cc." + _ID;

        Cursor cursor = db.rawQuery(sql, null);
        List<Customer> customers = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String blitzId = cursor.isNull(cursor.getColumnIndex(COLUMN_BLITZ_ID)) ?
                        null : cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
                String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
                String typeId = cursor.isNull(cursor.getColumnIndex(COLUMN_TYPE_ID)) ?
                        null : cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_ID));
                String phoneNumber = cursor.getString(cursor.getColumnIndex(COLUMN_PHONE_NUMBER));
                String geoLocation = cursor.getString(cursor.getColumnIndex(COLUMN_GEO_LOCATION));
                Long creationTime = cursor.isNull(cursor.getColumnIndex(COLUMN_CREATION_TIME)) ?
                        null : cursor.getLong(cursor.getColumnIndex(COLUMN_CREATION_TIME));
                Double creditLimit = cursor.isNull(cursor.getColumnIndex(COLUMN_CREDIT_LIMIT)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_CREDIT_LIMIT));
                Double balance = cursor.isNull(cursor.getColumnIndex(COLUMN_BALANCE)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_BALANCE));

                // Get referenced data
                String blitzChannel = cursor.isNull(cursor.getColumnIndex("blitz_channel")) ?
                        null : cursor.getString(cursor.getColumnIndex("blitz_channel"));
                String categoryName = cursor.isNull(cursor.getColumnIndex("category_name")) ?
                        null : cursor.getString(cursor.getColumnIndex("category_name"));

                // Create simplified referenced objects with minimal information
                BlitzEntity.Blitz blitz = blitzId != null ?
                        new BlitzEntity.Blitz(blitzId, blitzChannel, null, null, null, null, null, null, null, null) : null;

                CustomerCategoryInfo categoryInfo = typeId != null ?
                        new CustomerCategoryInfo(UUID.fromString(typeId), categoryName) : null;

                customers.add(new Customer(id, blitz, name, categoryInfo,
                        phoneNumber, geoLocation, creationTime, creditLimit, balance));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return customers;
    }

    public List<Customer> getCustomersByBlitz(String blitzId) {
        String sql = "SELECT c." + _ID + ", " +
                "c." + COLUMN_BLITZ_ID + ", " +
                "c." + COLUMN_NAME + ", " +
                "c." + COLUMN_TYPE_ID + ", " +
                "c." + COLUMN_PHONE_NUMBER + ", " +
                "c." + COLUMN_GEO_LOCATION + ", " +
                "c." + COLUMN_CREATION_TIME + ", " +
                "c." + COLUMN_CREDIT_LIMIT + ", " +
                "c." + COLUMN_BALANCE + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "cc." + CustomerCategoryEntity.COLUMN_NAME + " AS category_name " +
                "FROM " + TABLE_NAME + " c " +
                "LEFT JOIN " + BlitzEntity.TABLE_NAME + " b ON c." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "LEFT JOIN " + CustomerCategoryEntity.TABLE_NAME + " cc ON c." + COLUMN_TYPE_ID + " = cc." + _ID + " " +
                "WHERE c." + COLUMN_BLITZ_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{blitzId});
        List<Customer> customers = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
                String typeId = cursor.isNull(cursor.getColumnIndex(COLUMN_TYPE_ID)) ?
                        null : cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_ID));
                String phoneNumber = cursor.getString(cursor.getColumnIndex(COLUMN_PHONE_NUMBER));
                String geoLocation = cursor.getString(cursor.getColumnIndex(COLUMN_GEO_LOCATION));
                Long creationTime = cursor.isNull(cursor.getColumnIndex(COLUMN_CREATION_TIME)) ?
                        null : cursor.getLong(cursor.getColumnIndex(COLUMN_CREATION_TIME));
                Double creditLimit = cursor.isNull(cursor.getColumnIndex(COLUMN_CREDIT_LIMIT)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_CREDIT_LIMIT));
                Double balance = cursor.isNull(cursor.getColumnIndex(COLUMN_BALANCE)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_BALANCE));

                // Get referenced data
                String blitzChannel = cursor.isNull(cursor.getColumnIndex("blitz_channel")) ?
                        null : cursor.getString(cursor.getColumnIndex("blitz_channel"));
                String categoryName = cursor.isNull(cursor.getColumnIndex("category_name")) ?
                        null : cursor.getString(cursor.getColumnIndex("category_name"));

                // Create simplified referenced objects with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(blitzId, blitzChannel, null, null, null, null, null, null, null, null);

                CustomerCategoryInfo categoryInfo = typeId != null ?
                        new CustomerCategoryInfo(UUID.fromString(typeId), categoryName) : null;

                customers.add(new Customer(id, blitz, name, categoryInfo,
                        phoneNumber, geoLocation, creationTime, creditLimit, balance));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return customers;
    }

    public Customer getCustomerById(String id) {
        String sql = "SELECT c." + _ID + ", " +
                "c." + COLUMN_BLITZ_ID + ", " +
                "c." + COLUMN_NAME + ", " +
                "c." + COLUMN_TYPE_ID + ", " +
                "c." + COLUMN_PHONE_NUMBER + ", " +
                "c." + COLUMN_GEO_LOCATION + ", " +
                "c." + COLUMN_CREATION_TIME + ", " +
                "c." + COLUMN_CREDIT_LIMIT + ", " +
                "c." + COLUMN_BALANCE + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "cc." + CustomerCategoryEntity.COLUMN_NAME + " AS category_name " +
                "FROM " + TABLE_NAME + " c " +
                "LEFT JOIN " + BlitzEntity.TABLE_NAME + " b ON c." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "LEFT JOIN " + CustomerCategoryEntity.TABLE_NAME + " cc ON c." + COLUMN_TYPE_ID + " = cc." + _ID + " " +
                "WHERE c." + _ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{id});
        Customer customer = null;

        if (cursor.moveToFirst()) {
            String customerId = cursor.getString(cursor.getColumnIndex(_ID));
            String blitzId = cursor.isNull(cursor.getColumnIndex(COLUMN_BLITZ_ID)) ?
                    null : cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
            String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
            String typeId = cursor.isNull(cursor.getColumnIndex(COLUMN_TYPE_ID)) ?
                    null : cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_ID));
            String phoneNumber = cursor.getString(cursor.getColumnIndex(COLUMN_PHONE_NUMBER));
            String geoLocation = cursor.getString(cursor.getColumnIndex(COLUMN_GEO_LOCATION));
            Long creationTime = cursor.isNull(cursor.getColumnIndex(COLUMN_CREATION_TIME)) ?
                    null : cursor.getLong(cursor.getColumnIndex(COLUMN_CREATION_TIME));
            Double creditLimit = cursor.isNull(cursor.getColumnIndex(COLUMN_CREDIT_LIMIT)) ?
                    null : cursor.getDouble(cursor.getColumnIndex(COLUMN_CREDIT_LIMIT));
            Double balance = cursor.isNull(cursor.getColumnIndex(COLUMN_BALANCE)) ?
                    null : cursor.getDouble(cursor.getColumnIndex(COLUMN_BALANCE));

            // Get referenced data
            String blitzChannel = cursor.isNull(cursor.getColumnIndex("blitz_channel")) ?
                    null : cursor.getString(cursor.getColumnIndex("blitz_channel"));
            String categoryName = cursor.isNull(cursor.getColumnIndex("category_name")) ?
                    null : cursor.getString(cursor.getColumnIndex("category_name"));

            // Create simplified referenced objects with minimal information
            BlitzEntity.Blitz blitz = blitzId != null ?
                    new BlitzEntity.Blitz(blitzId, blitzChannel, null, null, null, null, null, null, null, null) : null;

            CustomerCategoryInfo categoryInfo = typeId != null ?
                    new CustomerCategoryInfo(UUID.fromString(typeId), categoryName) : null;

            customer = new Customer(customerId, blitz, name, categoryInfo,
                    phoneNumber, geoLocation, creationTime, creditLimit, balance);
        }
        cursor.close();
        return customer;
    }

    /**
     * Fetches all unsynced customer records
     * @return List of unsynced customers
     */
    public List<Customer> fetchUnsynced() {
        String sql = "SELECT c." + _ID + ", " +
                "c." + COLUMN_BLITZ_ID + ", " +
                "c." + COLUMN_NAME + ", " +
                "c." + COLUMN_TYPE_ID + ", " +
                "c." + COLUMN_PHONE_NUMBER + ", " +
                "c." + COLUMN_GEO_LOCATION + ", " +
                "c." + COLUMN_CREATION_TIME + ", " +
                "c." + COLUMN_CREDIT_LIMIT + ", " +
                "c." + COLUMN_BALANCE + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "cc." + CustomerCategoryEntity.COLUMN_NAME + " AS category_name " +
                "FROM " + TABLE_NAME + " c " +
                "LEFT JOIN " + BlitzEntity.TABLE_NAME + " b ON c." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "LEFT JOIN " + CustomerCategoryEntity.TABLE_NAME + " cc ON c." + COLUMN_TYPE_ID + " = cc." + _ID + " " +
                "WHERE c." + COLUMN_SYNCED + " = 0 OR c." + COLUMN_SYNCED + " IS NULL";

        Cursor cursor = db.rawQuery(sql, null);
        List<Customer> customers = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String blitzId = cursor.isNull(cursor.getColumnIndex(COLUMN_BLITZ_ID)) ?
                        null : cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID));
                String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
                String typeId = cursor.isNull(cursor.getColumnIndex(COLUMN_TYPE_ID)) ?
                        null : cursor.getString(cursor.getColumnIndex(COLUMN_TYPE_ID));
                String phoneNumber = cursor.getString(cursor.getColumnIndex(COLUMN_PHONE_NUMBER));
                String geoLocation = cursor.getString(cursor.getColumnIndex(COLUMN_GEO_LOCATION));
                Long creationTime = cursor.isNull(cursor.getColumnIndex(COLUMN_CREATION_TIME)) ?
                        null : cursor.getLong(cursor.getColumnIndex(COLUMN_CREATION_TIME));
                Double creditLimit = cursor.isNull(cursor.getColumnIndex(COLUMN_CREDIT_LIMIT)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_CREDIT_LIMIT));
                Double balance = cursor.isNull(cursor.getColumnIndex(COLUMN_BALANCE)) ?
                        null : cursor.getDouble(cursor.getColumnIndex(COLUMN_BALANCE));

                // Get referenced data
                String blitzChannel = cursor.isNull(cursor.getColumnIndex("blitz_channel")) ?
                        null : cursor.getString(cursor.getColumnIndex("blitz_channel"));
                String categoryName = cursor.isNull(cursor.getColumnIndex("category_name")) ?
                        null : cursor.getString(cursor.getColumnIndex("category_name"));

                // Create simplified referenced objects with minimal information
                BlitzEntity.Blitz blitz = blitzId != null ?
                        new BlitzEntity.Blitz(blitzId, blitzChannel, null, null, null, null, null, null, null, null) : null;

                CustomerCategoryInfo categoryInfo = typeId != null ?
                        new CustomerCategoryInfo(UUID.fromString(typeId), categoryName) : null;

                customers.add(new Customer(id, blitz, name, categoryInfo,
                        phoneNumber, geoLocation, creationTime, creditLimit, balance));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return customers;
    }

    public void clearAll() {
        db.delete(TABLE_NAME, null, null);
    }

    /**
     * Updates a customer record to mark it as synced
     * @param customerId The ID of the customer to mark as synced
     * @return Number of rows affected (1 if successful, 0 if not found)
     */
    public int markAsSynced(String customerId) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_SYNCED, 1);
        values.put(COLUMN_SYNCED_TIME, System.currentTimeMillis());

        return db.update(TABLE_NAME, values, _ID + " = ?", new String[]{customerId});
    }

    /**
     * Updates multiple customer records to mark them as synced
     * @param customerIds List of customer IDs to mark as synced
     * @return Number of rows affected
     */
    public int markAsSynced(List<String> customerIds) {
        int totalUpdated = 0;
        db.beginTransaction();
        try {
            for (String id : customerIds) {
                ContentValues values = new ContentValues();
                values.put(COLUMN_SYNCED, 1);
                values.put(COLUMN_SYNCED_TIME, System.currentTimeMillis());

                int updated = db.update(TABLE_NAME, values, _ID + " = ?", new String[]{id});
                totalUpdated += updated;
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return totalUpdated;
    }

    // Simple class to hold customer category information
    public static class CustomerCategoryInfo {
        private UUID id;
        private String name;

        public CustomerCategoryInfo(UUID id, String name) {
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

    public static class Customer {
        private String id;
        private BlitzEntity.Blitz blitz;
        private String name;
        private CustomerCategoryInfo type;
        private String phoneNumber;
        private String geoLocation;
        private Long creationTime;
        private Double creditLimit;
        private Double balance;

        public Customer(String id, BlitzEntity.Blitz blitz, String name, CustomerCategoryInfo type,
                      String phoneNumber, String geoLocation, Long creationTime,
                      Double creditLimit, Double balance) {
            this.id = id;
            this.blitz = blitz;
            this.name = name;
            this.type = type;
            this.phoneNumber = phoneNumber;
            this.geoLocation = geoLocation;
            this.creationTime = creationTime;
            this.creditLimit = creditLimit;
            this.balance = balance;
        }

        public String getId() {
            return id;
        }

        public BlitzEntity.Blitz getBlitz() {
            return blitz;
        }

        public String getName() {
            return name;
        }

        public CustomerCategoryInfo getType() {
            return type;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }

        public String getGeoLocation() {
            return geoLocation;
        }

        public Long getCreationTime() {
            return creationTime;
        }

        public Date getCreationTimeAsDate() {
            return creationTime != null ? new Date(creationTime) : null;
        }

        public Double getCreditLimit() {
            return creditLimit;
        }

        public Double getBalance() {
            return balance;
        }
    }
}
