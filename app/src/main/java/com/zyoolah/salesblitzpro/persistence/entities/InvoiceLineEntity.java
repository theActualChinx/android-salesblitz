package com.zyoolah.salesblitzpro.persistence.entities;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

import com.zyoolah.salesblitzpro.services.StockMovementService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class InvoiceLineEntity implements BaseColumns {

    public static final String TABLE_NAME = "invoice_lines";
    public static final String COLUMN_INVOICE_ID = "invoice_id";
    public static final String COLUMN_PRODUCT_ID = "product_id";
    public static final String COLUMN_QUANTITY = "quantity";
    public static final String COLUMN_UNIT_PRICE = "unit_price";
    public static final String COLUMN_LINE_PRICE = "line_price";
    public static final String COLUMN_SYNCED = "synced";
    public static final String COLUMN_SYNCED_TIME = "synced_time";

    private SQLiteDatabase db;

    public InvoiceLineEntity(SQLiteDatabase db) {
        this.db = db;
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                _ID + " TEXT PRIMARY KEY, " +
                COLUMN_INVOICE_ID + " TEXT NOT NULL, " +
                COLUMN_PRODUCT_ID + " TEXT NOT NULL, " +
                COLUMN_QUANTITY + " REAL NOT NULL, " +
                COLUMN_UNIT_PRICE + " REAL NOT NULL, " +
                COLUMN_LINE_PRICE + " REAL NOT NULL, " +
                COLUMN_SYNCED + " INTEGER DEFAULT 0, " +
                COLUMN_SYNCED_TIME + " INTEGER, " +
                "FOREIGN KEY (" + COLUMN_INVOICE_ID + ") REFERENCES " +
                InvoiceEntity.TABLE_NAME + "(" + _ID + "), " +
                "FOREIGN KEY (" + COLUMN_PRODUCT_ID + ") REFERENCES " +
                ProductEntity.TABLE_NAME + "(" + _ID + ")" +
                ");";
        db.execSQL(sql);
    }

    public void dropTable() {
        String sql = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(sql);
    }

    public void insertInvoiceLine(String id, String invoiceId, String productId,
                                Double quantity, Double unitPrice, Double linePrice) {
        ContentValues values = new ContentValues();
        values.put(_ID, id);
        values.put(COLUMN_INVOICE_ID, invoiceId);
        values.put(COLUMN_PRODUCT_ID, productId);
        values.put(COLUMN_QUANTITY, quantity);
        values.put(COLUMN_UNIT_PRICE, unitPrice);
        values.put(COLUMN_LINE_PRICE, linePrice);
        values.put(COLUMN_SYNCED, 0); // Default to unsynced
        db.insert(TABLE_NAME, null, values);
    }

    public List<InvoiceLine> getInvoiceLinesByInvoice(String invoiceId) {
        String sql = "SELECT il." + _ID + ", " +
                "il." + COLUMN_INVOICE_ID + ", " +
                "il." + COLUMN_PRODUCT_ID + ", " +
                "il." + COLUMN_QUANTITY + ", " +
                "il." + COLUMN_UNIT_PRICE + ", " +
                "il." + COLUMN_LINE_PRICE + ", " +
                "p." + ProductEntity.COLUMN_CODE + " AS product_code, " +
                "p." + ProductEntity.COLUMN_NAME + " AS product_name " +
                "FROM " + TABLE_NAME + " il " +
                "JOIN " + ProductEntity.TABLE_NAME + " p ON il." + COLUMN_PRODUCT_ID + " = p." + _ID + " " +
                "WHERE il." + COLUMN_INVOICE_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{invoiceId});
        List<InvoiceLine> invoiceLines = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String productId = cursor.getString(cursor.getColumnIndex(COLUMN_PRODUCT_ID));
                Double quantity = cursor.getDouble(cursor.getColumnIndex(COLUMN_QUANTITY));
                Double unitPrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_UNIT_PRICE));
                Double linePrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_LINE_PRICE));

                // Get referenced entity information
                String productCode = cursor.getString(cursor.getColumnIndex("product_code"));
                String productName = cursor.getString(cursor.getColumnIndex("product_name"));

                // Create simplified product object with minimal information
                ProductEntity.Product product = new ProductEntity.Product(UUID.fromString(productId), productCode, productName, null);

                invoiceLines.add(new InvoiceLine(id, invoiceId, product, quantity, unitPrice, linePrice));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoiceLines;
    }

    public void deleteByInvoice(String invoice) {
        System.out.println("Invoice number is : " + invoice);
        db.delete(TABLE_NAME, COLUMN_INVOICE_ID + " = ?", new String[]{invoice.toString()});
    }

    public void deleteById(String id) {
        db.delete(TABLE_NAME, _ID + " = ?", new String[]{id.toString()});
    }

    public InvoiceLine getById(String invoiceLineId) {
        String sql = "SELECT il." + _ID + ", " +
                "il." + COLUMN_INVOICE_ID + ", " +
                "il." + COLUMN_PRODUCT_ID + ", " +
                "il." + COLUMN_QUANTITY + ", " +
                "il." + COLUMN_UNIT_PRICE + ", " +
                "il." + COLUMN_LINE_PRICE + ", " +
                "p." + ProductEntity.COLUMN_CODE + " AS product_code, " +
                "p." + ProductEntity.COLUMN_NAME + " AS product_name " +
                "FROM " + TABLE_NAME + " il " +
                "JOIN " + ProductEntity.TABLE_NAME + " p ON il." + COLUMN_PRODUCT_ID + " = p." + _ID + " " +
                "WHERE il." + _ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{invoiceLineId});
        InvoiceLine invoiceLine = null;
        if (cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndex(_ID));
            String invoiceId = cursor.getString(cursor.getColumnIndex(COLUMN_INVOICE_ID));
            String productId = cursor.getString(cursor.getColumnIndex(COLUMN_PRODUCT_ID));
            Double quantity = cursor.getDouble(cursor.getColumnIndex(COLUMN_QUANTITY));
            Double unitPrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_UNIT_PRICE));
            Double linePrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_LINE_PRICE));

            // Get referenced entity information
            String productCode = cursor.getString(cursor.getColumnIndex("product_code"));
            String productName = cursor.getString(cursor.getColumnIndex("product_name"));

            // Create simplified product object with minimal information
            ProductEntity.Product product = new ProductEntity.Product(UUID.fromString(productId), productCode, productName, null);

            invoiceLine = new InvoiceLine(id, invoiceId, product, quantity, unitPrice, linePrice);
        }
        cursor.close();
        return invoiceLine;
    }

    /**
     * Get all unsynced invoice lines
     * @return List of unsynced invoice lines
     */
    public List<InvoiceLine> getUnsyncedInvoiceLines() {
        String sql = "SELECT il." + _ID + ", " +
                "il." + COLUMN_INVOICE_ID + ", " +
                "il." + COLUMN_PRODUCT_ID + ", " +
                "il." + COLUMN_QUANTITY + ", " +
                "il." + COLUMN_UNIT_PRICE + ", " +
                "il." + COLUMN_LINE_PRICE + ", " +
                "p." + ProductEntity.COLUMN_CODE + " AS product_code, " +
                "p." + ProductEntity.COLUMN_NAME + " AS product_name " +
                "FROM " + TABLE_NAME + " il " +
                "JOIN " + ProductEntity.TABLE_NAME + " p ON il." + COLUMN_PRODUCT_ID + " = p." + _ID + " " +
                "JOIN " + InvoiceEntity.TABLE_NAME + " i ON il." + COLUMN_INVOICE_ID + " = i." + _ID + " ";

        Cursor cursor = db.rawQuery(sql, null);
        List<InvoiceLine> invoiceLines = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String invoiceId = cursor.getString(cursor.getColumnIndex(COLUMN_INVOICE_ID));
                String productId = cursor.getString(cursor.getColumnIndex(COLUMN_PRODUCT_ID));
                Double quantity = cursor.getDouble(cursor.getColumnIndex(COLUMN_QUANTITY));
                Double unitPrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_UNIT_PRICE));
                Double linePrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_LINE_PRICE));

                // Get referenced entity information
                String productCode = cursor.getString(cursor.getColumnIndex("product_code"));
                String productName = cursor.getString(cursor.getColumnIndex("product_name"));

                // Create simplified product object with minimal information
                ProductEntity.Product product = new ProductEntity.Product(UUID.fromString(productId), productCode, productName, null);

                invoiceLines.add(new InvoiceLine(id, invoiceId, product, quantity, unitPrice, linePrice));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoiceLines;
    }

    /**
     * Mark an invoice line as synced
     * @param id The ID of the invoice line to mark as synced
     * @return true if the update was successful, false otherwise
     */
    public boolean markAsSynced(String id) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_SYNCED, 1);
        values.put(COLUMN_SYNCED_TIME, System.currentTimeMillis());

        int rowsAffected = db.update(
            TABLE_NAME,
            values,
            _ID + " = ?",
            new String[]{id}
        );

        return rowsAffected > 0;
    }

    public int getCountUnsyncedInvoiceLines() {
        String sql = "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE " + COLUMN_SYNCED + " = 0";
        Cursor cursor = db.rawQuery(sql, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public List<InvoiceLine> getAllInvoiceLines() {
        String sql = "SELECT il." + _ID + ", " +
                "il." + COLUMN_INVOICE_ID + ", " +
                "il." + COLUMN_PRODUCT_ID + ", " +
                "il." + COLUMN_QUANTITY + ", " +
                "il." + COLUMN_UNIT_PRICE + ", " +
                "il." + COLUMN_LINE_PRICE + ", " +
                "p." + ProductEntity.COLUMN_CODE + " AS product_code, " +
                "p." + ProductEntity.COLUMN_NAME + " AS product_name, " +
                "p." + ProductEntity.COLUMN_DESCRIPTION + " AS product_description " +
                "FROM " + TABLE_NAME + " il " +
                "JOIN " + ProductEntity.TABLE_NAME + " p ON il." + COLUMN_PRODUCT_ID + " = p." + _ID;

        Cursor cursor = db.rawQuery(sql, null);
        List<InvoiceLine> invoiceLines = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String invoiceId = cursor.getString(cursor.getColumnIndex(COLUMN_INVOICE_ID));
                String productId = cursor.getString(cursor.getColumnIndex(COLUMN_PRODUCT_ID));
                Double quantity = cursor.getDouble(cursor.getColumnIndex(COLUMN_QUANTITY));
                Double unitPrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_UNIT_PRICE));
                Double linePrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_LINE_PRICE));

                // Get referenced entity information
                String productCode = cursor.getString(cursor.getColumnIndex("product_code"));
                String productName = cursor.getString(cursor.getColumnIndex("product_name"));
                String productDescription = cursor.getString(cursor.getColumnIndex("product_description"));

                // Create simplified product object with minimal information
                ProductEntity.Product product = new ProductEntity.Product(UUID.fromString(productId), productCode, productName, productDescription);

                invoiceLines.add(new InvoiceLine(id, invoiceId, product, quantity, unitPrice, linePrice));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoiceLines;
    }

    public List<InvoiceLine> getInvoiceLinesByBlitz(String blitz, UUID product) {
        String sql = "SELECT il." + _ID + ", " +
                "il." + COLUMN_INVOICE_ID + ", " +
                "il." + COLUMN_PRODUCT_ID + ", " +
                "il." + COLUMN_QUANTITY + ", " +
                "il." + COLUMN_UNIT_PRICE + ", " +
                "il." + COLUMN_LINE_PRICE + ", " +
                "p." + ProductEntity.COLUMN_CODE + " AS product_code, " +
                "p." + ProductEntity.COLUMN_NAME + " AS product_name, " +
                "p." + ProductEntity.COLUMN_DESCRIPTION + " AS product_description " +
                "FROM " + TABLE_NAME + " il " +
                "JOIN " + ProductEntity.TABLE_NAME + " p ON il." + COLUMN_PRODUCT_ID + " = p." + _ID + " " +
                "JOIN " + InvoiceEntity.TABLE_NAME + " i ON il." + COLUMN_INVOICE_ID + " = i." + _ID + " " +
                "WHERE i." + InvoiceEntity.COLUMN_BLITZ_ID + " = ? AND il." + COLUMN_PRODUCT_ID + (product != null ? " = ?" : "");

        Cursor cursor;
        if (product != null) {
            cursor = db.rawQuery(sql, new String[]{blitz, product.toString()});
        } else {
            cursor = db.rawQuery(sql, new String[]{blitz});
        }

        List<InvoiceLine> invoiceLines = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String invoiceId = cursor.getString(cursor.getColumnIndex(COLUMN_INVOICE_ID));
                String productId = cursor.getString(cursor.getColumnIndex(COLUMN_PRODUCT_ID));
                Double quantity = cursor.getDouble(cursor.getColumnIndex(COLUMN_QUANTITY));
                Double unitPrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_UNIT_PRICE));
                Double linePrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_LINE_PRICE));

                // Get referenced entity information
                String productCode = cursor.getString(cursor.getColumnIndex("product_code"));
                String productName = cursor.getString(cursor.getColumnIndex("product_name"));
                String productDescription = cursor.getString(cursor.getColumnIndex("product_description"));

                // Create simplified product object with minimal information
                ProductEntity.Product prod = new ProductEntity.Product(UUID.fromString(productId), productCode, productName, productDescription);
                invoiceLines.add(new InvoiceLine(id, invoiceId, prod, quantity, unitPrice, linePrice));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoiceLines;
    }

    public List<InvoiceLine> getInvoiceLinesByBlitz(String blitz) {
        String sql = "SELECT il." + _ID + ", " +
                "il." + COLUMN_INVOICE_ID + ", " +
                "il." + COLUMN_PRODUCT_ID + ", " +
                "il." + COLUMN_QUANTITY + ", " +
                "il." + COLUMN_UNIT_PRICE + ", " +
                "il." + COLUMN_LINE_PRICE + ", " +
                "p." + ProductEntity.COLUMN_CODE + " AS product_code, " +
                "p." + ProductEntity.COLUMN_NAME + " AS product_name, " +
                "p." + ProductEntity.COLUMN_DESCRIPTION + " AS product_description " +
                "FROM " + TABLE_NAME + " il " +
                "JOIN " + ProductEntity.TABLE_NAME + " p ON il." + COLUMN_PRODUCT_ID + " = p." + _ID + " " +
                "JOIN " + InvoiceEntity.TABLE_NAME + " i ON il." + COLUMN_INVOICE_ID + " = i." + _ID + " " +
                "WHERE i." + InvoiceEntity.COLUMN_BLITZ_ID + " = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{blitz});

        List<InvoiceLine> invoiceLines = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndex(_ID));
                String invoiceId = cursor.getString(cursor.getColumnIndex(COLUMN_INVOICE_ID));
                String productId = cursor.getString(cursor.getColumnIndex(COLUMN_PRODUCT_ID));
                Double quantity = cursor.getDouble(cursor.getColumnIndex(COLUMN_QUANTITY));
                Double unitPrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_UNIT_PRICE));
                Double linePrice = cursor.getDouble(cursor.getColumnIndex(COLUMN_LINE_PRICE));

                // Get referenced entity information
                String productCode = cursor.getString(cursor.getColumnIndex("product_code"));
                String productName = cursor.getString(cursor.getColumnIndex("product_name"));
                String productDescription = cursor.getString(cursor.getColumnIndex("product_description"));

                // Create simplified product object with minimal information
                ProductEntity.Product prod = new ProductEntity.Product(UUID.fromString(productId), productCode, productName, productDescription);
                invoiceLines.add(new InvoiceLine(id, invoiceId, prod, quantity, unitPrice, linePrice));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoiceLines;
    }

    public void clearAll() {
        db.delete(TABLE_NAME, COLUMN_SYNCED + " = ?", new String[]{"1"});
    }

    public static class InvoiceLine {
        private String id;
        private String invoiceId;
        private ProductEntity.Product product;
        private Double quantity;
        private Double unitPrice;
        private Double linePrice;

        public InvoiceLine(String id, String invoiceId, ProductEntity.Product product,
                        Double quantity, Double unitPrice, Double linePrice) {
            this.id = id;
            this.invoiceId = invoiceId;
            this.product = product;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.linePrice = linePrice;
        }

        public String getId() {
            return id;
        }

        public String getInvoiceId() {
            return invoiceId;
        }

        public ProductEntity.Product getProduct() {
            return product;
        }

        public Double getQuantity() {
            return quantity;
        }

        public Double getUnitPrice() {
            return unitPrice;
        }

        public Double getLinePrice() {
            return linePrice;
        }
    }
}
