package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CurrencyEntity implements BaseColumns {

    public static final String TABLE_NAME = "currencies";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_SYMBOL = "symbol";

    private SQLiteDatabase db;

    public CurrencyEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_SYMBOL + " TEXT NOT NULL" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertCurrency(String id, String name, String symbol) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_SYMBOL, symbol);
        db.insert(TABLE_NAME, null, values);
    }

    public List<IdNameDTO> getAllCurrencies() {
        String sql = "SELECT " + _ID + ", " + COLUMN_NAME + " FROM " + TABLE_NAME;
        Cursor cursor = db.rawQuery(sql, null);
        List<IdNameDTO> currencies = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
                currencies.add(new IdNameDTO(UUID.fromString(id), name));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return currencies;
    }

    public void clearAll() {
        db.delete(TABLE_NAME, null, null);
    }

    public static class Currency {
        private UUID id;
        private String name;
        private String symbol;

        public Currency(UUID id, String name, String symbol) {
            this.id = id;
            this.name = name;
            this.symbol = symbol;
        }

        public UUID getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getSymbol() {
            return symbol;
        }
    }

}
