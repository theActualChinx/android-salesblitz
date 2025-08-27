package com.zyoolah.salesblitzpro.services;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;

import com.zyoolah.salesblitzpro.persistence.dtos.CompanyDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;

import org.json.JSONArray;
import org.json.JSONObject;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GeneralService {

    public static String DEVICE_ID;
    Context context;

    public GeneralService(Context ctx) {
        this.context = ctx;
        DEVICE_ID = generateUniqueId();
    }

    public String generateUniqueId() {
        StringBuilder deviceIdentifiers = new StringBuilder();
        try {
            // Android ID - changes on factory reset but stable otherwise
            String androidId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
            deviceIdentifiers.append(androidId != null ? androidId : "unknown");

            deviceIdentifiers.append(Build.BOARD);
            deviceIdentifiers.append(Build.BRAND);
            deviceIdentifiers.append(Build.DEVICE);
            deviceIdentifiers.append(Build.HARDWARE);
            deviceIdentifiers.append(Build.MANUFACTURER);
            deviceIdentifiers.append(Build.MODEL);
            deviceIdentifiers.append(Build.PRODUCT);
            deviceIdentifiers.append(Build.SERIAL);

            // Create a hash of the combined identifiers
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(deviceIdentifiers.toString().getBytes());

            // Convert byte array to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch(Exception exc) {
            return null;
        }
    }

    public List<IdNameDTO> getChannels() {
        try {
            List<IdNameDTO> items = new ArrayList<>();
            CompanyDTO company = new CompanyService(context).getCompany();
            String response = new HttpService().getRequestFuture("channels", Map.of("id", company.getId())).get();
            JSONObject obj = new JSONObject(response);
            if (obj.getBoolean("response")) {
                JSONArray arr = obj.getJSONArray("data");
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject channel = arr.getJSONObject(i);
                    UUID id = UUID.fromString(channel.getString("id"));
                    String name = channel.getString("value");
                    items.add(new IdNameDTO(id, name));
                }
                return items;
            } else {
                throw new Exception("Error fetching channels: " + obj.getString("message"));
            }
        } catch (Exception exc) {
            return new ArrayList<>();
        }
    }

    public List<IdNameDTO> getRoutes(UUID channel) {
        try {
            List<IdNameDTO> items = new ArrayList<>();
            CompanyDTO company = new CompanyService(context).getCompany();
            String response = new HttpService().getRequestFuture("routes", Map.of("channel", channel.toString(), "id", company.getId())).get();
            JSONObject obj = new JSONObject(response);
            if (obj.getBoolean("response")) {
                JSONArray arr = obj.getJSONArray("data");
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject route = arr.getJSONObject(i);
                    UUID id = UUID.fromString(route.getString("id"));
                    String name = route.getString("value");
                    items.add(new IdNameDTO(id, name));
                }
                return items;
            } else {
                throw new Exception("Error fetching routes: " + obj.getString("message"));
            }
        } catch (Exception exc) {
            return new ArrayList<>();
        }
    }

}
