package com.zyoolah.salesblitzpro.services;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CashbookEntity;
import com.zyoolah.salesblitzpro.persistence.entities.PaymentEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CompanyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CurrencyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerCategoryEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.persistence.entities.PaymentMethodEntity;
import com.zyoolah.salesblitzpro.persistence.entities.PriceListEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ProductEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ReceiptDetailEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ReturnableEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ReturnableMovementEntity;
import com.zyoolah.salesblitzpro.persistence.entities.SellerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.SettingsEntity;
import com.zyoolah.salesblitzpro.persistence.entities.StockMovementEntity;
import com.zyoolah.salesblitzpro.persistence.entities.WarehouseEntity;

public class DBService extends SQLiteOpenHelper {

    public DBService(Context ctx) {
        super(ctx, "salesblitzpro.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        new CompanyEntity(sqLiteDatabase).createTable();
        new SellerEntity(sqLiteDatabase).createTable();
        new WarehouseEntity(sqLiteDatabase).createTable();
        new BlitzEntity(sqLiteDatabase).createTable();
        new CurrencyEntity(sqLiteDatabase).createTable();
        new StockMovementEntity(sqLiteDatabase).createTable();
        new CustomerEntity(sqLiteDatabase).createTable();
        new PaymentMethodEntity(sqLiteDatabase).createTable();
        new CustomerCategoryEntity(sqLiteDatabase).createTable();
        new CustomerVisitEntity(sqLiteDatabase).createTable();
        new InvoiceEntity(sqLiteDatabase).createTable();
        new InvoiceLineEntity(sqLiteDatabase).createTable();
        new ProductEntity(sqLiteDatabase).createTable();
        new ReceiptDetailEntity(sqLiteDatabase).createTable();
        new PaymentEntity(sqLiteDatabase).createTable();
        new ReturnableEntity(sqLiteDatabase).createTable();
        new ReturnableMovementEntity(sqLiteDatabase).createTable();
        new PriceListEntity(sqLiteDatabase).createTable();
        new SettingsEntity(sqLiteDatabase).createTable();
        new CashbookEntity(sqLiteDatabase).createTable();
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        new CompanyEntity(sqLiteDatabase).dropTable();
        new SellerEntity(sqLiteDatabase).dropTable();
        new WarehouseEntity(sqLiteDatabase).dropTable();
        new BlitzEntity(sqLiteDatabase).dropTable();
        new CurrencyEntity(sqLiteDatabase).dropTable();
        new StockMovementEntity(sqLiteDatabase).dropTable();
        new CustomerEntity(sqLiteDatabase).dropTable();
        new PaymentMethodEntity(sqLiteDatabase).dropTable();
        new CustomerCategoryEntity(sqLiteDatabase).dropTable();
        new CustomerVisitEntity(sqLiteDatabase).dropTable();
        new InvoiceEntity(sqLiteDatabase).dropTable();
        new InvoiceLineEntity(sqLiteDatabase).dropTable();
        new ProductEntity(sqLiteDatabase).dropTable();
        new ReceiptDetailEntity(sqLiteDatabase).dropTable();
        new PaymentEntity(sqLiteDatabase).dropTable();
        new ReturnableEntity(sqLiteDatabase).dropTable();
        new ReturnableMovementEntity(sqLiteDatabase).dropTable();
        new PriceListEntity(sqLiteDatabase).dropTable();
        new SettingsEntity(sqLiteDatabase).dropTable();
        new CashbookEntity(sqLiteDatabase).dropTable();
        onCreate(sqLiteDatabase);

    }
}
