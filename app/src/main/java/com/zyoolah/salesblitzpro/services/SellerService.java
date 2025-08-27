package com.zyoolah.salesblitzpro.services;

import android.app.Activity;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.widget.Toast;

import com.zyoolah.salesblitzpro.persistence.dtos.CompanyDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.SellerDTO;
import com.zyoolah.salesblitzpro.persistence.entities.CompanyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.SellerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.WarehouseEntity;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SellerService {

    private Context context;

    public SellerService(Context context) {
        this.context = context;
    }

    public boolean checkExists() {
        try (SQLiteDatabase db = new DBService(context).getReadableDatabase()) {
            return new SellerEntity(db).getSeller() != null;
        } catch (Exception exc) {
            return false;
        }
    }

    public List<IdNameDTO> getAllSellers() {
        try (SQLiteDatabase db = new DBService(context).getReadableDatabase()) {
            CompanyDTO company = new CompanyEntity(db).getCompany();
            String response = new HttpService().getRequestFuture("sellers", Map.of("id", company.getId())).get();
            JSONObject json = new JSONObject(response);
            if (json.getBoolean("response")) {
                List<IdNameDTO> sellers = new ArrayList<>();
                for (int i = 0; i < json.getJSONArray("data").length(); i++) {
                    JSONObject obj = json.getJSONArray("data").getJSONObject(i);
                    String id = obj.getString("id");
                    String name = obj.getString("value");
                    sellers.add(new IdNameDTO(UUID.fromString(id), name));
                }
                return sellers;
            } else {
                showToast(json.getString("message"));
                return List.of();
            }
        } catch (Exception exc) {
            showToast("Error fetching sellers: " + exc.getMessage());
            return List.of();
        }
    }

    public boolean linkToSeller(UUID seller) {
        try (SQLiteDatabase db = new DBService(context).getWritableDatabase()) {
            CompanyDTO company = new CompanyEntity(db).getCompany();
            if (company != null) {
                SellerEntity sellerEntity = new SellerEntity(db);
                if (sellerEntity.getSeller() != null) {
                    showToast("You have already linked to a seller.");
                    return false; // Seller already exists
                }
                String response = new HttpService().postRequestFuture("syncSeller", Map.of("id", company.getId(), "value", seller.toString())).get();
                try {
                    JSONObject json = new JSONObject(response);
                    if (json.getBoolean("response")) {
                        JSONObject obj = json.getJSONObject("data");

                        String id = obj.getString("id");
                        String name = obj.getString("name");
                        String phoneNumber = obj.getString("phoneNumber");
                        String customerCode = obj.getString("customerCode");
                        String balance = obj.getString("balance");
                        String creditLimit = obj.getString("creditLimit");
                        String linkedCode = obj.getString("linkCode");

                        sellerEntity.insertSeller(id, name, phoneNumber, customerCode, Double.parseDouble(balance), Double.parseDouble(creditLimit), linkedCode);

                        for (int i = 0; i < obj.getJSONArray("warehouses").length(); i++) {
                            JSONObject warehouseObj = obj.getJSONArray("warehouses").getJSONObject(i);
                            String warehouseId = warehouseObj.getString("id");
                            String warehouseName = warehouseObj.getString("value");
                            new WarehouseEntity(db).insertWarehouse(warehouseId, warehouseName);
                        }

                        showToast("Seller linked successfully.");
                        return true;
                    } else {
                        // Handle error response
                        try {
                            showToast(json.getString("message"));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                } catch (Exception exc) {
                    exc.printStackTrace();
                    showToast("Error parsing response: " + exc.getMessage());
                }
            }
            return false;
        } catch (Exception exc) {
            exc.printStackTrace();
            return false;
        }
    }

    public boolean updateSeller(double balance, double creditLimit) {
        try (SQLiteDatabase db = new DBService(context).getWritableDatabase()) {
            SellerEntity sellerEntity = new SellerEntity(db);
            if (sellerEntity.getSeller() != null) {
                sellerEntity.updateSeller(sellerEntity.getSeller().getId(), balance, creditLimit);
                return true;
            } else {
                showToast("No seller linked.");
                return false;
            }
        } catch (Exception exc) {
            showToast("Error updating seller: " + exc.getMessage());
            return false;
        }
    }

    public SellerDTO getSeller() {
        try (SQLiteDatabase db = new DBService(context).getReadableDatabase()) {
            SellerEntity sellerEntity = new SellerEntity(db);
            return sellerEntity.getSeller();
        } catch (Exception exc) {
            showToast("Error fetching seller: " + exc.getMessage());
            return null;
        }
    }

    public List<IdNameDTO> getWarehouses() {
        try (SQLiteDatabase db = new DBService(context).getReadableDatabase()) {
            return new WarehouseEntity(db).getAllWarehouses();
        } catch (Exception exc) {
            showToast("Error fetching warehouses: " + exc.getMessage());
            return List.of();
        }
    }

    private void showToast(String message) {
        ((Activity) context).runOnUiThread(() -> Toast.makeText(context, message, Toast.LENGTH_LONG).show());
    }

}
