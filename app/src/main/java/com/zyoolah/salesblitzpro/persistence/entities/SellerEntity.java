package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import com.zyoolah.salesblitzpro.persistence.dtos.SellerDTO;

public class SellerEntity implements BaseColumns {

    public static final String TABLE_NAME = "sellers";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_PHONE_NUMBER = "phone_number";
    public static final String COLUMN_CUSTOMER_CODE = "customer_code";
    public static final String COLUMN_BALANCE = "balance";
    public static final String COLUMN_CREDIT_LIMIT = "credit_limit";
    public static final String COLUMN_CODE = "code";

    private SQLiteDatabase db;

    public SellerEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_PHONE_NUMBER + " TEXT NOT NULL, " +
                COLUMN_CUSTOMER_CODE + " TEXT NOT NULL, " +
                COLUMN_BALANCE + " REAL NOT NULL, " +
                COLUMN_CREDIT_LIMIT + " REAL NOT NULL, " +
                COLUMN_CODE + " TEXT NOT NULL" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertSeller(String id, String name, String phoneNumber, String customerCode, double balance, double creditLimit, String code) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_PHONE_NUMBER, phoneNumber);
        values.put(COLUMN_CUSTOMER_CODE, customerCode);
        values.put(COLUMN_BALANCE, balance);
        values.put(COLUMN_CREDIT_LIMIT, creditLimit);
        values.put(COLUMN_CODE, code);
        db.insert(TABLE_NAME, null, values);
    }

    public void updateSeller(String id, double balance, double creditLimit) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_BALANCE, balance);
        values.put(COLUMN_CREDIT_LIMIT, creditLimit);
        db.update(TABLE_NAME, values, _ID + " = ?", new String[]{id});
    }

    public boolean checkExists(String id) {
        String sql = "SELECT 1 FROM " + TABLE_NAME + " WHERE " + _ID + " = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{id})) {
            return cursor.moveToFirst();
        }
    }

    public SellerDTO getSeller() {
        String sql = "SELECT * FROM " + TABLE_NAME;
        try (Cursor cursor = db.rawQuery(sql, new String[]{})) {
            if (cursor.moveToFirst()) {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
                String phoneNumber = cursor.getString(cursor.getColumnIndex(COLUMN_PHONE_NUMBER));
                String customerCode = cursor.getString(cursor.getColumnIndex(COLUMN_CUSTOMER_CODE));
                double balance = cursor.getDouble(cursor.getColumnIndex(COLUMN_BALANCE));
                double creditLimit = cursor.getDouble(cursor.getColumnIndex(COLUMN_CREDIT_LIMIT));
                String code = cursor.getString(cursor.getColumnIndex(COLUMN_CODE));
                return new SellerDTO(id, name, phoneNumber, customerCode, balance, creditLimit, code);
            }
        }
        return null;
    }

}
