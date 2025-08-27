package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PriceListEntity implements BaseColumns {

    public static final String TABLE_NAME = "price_lists";
    public static final String COLUMN_CURRENCY_ID = "currency_id";
    public static final String COLUMN_MIN_QTY = "min_qty";
    public static final String COLUMN_MAX_QTY = "max_qty";
    public static final String COLUMN_MIN_AMOUNT = "min_amount";
    public static final String COLUMN_MAX_AMOUNT = "max_amount";
    public static final String COLUMN_PRODUCT_ID = "product_id";
    public static final String COLUMN_PRICE = "price";

    private SQLiteDatabase db;

    public PriceListEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_CURRENCY_ID + " TEXT NOT NULL, " +
                COLUMN_MIN_QTY + " REAL, " +
                COLUMN_MAX_QTY + " REAL, " +
                COLUMN_MIN_AMOUNT + " REAL, " +
                COLUMN_MAX_AMOUNT + " REAL, " +
                COLUMN_PRODUCT_ID + " TEXT NOT NULL, " +
                COLUMN_PRICE + " REAL NOT NULL, " +
                "FOREIGN KEY (" + COLUMN_CURRENCY_ID + ") REFERENCES " + CurrencyEntity.TABLE_NAME + "(" + CurrencyEntity._ID + "), " +
                "FOREIGN KEY (" + COLUMN_PRODUCT_ID + ") REFERENCES " + ProductEntity.TABLE_NAME + "(" + ProductEntity._ID + ")" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void truncateTable() {
        String sql = "DELETE FROM " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertPriceList(String id, String currencyId, Double minQty, Double maxQty,
                                Double minAmount, Double maxAmount, String productId, Double price) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_CURRENCY_ID, currencyId);
        values.put(COLUMN_MIN_QTY, minQty);
        values.put(COLUMN_MAX_QTY, maxQty);
        values.put(COLUMN_MIN_AMOUNT, minAmount);
        values.put(COLUMN_MAX_AMOUNT, maxAmount);
        values.put(COLUMN_PRODUCT_ID, productId);
        values.put(COLUMN_PRICE, price);
        db.insert(TABLE_NAME, null, values);
    }

    public List<Price> getAllPrices() {
        List<Price> prices = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_NAME;
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String currencyId = cursor.getString(cursor.getColumnIndex(COLUMN_CURRENCY_ID));
                Double minQty = cursor.getDouble(cursor.getColumnIndex(COLUMN_MIN_QTY));
                Double maxQty = cursor.getDouble(cursor.getColumnIndex(COLUMN_MAX_QTY));
                Double minAmount = cursor.getDouble(cursor.getColumnIndex(COLUMN_MIN_AMOUNT));
                Double maxAmount = cursor.getDouble(cursor.getColumnIndex(COLUMN_MAX_AMOUNT));
                String productId = cursor.getString(cursor.getColumnIndex(COLUMN_PRODUCT_ID));
                Double price = cursor.getDouble(cursor.getColumnIndex(COLUMN_PRICE));
                prices.add(new Price(id, currencyId, minQty, maxQty, minAmount, maxAmount, productId, price));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return prices;
    }

    public Double getProductPrice(String productId, String currencyId, Double quantity) {
        String sql = "SELECT " + COLUMN_PRICE + " FROM " + TABLE_NAME +
                " WHERE " + COLUMN_PRODUCT_ID + " = ? AND " +
                COLUMN_CURRENCY_ID + " = ? AND " +
                "((" + COLUMN_MIN_QTY + " IS NULL OR " + COLUMN_MIN_QTY + " <= ?) AND " +
                "(" + COLUMN_MAX_QTY + " IS NULL OR " + COLUMN_MAX_QTY + " >= ?))";
        Cursor cursor = db.rawQuery(sql, new String[]{productId, currencyId, quantity.toString(), quantity.toString()});
        Double price = null;
        if (cursor.moveToFirst()) {
            price = cursor.getDouble(cursor.getColumnIndex(COLUMN_PRICE));
        }
        cursor.close();
        return price;
    }


    public static class Price {
        private String id;
        private String currencyId;
        private Double minQty;
        private Double maxQty;
        private Double minAmount;
        private Double maxAmount;
        private String productId;
        private Double price;

        public Price(String id, String currencyId, Double minQty, Double maxQty, Double minAmount, Double maxAmount, String productId, Double price) {
            this.id = id;
            this.currencyId = currencyId;
            this.minQty = minQty;
            this.maxQty = maxQty;
            this.minAmount = minAmount;
            this.maxAmount = maxAmount;
            this.productId = productId;
            this.price = price;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getCurrencyId() {
            return currencyId;
        }

        public void setCurrencyId(String currencyId) {
            this.currencyId = currencyId;
        }

        public Double getMinQty() {
            return minQty;
        }

        public void setMinQty(Double minQty) {
            this.minQty = minQty;
        }

        public Double getMaxQty() {
            return maxQty;
        }

        public void setMaxQty(Double maxQty) {
            this.maxQty = maxQty;
        }

        public Double getMinAmount() {
            return minAmount;
        }

        public void setMinAmount(Double minAmount) {
            this.minAmount = minAmount;
        }

        public Double getMaxAmount() {
            return maxAmount;
        }

        public void setMaxAmount(Double maxAmount) {
            this.maxAmount = maxAmount;
        }

        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public Double getPrice() {
            return price;
        }

        public void setPrice(Double price) {
            this.price = price;
        }

        // Getters and setters can be added here
    }

}