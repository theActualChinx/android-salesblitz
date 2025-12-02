package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReturnableEntity implements BaseColumns {

    public static final String TABLE_NAME = "returnables";
    public static final String COLUMN_CODE = "code";
    public static final String COLUMN_NAME = "name";

    private SQLiteDatabase db;

    public ReturnableEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_CODE + " TEXT NOT NULL, " +
                COLUMN_NAME + " TEXT NOT NULL" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertReturnable(String id, String code, String name) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_CODE, code);
        values.put(COLUMN_NAME, name);
        db.insert(TABLE_NAME, null, values);
    }

    public List<Returnable> getAllReturnables() {
        String sql = "SELECT * FROM " + TABLE_NAME;
        Cursor cursor = db.rawQuery(sql, null);
        List<Returnable> returnables = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String code = cursor.getString(cursor.getColumnIndex(COLUMN_CODE));
                String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
                returnables.add(new Returnable(UUID.fromString(id), code, name));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return returnables;
    }

    public Returnable getReturnableById(String id) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + _ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{id});
        Returnable returnable = null;
        if (cursor.moveToFirst()) {
            String returnableId = cursor.getString(cursor.getColumnIndex(_ID));
            String code = cursor.getString(cursor.getColumnIndex(COLUMN_CODE));
            String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
            returnable = new Returnable(UUID.fromString(returnableId), code, name);
        }
        cursor.close();
        return returnable;
    }

    public void clearAll() {
        db.delete(TABLE_NAME, null, null);
    }

    public static class Returnable {
        private UUID id;
        private String code;
        private String name;

        public Returnable(UUID id, String code, String name) {
            this.id = id;
            this.code = code;
            this.name = name;
        }

        public UUID getId() {
            return id;
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }
}
