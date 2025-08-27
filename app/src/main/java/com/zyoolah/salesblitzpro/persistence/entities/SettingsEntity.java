package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.zyoolah.salesblitzpro.persistence.dtos.SettingDTO;

public class SettingsEntity {

    public static final String TABLE_NAME = "settings";
    public static final String COLUMN_KEY = "thekey";
    public static final String COLUMN_VALUE = "value";

    private SQLiteDatabase db;

    public SettingsEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        this.db.execSQL("CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_KEY + " TEXT PRIMARY KEY, " +
                COLUMN_VALUE + " TEXT)"
        );
    }

    public void dropTable() {
        this.db.execSQL("DROP TABLE " + TABLE_NAME);
    }

    public void insertSettingValue(String key, String value) {
        ContentValues vals = new ContentValues();
        vals.put(COLUMN_KEY, key);
        vals.put(COLUMN_VALUE, value);
        this.db.insert(TABLE_NAME, null, vals);
    }

    public SettingDTO getSettingValue(String key) {
        String sql = "SELECT " + COLUMN_VALUE + " FROM " + TABLE_NAME + " WHERE " + COLUMN_KEY + " = ?";
        Cursor cursor = this.db.rawQuery(sql, new String[]{key});
        if (cursor.moveToFirst()) {
            String value = cursor.getString(cursor.getColumnIndex(COLUMN_VALUE));
            cursor.close();
            return new SettingDTO(key, value);
        }
        cursor.close();
        return null;
    }



}
