package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.provider.BaseColumns;
import android.util.Base64;

import com.squareup.picasso3.BitmapUtils;
import com.zyoolah.salesblitzpro.persistence.dtos.CompanyDTO;

public class CompanyEntity implements BaseColumns {

    public static final String TABLE_NAME = "companies";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_LOGO = "logo";

    private SQLiteDatabase db;

    public CompanyEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_LOGO + " TEXT NOT NULL" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertCompany(String id, String name, String logo) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_LOGO, logo);
        db.insert(TABLE_NAME, null, values);
    }

    public CompanyDTO getCompany() {
        String sql = "SELECT * FROM " + TABLE_NAME;
        Cursor cursor = db.rawQuery(sql, new String[]{});
        if (cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndex(_ID));
            String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
            String logo = cursor.getString(cursor.getColumnIndex(COLUMN_LOGO));
            cursor.close();
            byte[] bytes = Base64.decode(logo, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            return new CompanyDTO(id, name, bitmap);
        }
        cursor.close();
        return null;
    }

}
