package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProductEntity implements BaseColumns {

    public static final String TABLE_NAME = "products";
    public static final String COLUMN_CODE = "code";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_WAREHOUSE = "warehouse";

    private SQLiteDatabase db;

    public ProductEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_CODE + " TEXT NOT NULL, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_DESCRIPTION + " TEXT," +
                COLUMN_WAREHOUSE + " TEXT" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertProduct(String id, String code, String name, String description, String warehouse) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_CODE, code);
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_WAREHOUSE, warehouse);
        db.insert(TABLE_NAME, null, values);
    }

    public List<IdNameDTO> getAllProducts() {
        String sql = "SELECT " + _ID + ", " + COLUMN_NAME + " FROM " + TABLE_NAME + " ORDER BY " + COLUMN_NAME + " ASC";
        Cursor cursor = db.rawQuery(sql, null);
        List<IdNameDTO> products = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
                products.add(new IdNameDTO(UUID.fromString(id), name));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return products;
    }

    public List<Product> getAllProductItems() {
        String sql = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COLUMN_NAME + " ASC";
        Cursor cursor = db.rawQuery(sql, null);
        List<Product> products = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String code = cursor.getString(cursor.getColumnIndex(COLUMN_CODE));
                String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
                String description = cursor.getString(cursor.getColumnIndex(COLUMN_DESCRIPTION));
                products.add(new Product(UUID.fromString(id), code, name, description));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return products;
    }


    public IdNameDTO getProductById(String productId) {
        String sql = "SELECT " + _ID + ", " + COLUMN_NAME + " FROM " + TABLE_NAME + " WHERE " + _ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{productId});
        IdNameDTO product = null;
        if (cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndex(_ID));
            String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
            product = new IdNameDTO(UUID.fromString(id), name);
        }
        cursor.close();
        return product;
    }

    public Product getProductItemById(String productId) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + _ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{productId.toString()});
        Product product = null;
        if (cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndex(_ID));
            String code = cursor.getString(cursor.getColumnIndex(COLUMN_CODE));
            String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
            String description = cursor.getString(cursor.getColumnIndex(COLUMN_DESCRIPTION));
            product = new Product(UUID.fromString(id), code, name, description);
        }
        cursor.close();
        return product;
    }

    public List<String> getProductCategories() {
        String sql = "SELECT DISTINCT " + COLUMN_DESCRIPTION + " FROM " + TABLE_NAME + " ORDER BY " + COLUMN_NAME + " ASC";
        Cursor cursor = db.rawQuery(sql, null);
        List<String> categories = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                String category = cursor.getString(cursor.getColumnIndex(COLUMN_DESCRIPTION));
                categories.add(category);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return categories;
    }

    public List<Product> getProductsByCategory(String category) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + COLUMN_DESCRIPTION + " = ? ORDER BY " + COLUMN_NAME + " ASC";
        Cursor cursor = db.rawQuery(sql, new String[]{category});
        List<Product> products = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String code = cursor.getString(cursor.getColumnIndex(COLUMN_CODE));
                String name = cursor.getString(cursor.getColumnIndex(COLUMN_NAME));
                String description = cursor.getString(cursor.getColumnIndex(COLUMN_DESCRIPTION));
                products.add(new Product(UUID.fromString(id), code, name, description));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return products;
    }

    public void clearAll() {
        db.delete(TABLE_NAME, null, null);
    }

    public static class Product {
        private UUID id;
        private String code;
        private String name;
        private String description;

        public Product(UUID id, String code, String name, String description) {
            this.id = id;
            this.code = code;
            this.name = name;
            this.description = description;
        }

        // Getters and setters
        public UUID getId() {
            return id;
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

    }

}

