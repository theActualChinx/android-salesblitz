package com.zyoolah.salesblitzpro.services;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.widget.Toast;

import com.zyoolah.salesblitzpro.persistence.dtos.CompanyDTO;
import com.zyoolah.salesblitzpro.persistence.entities.CompanyEntity;

import org.json.JSONObject;

import java.util.Map;

public class CompanyService {

    HttpService http;
    CompanyEntity companyEntity;
    SQLiteDatabase db;
    Handler handler;
    Context context;

    public CompanyService(Context ctx) {
        this.context = ctx;
        this.http = new HttpService();
        this.db = new DBService(ctx).getWritableDatabase();
        this.companyEntity = new CompanyEntity(db);
        this.handler = new Handler(ctx.getMainLooper());
    }

    public boolean companyExists() {
        return this.companyEntity.getCompany() != null;
    }

    public CompanyDTO getCompany() {
        return this.companyEntity.getCompany();
    }

    public boolean authorizeCompany(int code, String deviceId) {
        String url = "company";
        try {
            if (this.companyExists()) {
                this.showToast("You have already authorized a company.");
                return false;
            }
            String response = this.http.postRequestFuture(url, Map.of("code", String.valueOf(code), "deviceId", deviceId)).get();
            JSONObject jsonResponse = new JSONObject(response);
            if (jsonResponse.getBoolean("response")) {
                try {
                    JSONObject companyData = jsonResponse.getJSONObject("data");
                    String id = companyData.getString("id");
                    String name = companyData.getString("name");
                    String logo = companyData.getString("logo");

                    this.companyEntity.insertCompany(id, name, logo);

                    this.showToast("Company authorized successfully.");
                    return true;
                } catch (Exception e) {
                    this.showToast("Error : " + e.getMessage());
                    return false;
                }
            } else {
                this.handler.post(() -> {
                    try {
                        Toast.makeText(context, jsonResponse.getString("message"), Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(context, "We could not communicate with the server at this time.", Toast.LENGTH_LONG).show();
                    }
                });
                return false;
            }
        } catch (Exception e){
            this.showToast("Error : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public void showToast(String message) {
        this.handler.post(() -> Toast.makeText(context, message, Toast.LENGTH_LONG).show());
    }

}
