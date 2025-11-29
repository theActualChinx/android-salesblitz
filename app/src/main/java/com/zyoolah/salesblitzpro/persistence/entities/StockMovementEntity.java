package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StockMovementEntity implements BaseColumns {

    public static final String TABLE_NAME = "stock_movements";
    public static final String COLUMN_BLITZ_ID = "blitz_id";
    public static final String COLUMN_OPENING_STOCK = "opening_stock";
    public static final String COLUMN_INVOICE_LINE_ID = "invoice_line_id";
    public static final String COLUMN_QUANTITY = "quantity";
    public static final String COLUMN_PRODUCT_ID = "product_id";

    private SQLiteDatabase db;

    public StockMovementEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_BLITZ_ID + " TEXT NOT NULL, " +
                COLUMN_OPENING_STOCK + " INTEGER, " +
                COLUMN_INVOICE_LINE_ID + " TEXT, " +
                COLUMN_QUANTITY + " REAL NOT NULL, " +
                COLUMN_PRODUCT_ID + " TEXT, " +
                "FOREIGN KEY (" + COLUMN_BLITZ_ID + ") REFERENCES " +
                BlitzEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_INVOICE_LINE_ID + ") REFERENCES " +
                InvoiceLineEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_PRODUCT_ID + ") REFERENCES " +
                ProductEntity.TABLE_NAME + "(" + _ID + ")" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertStockMovement(String id, String blitzId, Boolean openingStock,
                                  String invoiceLineId, Double quantity, String productId) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_BLITZ_ID, blitzId);
        values.put(COLUMN_OPENING_STOCK, openingStock != null ? (openingStock ? 1 : 0) : null);
        values.put(COLUMN_INVOICE_LINE_ID, invoiceLineId);
        values.put(COLUMN_QUANTITY, quantity);
        values.put(COLUMN_PRODUCT_ID, productId);
        db.insert(TABLE_NAME, null, values);
    }

    public List<StockMovement> getStockMovementsByBlitz(String blitzId) {
        String sql = "SELECT sm." + _ID + ", " +
                "sm." + COLUMN_BLITZ_ID + ", " +
                "sm." + COLUMN_OPENING_STOCK + ", " +
                "sm." + COLUMN_INVOICE_LINE_ID + ", " +
                "sm." + COLUMN_QUANTITY + ", " +
                "sm." + COLUMN_PRODUCT_ID + ", " +
                "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                "p." + ProductEntity.COLUMN_CODE + " AS product_code, " +
                "p." + ProductEntity.COLUMN_NAME + " AS product_name " +
                "FROM " + TABLE_NAME + " sm " +
                "JOIN " + BlitzEntity.TABLE_NAME + " b ON sm." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                "LEFT JOIN " + ProductEntity.TABLE_NAME + " p ON sm." + COLUMN_PRODUCT_ID + " = p." + _ID + " " +
                "WHERE sm." + COLUMN_BLITZ_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{blitzId});
        List<StockMovement> stockMovements = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                Boolean openingStock = cursor.isNull(cursor.getColumnIndex(COLUMN_OPENING_STOCK)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_OPENING_STOCK)) == 1;
                String invoiceLineId = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICE_LINE_ID)) ?
                        null : cursor.getString(cursor.getColumnIndex(COLUMN_INVOICE_LINE_ID));
                Double quantity = cursor.getDouble(cursor.getColumnIndex(COLUMN_QUANTITY));

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));

                // Get product information if available
                ProductEntity.Product product = null;
                if (!cursor.isNull(cursor.getColumnIndex(COLUMN_PRODUCT_ID))) {
                    String productId = cursor.getString(cursor.getColumnIndex(COLUMN_PRODUCT_ID));
                    String productCode = cursor.getString(cursor.getColumnIndex("product_code"));
                    String productName = cursor.getString(cursor.getColumnIndex("product_name"));
                    product = new ProductEntity.Product(
                            UUID.fromString(productId), productCode, productName, null);
                }

                // Create simplified blitz object with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        blitzId, blitzChannel, null, null, null,
                        null, null, null, null, null);

                stockMovements.add(new StockMovement(id, blitz, openingStock,
                                                 invoiceLineId != null ? invoiceLineId : null,
                                                 quantity, product));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return stockMovements;
    }

    public double getStockLeftByProduct(String productId, String blitzId) {
        String sql = "SELECT SUM(sm." + COLUMN_QUANTITY + ") AS total_quantity " +
                     "FROM " + TABLE_NAME + " sm " +
                     "WHERE sm." + COLUMN_PRODUCT_ID + " = ? AND sm." + COLUMN_BLITZ_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{productId, blitzId});
        double totalQuantity = 0.0;

        if (cursor.moveToFirst()) {
            totalQuantity = cursor.getDouble(cursor.getColumnIndex("total_quantity"));
        }
        cursor.close();

        return totalQuantity;
    }

    public void deleteStockMovement(String id) {
        db.delete(TABLE_NAME, _ID + " = ?", new String[]{id.toString()});
    }

    public List<StockMovement> getStockMvtsByProduct(String productId) {
        String sql = "SELECT sm." + _ID + ", " +
                     "sm." + COLUMN_BLITZ_ID + ", " +
                     "sm." + COLUMN_OPENING_STOCK + ", " +
                     "sm." + COLUMN_INVOICE_LINE_ID + ", " +
                     "sm." + COLUMN_QUANTITY + ", " +
                     "sm." + COLUMN_PRODUCT_ID + ", " +
                     "b." + BlitzEntity.COLUMN_CHANNEL + " AS blitz_channel, " +
                     "p." + ProductEntity.COLUMN_CODE + " AS product_code, " +
                     "p." + ProductEntity.COLUMN_NAME + " AS product_name " +
                     "FROM " + TABLE_NAME + " sm " +
                     "JOIN " + BlitzEntity.TABLE_NAME + " b ON sm." + COLUMN_BLITZ_ID + " = b." + _ID + " " +
                     "LEFT JOIN " + ProductEntity.TABLE_NAME + " p ON sm." + COLUMN_PRODUCT_ID + " = p." + _ID + " " +
                     "WHERE sm." + COLUMN_PRODUCT_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{productId});
        List<StockMovement> stockMovements = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                Boolean openingStock = cursor.isNull(cursor.getColumnIndex(COLUMN_OPENING_STOCK)) ?
                        null : cursor.getInt(cursor.getColumnIndex(COLUMN_OPENING_STOCK)) == 1;
                String invoiceLineId = cursor.isNull(cursor.getColumnIndex(COLUMN_INVOICE_LINE_ID)) ?
                        null : cursor.getString(cursor.getColumnIndex(COLUMN_INVOICE_LINE_ID));
                Double quantity = cursor.getDouble(cursor.getColumnIndex(COLUMN_QUANTITY));

                // Get referenced entity information
                String blitzChannel = cursor.getString(cursor.getColumnIndex("blitz_channel"));

                // Get product information if available
                ProductEntity.Product product = null;
                if (!cursor.isNull(cursor.getColumnIndex(COLUMN_PRODUCT_ID))) {
                    String productCode = cursor.getString(cursor.getColumnIndex("product_code"));
                    String productName = cursor.getString(cursor.getColumnIndex("product_name"));
                    product = new ProductEntity.Product(
                            UUID.fromString(productId), productCode, productName, null);
                }

                // Create simplified blitz object with minimal information
                BlitzEntity.Blitz blitz = new BlitzEntity.Blitz(
                        cursor.getString(cursor.getColumnIndex(COLUMN_BLITZ_ID)), blitzChannel, null, null, null,
                        null, null, null, null, null);

                stockMovements.add(new StockMovement(id, blitz, openingStock,
                                                 invoiceLineId != null ? invoiceLineId : null,
                                                 quantity, product));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return stockMovements;
    }

    public double getStockMovementsByProduct(String id) {
        String sql = "SELECT SUM(" + COLUMN_QUANTITY + ") AS total_quantity " +
                     "FROM " + TABLE_NAME + " WHERE " + COLUMN_PRODUCT_ID + " = ? AND NOT " + COLUMN_OPENING_STOCK + " = 1";
        Cursor cursor = db.rawQuery(sql, new String[]{id.toString()});
        double totalQuantity = 0.0;

        if (cursor.moveToFirst()) {
            totalQuantity = cursor.getDouble(cursor.getColumnIndex("total_quantity"));
        }
        cursor.close();

        return totalQuantity;
    }

    public void clearAll() {
        db.delete(TABLE_NAME, null, null);
    }

    public static class StockMovement {
        private String id;
        private BlitzEntity.Blitz blitz;
        private Boolean openingStock;
        private String invoiceLineId;
        private Double quantity;
        private ProductEntity.Product product; // Not stored directly but resolved via invoiceLine

        public StockMovement(String id, BlitzEntity.Blitz blitz, Boolean openingStock,
                          String invoiceLineId, Double quantity, ProductEntity.Product product) {
            this.id = id;
            this.blitz = blitz;
            this.openingStock = openingStock;
            this.invoiceLineId = invoiceLineId;
            this.quantity = quantity;
            this.product = product;
        }

        public String getId() {
            return id;
        }

        public BlitzEntity.Blitz getBlitz() {
            return blitz;
        }

        public Boolean getOpeningStock() {
            return openingStock;
        }

        public String getInvoiceLineId() {
            return invoiceLineId;
        }

        public Double getQuantity() {
            return quantity;
        }

        public ProductEntity.Product getProduct() {
            return product;
        }
    }
}
