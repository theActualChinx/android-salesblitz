package com.zyoolah.salesblitzpro.services;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.PaymentEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CompanyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.persistence.entities.PriceListEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ReceiptDetailEntity;
import com.zyoolah.salesblitzpro.persistence.entities.SellerEntity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

public class SyncService {

    private final Context ctx;
    private String company;
    private String seller;
    private String blitz;
    private String route;

    Executor executor = Executors.newFixedThreadPool(5);

    public SyncService(Context ctx) {
        this.ctx = ctx;
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            this.seller = new SellerEntity(db).getSeller().getId();
            this.company = new CompanyEntity(db).getCompany().getId();
            this.blitz = new BlitzEntity(db).getCurrentBlitz().getId();
        } catch (Exception ignored) {
            this.company = null;
            this.seller = null;
        }
    }

    public void syncAll() {
        if (company == null || seller == null) {
            Log.e("SyncingTask", "Cannot sync. Company or seller not initialized.");
            new SyncCompletionNotifier().notifySyncCompleted(false);
            return;
        }
        List<String> tasks = List.of(
            "priceLists",
            "receiptDetails",
            "customers",
            "customerVisits",
            "invoices",
            "invoiceLines",
            "cashbook",
            "transfers"
        );

        AtomicBoolean hasFailure = new AtomicBoolean(false);

        // Keep track of submitted futures
        List<CompletableFuture<Void>> futures = tasks.stream().map(task -> CompletableFuture.runAsync(() -> runTask(task), executor)
                    .thenRun(() -> System.out.println("✅ Finished: " + task))
                    .exceptionally(ex -> {
                        Log.e("SyncingTask", "❌ Failed: " + task, ex);
                        hasFailure.set(true);
                        return null;
                    }))
            .collect(Collectors.toList());

        // Track progress
        CompletableFuture<Void> allDone = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        allDone.thenRun(() -> {
            System.out.println("🎉 All tasks completed!");
            new SyncCompletionNotifier().notifySyncCompleted(!hasFailure.get());
        });
    }

    private void runTask(String task) {
        try {
            switch (task) {
                case "priceLists" -> syncPrices().run();
                case "receiptDetails" -> syncReceiptDetails().run();
                case "customers" -> syncCustomers().run();

                case "customerVisits" -> syncCustomerVisits().run();
                case "invoices" -> syncInvoices().run();
                case "invoiceLines" -> syncInvoiceLines().run();
                case "cashbook" -> syncCashbook().run();
                case "transfers" -> syncTransfers().run();
                default -> System.out.println("Unknown task: " + task);
            }
        } catch (Exception e) {
            Log.e("SyncingTask", "Task execution failed: " + task, e);
            throw new RuntimeException("Task failed: " + task, e);
        }
    }

    private Runnable syncPrices() {
        Log.i("SyncingTask", "▶ Syncing price lists...");
        return () -> {
            try {
                String response = new HttpService().getRequestFuture("priceLists", Map.of("company", company, "sellerId", seller)).get();
                try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
                    JSONObject object = new JSONObject(response);
                    if (object.getBoolean("response")) {
                        PriceListEntity pl = new PriceListEntity(db);
                        pl.truncateTable();
                        JSONArray array = object.getJSONArray("data");
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject priceList = array.getJSONObject(i);
                            pl.insertPriceList(
                                    UUID.randomUUID().toString(),
                                    priceList.getString("currency"),
                                    priceList.optDouble("minQuantity", 0),
                                    priceList.optDouble("maxQuantity", 0),
                                    priceList.optDouble("minAmount", 0),
                                    priceList.optDouble("maxAmount", 0),
                                    priceList.getString("product"),
                                    priceList.getDouble("amountWithSurtaxTax")
                            );
                        }
                    }
                } catch (Exception e) {
                    Log.e("SyncingTask", "Error syncing price lists", e);
                    throw new RuntimeException("Failed to sync price lists", e);
                }
            } catch (Exception exc) {
                Log.e("SyncingTask", "Error fetching price lists", exc);
                throw new RuntimeException("Failed to fetch price lists", exc);
            }
        };
    }

    private Runnable syncReceiptDetails() {
        Log.i("SyncingTask", "▶ Syncing receipt details...");
        return () -> {
            try {
                String response = new HttpService().getRequestFuture("receiptDetails", Map.of("company", company)).get();
                try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
                    JSONObject object = new JSONObject(response);
                    if (object.getBoolean("response")) {
                        ReceiptDetailEntity detail = new ReceiptDetailEntity(db);
                        detail.deleteAll();
                        JSONArray array = object.getJSONArray("data");
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            detail.insertReceiptDetail(obj.getString("type"), obj.getString("text"));
                        }
                    }
                } catch (Exception e) {
                    Log.e("SyncingTask", "Error syncing receipt details", e);
                    throw new RuntimeException("Failed to sync receipt details", e);
                }
            } catch (Exception exc) {
                Log.e("SyncingTask", "Error fetching receipt details", exc);
                throw new RuntimeException("Failed to fetch receipt details", exc);
            }
        };
    }

    /**
     * Sync unsynced customer data to the server
     */
    private Runnable syncCustomers() {
        Log.i("SyncingTask", "▶ Syncing customers...");
        return () -> {
            try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
                CustomerEntity customerEntity = new CustomerEntity(db);

                // Get all unsynced customers
                List<CustomerEntity.Customer> unsyncedCustomers = customerEntity.fetchUnsynced();

                if (!unsyncedCustomers.isEmpty()) {
                    Log.i("SyncingTask", "Found " + unsyncedCustomers.size() + " unsynced customers");

                    List<Map<String, String>> customerList = new ArrayList<>();
                    for (CustomerEntity.Customer customer : unsyncedCustomers) {
                        Map<String, String> customersMap = new HashMap<>();
                        customersMap.put("id", customer.getId());
                        customersMap.put("name", customer.getName());
                        customersMap.put("geolocation", customer.getGeoLocation());
                        customersMap.put("phoneNumber", customer.getPhoneNumber());
                        customersMap.put("type", customer.getType().getId().toString());
                        customerList.add(customersMap);
                    }

                    Map<String, String> params = new HashMap<>();
                    params.put("company", company);
                    params.put("seller", seller);
                    params.put("blitz", blitz);
                    params.put("data", new JSONArray(customerList).toString());

                    // Make the API call
                    String response = new HttpService().postRequestFuture("syncCustomers", params).get();
                    JSONObject responseObj = new JSONObject(response);

                    if (responseObj.getBoolean("response")) {
                        // Update synced status for successfully synced customers
                        JSONArray syncedIds = responseObj.getJSONArray("data");
                        for (int i = 0; i < syncedIds.length(); i++) {
                            String customerId = syncedIds.getString(i);
                            customerEntity.markAsSynced(customerId);
                            Log.i("SyncingTask", "Marked customer " + customerId + " as synced");
                        }
                    }
                } else {
                    Log.i("SyncingTask", "No unsynced customers found");
                }
            } catch (Exception e) {
                Log.e("SyncingTask", "Error syncing customers", e);
                throw new RuntimeException("Failed to sync customers", e);
            }
        };
    }

    /**
     * Sync unsynced customer visit data to the server
     */
    private Runnable syncCustomerVisits() {
        Log.i("SyncingTask", "▶ Syncing customer visits...");
        return () -> {
            try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
                CustomerVisitEntity visitEntity = new CustomerVisitEntity(db);

                // Get all unsynced customer visits
                List<CustomerVisitEntity.CustomerVisit> unsyncedVisits = visitEntity.getVisitsForSync();

                if (!unsyncedVisits.isEmpty()) {
                    Log.i("SyncingTask", "Found " + unsyncedVisits.size() + " unsynced customer visits");

                    // Create JSON array to hold visit data
                    JSONArray visitsArray = new JSONArray();
                    for (CustomerVisitEntity.CustomerVisit visit : unsyncedVisits) {
                        // Create a map for each visit
                        Map<String, Object> visitMap = new HashMap<>();
                        visitMap.put("id", visit.getId());
                        visitMap.put("customer", visit.getCustomer().getId());
                        visitMap.put("startTime", visit.getStartTime());
                        visitMap.put("endTime", visit.getEndTime() != null ? visit.getEndTime() : null);
                        visitMap.put("minutes", visit.getMinutes() != null ? visit.getMinutes() : 0);
                        visitMap.put("invoices", visit.getInvoices() != null ? visit.getInvoices() : 0);
                        visitMap.put("invoiceAmount", visit.getInvoiceAmount() != null ? visit.getInvoiceAmount() : 0);

                        // Add visit map to JSON array
                        visitsArray.put(new JSONObject(visitMap));
                    }

                    // Prepare request parameters
                    Map<String, String> params = new HashMap<>();
                    params.put("company", company);
                    params.put("seller", seller);
                    params.put("blitz", blitz);
                    params.put("data", visitsArray.toString());

                    // Make the API call
                    String response = new HttpService().postRequestFuture("syncVisits", params).get();
                    JSONObject responseObj = new JSONObject(response);

                    if (responseObj.getBoolean("response")) {
                        // Update synced status for successfully synced visits
                        JSONArray syncedIds = responseObj.getJSONArray("data");
                        for (int i = 0; i < syncedIds.length(); i++) {
                            String visitId = syncedIds.getString(i);
                            visitEntity.markAsSynced(visitId);
                            Log.i("SyncingTask", "Marked visit " + visitId + " as synced");
                        }
                    }
                } else {
                    Log.i("SyncingTask", "No unsynced customer visits found");
                }
            } catch (Exception e) {
                Log.e("SyncingTask", "Error syncing customer visits", e);
                throw new RuntimeException("Failed to sync customer visits", e);
            }
        };
    }

    /**
     * Sync unsynced invoice data to the server
     */
    private Runnable syncInvoices() {
        Log.i("SyncingTask", "▶ Syncing invoices...");
        return () -> {
            try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
                InvoiceEntity invoiceEntity = new InvoiceEntity(db);

                // Get all unsynced invoices
                List<InvoiceEntity.Invoice> unsyncedInvoices = invoiceEntity.getInvoicesForSync();

                if (!unsyncedInvoices.isEmpty()) {
                    Log.i("SyncingTask", "Found " + unsyncedInvoices.size() + " unsynced invoices");

                    // Create JSON array to hold invoice data
                    JSONArray invoicesArray = new JSONArray();
                    for (InvoiceEntity.Invoice invoice : unsyncedInvoices) {
                        // Create a map for each invoice
                        Map<String, Object> invoiceMap = new HashMap<>();
                        invoiceMap.put("id", invoice.getId());
                        invoiceMap.put("visit", invoice.getVisitId());
                        invoiceMap.put("currency", invoice.getCurrency().getId());
                        invoiceMap.put("printed", invoice.getPrinted() != null ? invoice.getPrinted() : false);
                        invoiceMap.put("total", invoice.getTotal());
                        invoiceMap.put("completed", invoice.getCompleted());
                        invoiceMap.put("cancelled", invoice.getCancelled());

                        // Add invoice map to JSON array
                        invoicesArray.put(new JSONObject(invoiceMap));
                    }

                    // Prepare request parameters
                    Map<String, String> params = new HashMap<>();
                    params.put("company", company);
                    params.put("seller", seller);
                    params.put("blitz", blitz);
                    params.put("data", invoicesArray.toString());

                    Log.i("SyncingTask", "Syncing invoices with params: " + params.toString());

                    // Make the API call
                    String response = new HttpService().postRequestFuture("syncInvoices", params).get();
                    JSONObject responseObj = new JSONObject(response);

                    if (responseObj.getBoolean("response")) {
                        // Update synced status for successfully synced invoices
                        JSONArray syncedIds = responseObj.getJSONArray("data");
                        for (int i = 0; i < syncedIds.length(); i++) {
                            String invoiceId = syncedIds.getString(i);
                            invoiceEntity.markAsSynced(invoiceId);
                            Log.i("SyncingTask", "Marked invoice " + invoiceId + " as synced");
                        }
                    }
                } else {
                    Log.i("SyncingTask", "No unsynced invoices found");
                }
            } catch (Exception e) {
                Log.e("SyncingTask", "Error syncing invoices", e);
                throw new RuntimeException("Failed to sync invoices", e);
            }
        };
    }

    /**
     * Sync unsynced invoice line data to the server
     */
    private Runnable syncInvoiceLines() {
        Log.i("SyncingTask", "▶ Syncing invoice lines...");
        return () -> {
            try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
                InvoiceLineEntity lineEntity = new InvoiceLineEntity(db);

                // Get all unsynced invoice lines
                List<InvoiceLineEntity.InvoiceLine> unsyncedLines = lineEntity.getUnsyncedInvoiceLines();

                if (!unsyncedLines.isEmpty()) {
                    Log.i("SyncingTask", "Found " + unsyncedLines.size() + " unsynced invoice lines");

                    // Create JSON array with invoice line data
                    JSONArray linesArray = new JSONArray();
                    for (InvoiceLineEntity.InvoiceLine line : unsyncedLines) {
                        JSONObject lineJson = new JSONObject();
                        lineJson.put("id", line.getId());
                        lineJson.put("invoice", line.getInvoiceId());
                        lineJson.put("product", line.getProduct().getId());
                        lineJson.put("quantity", line.getQuantity());
                        lineJson.put("unitPrice", line.getUnitPrice());
                        lineJson.put("linePrice", line.getLinePrice());

                        linesArray.put(lineJson);
                    }

                    // Send data to server
                    Map<String, String> requestData = new HashMap<>();
                    requestData.put("company", company);
                    requestData.put("seller", seller);
                    requestData.put("data", linesArray.toString());

                    // Make the API call
                    String response = new HttpService().postRequestFuture("syncInvoiceLines", requestData).get();
                    JSONObject responseObj = new JSONObject(response);

                    if (responseObj.getBoolean("response")) {
                        // Update synced status for successfully synced invoice lines
                        JSONArray syncedIds = responseObj.getJSONArray("data");
                        for (int i = 0; i < syncedIds.length(); i++) {
                            String lineId = syncedIds.getString(i);
                            lineEntity.markAsSynced(lineId);
                            Log.i("SyncingTask", "Marked invoice line " + lineId + " as synced");
                        }
                    }
                } else {
                    Log.i("SyncingTask", "No unsynced invoice lines found");
                }
            } catch (Exception e) {
                Log.e("SyncingTask", "Error syncing invoice lines", e);
                throw new RuntimeException("Failed to sync invoice lines", e);
            }
        };
    }

    /**
     * Sync unsynced cashbook entry data to the server
     */
    private Runnable syncCashbook() {
        Log.i("SyncingTask", "▶ Syncing cashbook entries...");
        return () -> {
            try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
                PaymentEntity paymentEntity = new PaymentEntity(db);

                // Get all unsynced cashbook entries
                List<com.zyoolah.salesblitzpro.persistence.dtos.PaymentDTO> unsyncedEntries = paymentEntity.getUnsyncedPayments();

                if (!unsyncedEntries.isEmpty()) {
                    Log.i("SyncingTask", "Found " + unsyncedEntries.size() + " unsynced cashbook entries");

                    // Create JSON array with cashbook entry data
                    JSONArray entriesArray = new JSONArray();
                    for (com.zyoolah.salesblitzpro.persistence.dtos.PaymentDTO entry : unsyncedEntries) {
                        JSONObject entryJson = new JSONObject();
                        entryJson.put("id", entry.getId());
                        if (entry.getInvoiceId() != null) {
                            entryJson.put("invoice", entry.getInvoiceId());
                        }
                        entryJson.put("cashbook", entry.getCashbookId());
                        entryJson.put("amount", entry.getAmount());
                        if (entry.getPercentageOfInvoice() != null) {
                            entryJson.put("percentageOfInvoice", entry.getPercentageOfInvoice());
                        }

                        entriesArray.put(entryJson);
                    }

                    // Send data to server
                    Map<String, String> requestData = new HashMap<>();
                    requestData.put("company", company);
                    requestData.put("seller", seller);
                    requestData.put("blitz", blitz);
                    requestData.put("data", entriesArray.toString());

                    // Make the API call
                    String response = new HttpService().postRequestFuture("syncCashbook", requestData).get();
                    JSONObject responseObj = new JSONObject(response);

                    if (responseObj.getBoolean("response")) {
                        // Update synced status for successfully synced cashbook entries
                        JSONArray syncedIds = responseObj.getJSONArray("data");
                        for (int i = 0; i < syncedIds.length(); i++) {
                            String entryId = syncedIds.getString(i);
                            paymentEntity.markAsSynced(entryId);
                            Log.i("SyncingTask", "Marked cashbook entry " + entryId + " as synced");
                        }
                    }
                } else {
                    Log.i("SyncingTask", "No unsynced cashbook entries found");
                }
            } catch (Exception e) {
                Log.e("SyncingTask", "Error syncing cashbook entries", e);
                throw new RuntimeException("Failed to sync cashbook entries", e);
            }
        };
    }

    private Runnable syncTransfers() {
        Log.i("SyncingTask", "▶ Fetching transfers...");
        return () -> {
            try {
                String response = new HttpService().postRequestFuture("transfersToSync", Map.of("company", company, "seller", seller)).get();
                try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
                    List<UUID> syncedTransfers = new ArrayList<>();
                    JSONObject object = new JSONObject(response);
                    if (object.getBoolean("response")) {
                        JSONArray array = object.getJSONArray("data");
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject transfer = array.getJSONObject(i);
                            syncedTransfers.add(UUID.fromString(transfer.getString("id")));
                            JSONArray items = transfer.getJSONArray("products");
                            for (int j = 0; j < items.length(); j++) {
                                JSONObject item = items.getJSONObject(j);
                                new StockMovementService(ctx).insertStockMovement(UUID.randomUUID().toString(), new BlitzEntity(db).getCurrentBlitz().getId(), false, null, item.getDouble("quantity"), item.getString("id"));
                            }
                        }
                        if (!syncedTransfers.isEmpty()) {
                            HashMap<String, String> itemMap = new HashMap<>();
                            itemMap.put("company", company);
                            itemMap.put("seller", seller);
                            itemMap.put("data", new JSONArray(syncedTransfers).toString());
                            new HttpService().postRequestAsync("syncedTransfers", itemMap, null);
                        }
                    }
                } catch (Exception ex) {
                    Log.e("SyncingTask", "Error processing transfers", ex);
                    throw new RuntimeException("Failed to process transfers", ex);
                }
            } catch (Exception exc) {
                Log.e("SyncingTask", "Error fetching transfers", exc);
                throw new RuntimeException("Failed to fetch transfers", exc);
            }
        };
    }

}
