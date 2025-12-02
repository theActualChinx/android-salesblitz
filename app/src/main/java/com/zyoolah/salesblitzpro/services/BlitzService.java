package com.zyoolah.salesblitzpro.services;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.zyoolah.salesblitzpro.persistence.dtos.CompanyDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.SellerDTO;
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CashbookEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CompanyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CurrencyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerCategoryEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.PaymentMethodEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ProductEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ReturnableEntity;
import com.zyoolah.salesblitzpro.persistence.entities.SellerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.StockMovementEntity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;

public class BlitzService {

    private final Context ctx;

    public BlitzService(Context ctx) {
        this.ctx = ctx;
    }

    public String startBlitz(String route) {
        try (SQLiteDatabase db = new DBService(this.ctx).getWritableDatabase()) {
            CompanyDTO companyDTO = new CompanyEntity(db).getCompany();
            if (companyDTO == null) {
                return "Company not found";
            }
            SellerDTO seller = new SellerEntity(db).getSeller();
            if (seller == null) {
                return "Seller not found";
            }
            Map<String, String> params = Map.of(
                    "deviceId", GeneralService.DEVICE_ID,
                    "company", companyDTO.getId().toString(),
                    "seller", seller.getId().toString(),
                    "route", route
            );
            String returned = new HttpService().postRequestFuture("startBlitz", params).get();
            JSONObject obj = new JSONObject(returned);
            if (obj.getBoolean("response")) {
                JSONObject data = obj.getJSONObject("data");
                new BlitzEntity(db).insertBlitz(
                        data.getString("id"),
                        data.getString("channel"),
                        data.getString("route"));

                JSONArray customers = data.getJSONArray("customers");
                for (int i = 0; i < customers.length(); i++) {
                    JSONObject customer = customers.getJSONObject(i);
                    CustomerEntity cust = new CustomerEntity(db);
                    cust.insertCustomer(
                            customer.getString("id"),
                            data.getString("id"),
                            customer.getString("name"),
                            customer.getString("customerCategory"),
                            customer.getString("phoneNumber"),
                            customer.getString("geoLocation"),
                            (customer.getLong("creTime")),
                            customer.getDouble("credit"),
                            customer.getDouble("balance")
                    );
                    cust.markAsSynced(customer.getString("id"));
                }

                JSONArray currencies = data.getJSONArray("currencies");
                for (int i = 0; i < currencies.length(); i++) {
                    JSONObject currency = currencies.getJSONObject(i);
                    new CurrencyEntity(db).insertCurrency(
                            currency.getString("id"),
                            currency.getString("name"),
                            currency.getString("symbol")
                    );
                }

                JSONArray customerCategories = data.getJSONArray("customerCategories");
                for (int i = 0; i < customerCategories.length(); i++) {
                    JSONObject category = customerCategories.getJSONObject(i);
                    new CustomerCategoryEntity(db).insertCustomerCategory(
                            category.getString("id"),
                            category.getString("value")
                    );
                }

                JSONArray paymentMethods = data.getJSONArray("paymentMethods");
                for (int i = 0; i < paymentMethods.length(); i++) {
                    JSONObject paymentMethod = paymentMethods.getJSONObject(i);
                    new PaymentMethodEntity(db).insertPaymentMethod(
                            paymentMethod.getString("id"),
                            paymentMethod.getString("value")
                    );
                }

                JSONArray products = data.getJSONArray("products");
                for (int i = 0; i < products.length(); i++) {
                    JSONObject product = products.getJSONObject(i);
                    new ProductEntity(db).insertProduct(
                        product.getString("id"),
                        product.getString("code"),
                        product.getString("name"),
                        product.getString("description"),
                        product.getString("warehouse")
                    );
                    new StockMovementEntity(db).insertStockMovement(
                        UUID.randomUUID().toString(),
                        data.getString("id"),
                        true,
                        null,
                        product.getDouble("quantity"),
                        product.getString("id")
                    );
                }

                JSONArray returnables = data.getJSONArray("returnables");
                for (int i = 0; i < returnables.length(); i++) {
                    JSONObject returnable = returnables.getJSONObject(i);
                    new ReturnableEntity(db).insertReturnable(
                            returnable.getString("id"),
                            returnable.getString("value"),
                            returnable.getString("name")
                    );
                }

                JSONArray cashbooks = data.getJSONArray("cashbooks");
                for (int i = 0; i < cashbooks.length(); i++) {
                    JSONObject cashbook = cashbooks.getJSONObject(i);
                    new CashbookEntity(db).insertCashbook(
                            cashbook.getString("id"),
                            cashbook.getString("name"),
                            cashbook.getString("currency"),
                            cashbook.getString("paymentMethod")
                    );
                }

                return "true";
            }
            return "Error starting blitz: " + obj.getString("message");
        } catch (Exception exc) {
            exc.printStackTrace();
            return "Error starting blitz: " + exc.getMessage();
        }
    }

}
