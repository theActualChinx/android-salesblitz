package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import com.zyoolah.salesblitzpro.persistence.dtos.CashbookDTO;

import java.util.List;

public class CashbookEntity implements BaseColumns {

    public static final String TABLE_NAME = "cashbook";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_PAYMENT_METHOD = "payment_method";
    public static final String COLUMN_CURRENCY = "currency";

    private SQLiteDatabase db;

    public CashbookEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        db.execSQL("CREATE TABLE " + TABLE_NAME + " (" +
            _ID + " TEXT PRIMARY KEY, " +
            COLUMN_NAME + " TEXT NOT NULL, " +
            COLUMN_PAYMENT_METHOD + " INTEGER NOT NULL, " +
            COLUMN_CURRENCY + " INTEGER NOT NULL, " +
            "FOREIGN KEY(" + COLUMN_PAYMENT_METHOD + ") REFERENCES " +
            PaymentMethodEntity.TABLE_NAME + "(" + PaymentMethodEntity._ID + "), " +
            "FOREIGN KEY(" + COLUMN_CURRENCY + ") REFERENCES " +
            CurrencyEntity.TABLE_NAME + "(" + CurrencyEntity._ID + "))"
        );
    }

    public void dropTable() {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
    }

    public void deleteCashbooks() {
        db.execSQL("DELETE FROM " + TABLE_NAME, new Object[]{});
    }

    public String insertCashbook(String id, String name, String currency, String paymentMethod) {
        ContentValues cv = new ContentValues();
        cv.put(_ID, id);
        cv.put(COLUMN_NAME, name);
        cv.put(COLUMN_CURRENCY, currency);
        cv.put(COLUMN_PAYMENT_METHOD, paymentMethod);
        long result = db.insert(TABLE_NAME, null, cv);
        return result == -1 ? "Error inserting cashbook" : null;
    }

    public CashbookDTO getCashbook(String id) {
        String query = "SELECT " +
            "cb." + _ID + ", " +
            "cb." + COLUMN_NAME + ", " +
            "pm." + PaymentMethodEntity._ID + " AS payment_method_id, " +
            "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
            "cur." + CurrencyEntity._ID + " AS currency_id, " +
            "cur." + CurrencyEntity.COLUMN_NAME + " AS currency_name, " +
            "cur." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol " +
            "FROM " + TABLE_NAME + " cb " +
            "INNER JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + COLUMN_PAYMENT_METHOD + " = pm." + PaymentMethodEntity._ID + " " +
            "INNER JOIN " + CurrencyEntity.TABLE_NAME + " cur ON cb." + COLUMN_CURRENCY + " = cur." + CurrencyEntity._ID + " " +
            "WHERE cb." + _ID + " = ?";

        String[] args = new String[]{id};
        Cursor cursor = db.rawQuery(query, args);
        if (cursor.moveToFirst()) {
            CashbookDTO cashbook = new CashbookDTO(
                cursor.getString(cursor.getColumnIndexOrThrow(_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow("payment_method_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("payment_method_name")),
                cursor.getString(cursor.getColumnIndexOrThrow("currency_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("currency_name")),
                cursor.getString(cursor.getColumnIndexOrThrow("currency_symbol"))
            );
            cursor.close();
            return cashbook;
        } else {
            cursor.close();
            return null;
        }
    }

    public List<CashbookDTO> getCashbooks() {
        String query = "SELECT " +
            "cb." + _ID + ", " +
            "cb." + COLUMN_NAME + ", " +
            "pm." + PaymentMethodEntity._ID + " AS payment_method_id, " +
            "pm." + PaymentMethodEntity.COLUMN_NAME + " AS payment_method_name, " +
            "cur." + CurrencyEntity._ID + " AS currency_id, " +
            "cur." + CurrencyEntity.COLUMN_NAME + " AS currency_name, " +
            "cur." + CurrencyEntity.COLUMN_SYMBOL + " AS currency_symbol " +
            "FROM " + TABLE_NAME + " cb " +
            "INNER JOIN " + PaymentMethodEntity.TABLE_NAME + " pm ON cb." + COLUMN_PAYMENT_METHOD + " = pm." + PaymentMethodEntity._ID + " " +
            "INNER JOIN " + CurrencyEntity.TABLE_NAME + " cur ON cb." + COLUMN_CURRENCY + " = cur." + CurrencyEntity._ID;
        Cursor cursor = db.rawQuery(query, null);
        List<CashbookDTO> cashbooks = new java.util.ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                CashbookDTO cashbook = new CashbookDTO(
                    cursor.getString(cursor.getColumnIndexOrThrow(_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow("payment_method_id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("payment_method_name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("currency_id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("currency_name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("currency_symbol"))
                );
                cashbooks.add(cashbook);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return cashbooks;
    }

}
