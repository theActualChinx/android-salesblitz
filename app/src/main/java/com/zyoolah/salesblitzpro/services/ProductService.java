package com.zyoolah.salesblitzpro.services;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.zyoolah.salesblitzpro.persistence.entities.PriceListEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ProductEntity;

import java.util.List;

public class ProductService {

    private Context ctx;

    public ProductService(Context ctx) {
        this.ctx = ctx;
    }

    public double getProductPrice(String productId, String currencyId, double quantity) {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            System.out.println(productId + ", " + currencyId + ", " + quantity);
            Double result = new PriceListEntity(db).getProductPrice(productId, currencyId, quantity);
            return result != null ? result : 0d;
        } catch (Exception exc) {
            exc.printStackTrace();
            return 0d;
        }
    }

    public List<String> getProductCategories() {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            return new ProductEntity(db).getProductCategories();
        } catch (Exception exc) {
            exc.printStackTrace();
            return List.of();
        }
    }

}
