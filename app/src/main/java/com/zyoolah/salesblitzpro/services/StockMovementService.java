package com.zyoolah.salesblitzpro.services;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.StockMovementEntity;

public class StockMovementService {

    private final Context ctx;

    public StockMovementService(Context ctx) {
        this.ctx = ctx;
    }

    public double getStockLeft(String productId) {
        try (DBService dbService = new DBService(ctx)) {
            try (SQLiteDatabase db = dbService.getReadableDatabase()) {
                return new StockMovementEntity(db).getStockLeftByProduct(productId, new BlitzEntity(db).getCurrentBlitz().getId());
            }
        } catch (Exception exc) {
            exc.printStackTrace();
            return 0d;
        }
    }

    public void insertStockMovement(String id, String blitzId, Boolean openingStock, String invoiceLineId, Double quantity, String product) {
        try (DBService dbService = new DBService(ctx)) {
            try (SQLiteDatabase db = dbService.getWritableDatabase()) {
                new StockMovementEntity(db).insertStockMovement(id, blitzId, openingStock, invoiceLineId, quantity, product);
            }
        } catch (Exception exc) {
            exc.printStackTrace();
        }
    }

    public void removeStockMovement(String id) {
        try (DBService dbService = new DBService(ctx)) {
            try (SQLiteDatabase db = dbService.getWritableDatabase()) {
                new StockMovementEntity(db).deleteStockMovement(id);
            }
        } catch (Exception exc) {
            exc.printStackTrace();
        }
    }

}
