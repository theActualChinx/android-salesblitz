package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CustomerCategoryEntity implements BaseColumns {

    public static final String TABLE_NAME = "customer_categories";
    public static final String COLUMN_NAME = "name";

    private SQLiteDatabase db;

    public CustomerCategoryEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_NAME + " TEXT NOT NULL" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertCustomerCategory(String id, String name) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_NAME, name);
        db.insert(TABLE_NAME, null, values);
    }

    public List<IdNameDTO> getAllCustomerCategories() {
        String sql = "SELECT " + _ID + ", " + COLUMN_NAME + " FROM " + TABLE_NAME;
        Cursor cursor = db.rawQuery(sql, null);
        List<IdNameDTO> categories = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
                categories.add(new IdNameDTO(UUID.fromString(id), name));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return categories;
    }

    public void clearAll() {
        db.delete(TABLE_NAME, null, null);
    }
}