package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class ReceiptDetailEntity {

    public static final String TABLE_NAME = "receipt_details";
    public static final String COLUMN_TYPE = "the_type";
    public static final String COLUMN_TEXT = "the_text";

    private SQLiteDatabase db;

    public ReceiptDetailEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                COLUMN_TYPE + " TEXT PRIMARY KEY NOT NULL, " +
                COLUMN_TEXT + " TEXT NOT NULL" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertReceiptDetail(String type, String text) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_TEXT, text);
        db.insert(TABLE_NAME, null, values);
    }

    public List<ReceiptDetail> findByType(String type) {
        String sql = "SELECT * FROM " + TABLE_NAME +
                " WHERE " + COLUMN_TYPE + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{type});
        List<ReceiptDetail> receiptDetails = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String text = cursor.getString(cursor.getColumnIndex(COLUMN_TEXT));
                receiptDetails.add(new ReceiptDetail(type, text));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return receiptDetails;
    }

    public List<ReceiptDetail> getAll() {
        String sql = "SELECT * FROM " + TABLE_NAME;

        Cursor cursor = db.rawQuery(sql, null);
        List<ReceiptDetail> receiptDetails = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String type = cursor.getString(cursor.getColumnIndex(COLUMN_TYPE));
                String text = cursor.getString(cursor.getColumnIndex(COLUMN_TEXT));

                receiptDetails.add(new ReceiptDetail(type, text));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return receiptDetails;
    }

    public void deleteAll() {
        db.delete(TABLE_NAME, null, null);
    }

    public static class ReceiptDetail {
        private String type;
        private String text;

        public ReceiptDetail(String type, String text) {
            this.type = type;
            this.text = text;
        }

        public String getType() {
            return type;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }
    }
}
