package com.zyoolah.salesblitzpro.activities;

import android.app.AlertDialog;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.adapters.StockCountAdapter;
import com.zyoolah.salesblitzpro.models.StockCountItem;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.SellerDTO;
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ProductEntity;
import com.zyoolah.salesblitzpro.persistence.entities.SellerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.WarehouseEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.HttpService;
import com.zyoolah.salesblitzpro.services.StockMovementService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class StockCountActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private StockCountAdapter adapter;
    private List<StockCountItem> stockItems;
    private SwipeRefreshLayout swipeRefresh;
    private LinearLayout btnSaveCount;
    private ProgressBar pgBar;
    private Spinner spinner;

    private UUID warehouse;
    private String stockCountCode;

    Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        handler = new Handler(getMainLooper());
        // Show password dialog first
        showPasswordDialog();
    }

    private void initializeActivity() {
        setContentView(R.layout.activity_stock_count);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        // Set up the header
        TopHeaderLayout header = findViewById(R.id.top_header);
        header.configure(true, "Stock Count", "Count products in the van", true);

        pgBar = findViewById(R.id.progress_bar);

        // Set up the recycler view
        recyclerView = findViewById(R.id.stock_count_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize stock items list and adapter
        stockItems = new ArrayList<>();
        adapter = new StockCountAdapter(stockItems);
        spinner = findViewById(R.id.spinner_warehouse);
        recyclerView.setAdapter(adapter);
        List<IdNameDTO> whs = new ArrayList<>();
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            whs = new WarehouseEntity(db).getAllWarehouses();
            ArrayAdapter<String> aa = new ArrayAdapter<>(this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, whs.stream().map(IdNameDTO::getName).collect(Collectors.toList()));
            spinner.setAdapter(aa);
        } catch (Exception exc) {
            exc.printStackTrace();
        }

        List<IdNameDTO> finalWhs = whs;
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadStockData(finalWhs.get(position).getId());
                warehouse = finalWhs.get(position).getId();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }

        });

        // Set up swipe refresh
        swipeRefresh = findViewById(R.id.swipe_refresh);
        swipeRefresh.setOnRefreshListener(() -> loadStockData(warehouse));

        // Set up save button
        btnSaveCount = findViewById(R.id.save_count);
        btnSaveCount.setOnClickListener(v -> saveStockCount());

        // Load initial data
        //loadStockData();
    }

    private void showPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_password, null);
        builder.setView(dialogView);
        builder.setCancelable(false);

        AlertDialog dialog = builder.create();

        EditText passwordInput = dialogView.findViewById(R.id.password_input);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);
        Button btnSubmit = dialogView.findViewById(R.id.btn_submit);

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
            finish(); // Close the activity if user cancels
        });

        btnSubmit.setOnClickListener(v -> {
            String password = stockCountCode = passwordInput.getText().toString();
            try {
                handler.post(() -> {
                    try {
                        String response = new HttpService().postRequestFuture("validateStockTakeCode", Map.of("value", password)).get();
                        JSONObject data = new JSONObject(response);
                        if (data.getBoolean("response")) {
                            if (data.getBoolean("data")) {
                                dialog.dismiss();
                                initializeActivity();
                                return;
                            }
                        }
                        Toast.makeText(this, data.getString("message"), Toast.LENGTH_SHORT).show();
                    } catch (Exception exc) {
                        exc.printStackTrace();
                        Toast.makeText(this, "Error validating password. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception exc) {

            }
        });

        dialog.show();
    }

    private void loadStockData(UUID warehouseId) {
        stockItems.clear();

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            // Get current blitz ID
            SellerDTO seller = new SellerEntity(db).getSeller();

            Map<String, String> params = new HashMap<>();
            params.put("id", seller.getId().toString());
            params.put("value", warehouseId.toString());
            String response = new HttpService().postRequestFuture("stockTakeProducts", params).get();
            JSONObject obj = new JSONObject(response);
            if (obj.getBoolean("response")) {
                JSONArray data = obj.getJSONArray("data");
                for (int i = 0; i < data.length(); i++) {
                    JSONObject item = data.getJSONObject(i);
                    StockCountItem sci = new StockCountItem(
                        item.getString("id"),
                        item.getString("name"),
                        item.getString("code"),
                        item.getDouble("quantity")
                    );
                    stockItems.add(sci);
                }
            } else {
                throw new Exception("Error fetching stock data: " + obj.getString("message"));
            }

            // Update adapter
            adapter.updateItems(stockItems);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading stock data", Toast.LENGTH_SHORT).show();
        }

        swipeRefresh.setRefreshing(false);
    }

    /**
     * Saves the stock count and returns a HashMap with product IDs and quantities
     */
    private void saveStockCount() {
        // Get the actual counts from the adapter
        HashMap<String, Double> stockCounts = adapter.getActualCounts();
        List<Map<String, Object>> stockLines = stockCounts.keySet().stream().map(a -> {
            HashMap<String, Object> hm = new HashMap<>();
            hm.put("id", a);
            hm.put("value", stockCounts.get(a));
            return hm;
        }).collect(Collectors.toList());

        HashMap<String, String> payload = new HashMap<>();
        payload.put("stockCode", stockCountCode);
        payload.put("warehouse", warehouse.toString());
        payload.put("lines", new JSONArray(stockLines).toString());

        try {
            // Show the loading dialog on UI thread
            AlertDialog ad = new AlertDialog.Builder(this)
                .setCancelable(false)
                .setIcon(R.drawable.blitz_logo)
                .setTitle("Uploading Stock Count")
                .setMessage("Please wait while the stock count is being uploaded...")
                .create();
            ad.show();

            // Execute the network call on a background thread
            Executor exc = Executors.newSingleThreadExecutor();
            exc.execute(() -> {
                try {
                    // Network call happens on background thread
                    String response = new HttpService().postRequestFuture("createStockTake", payload).get();
                    JSONObject obj = new JSONObject(response);

                    // Update UI on the main thread
                    runOnUiThread(() -> {
                        try {
                            ad.dismiss();
                            if (obj.getBoolean("response")) {
                                Toast.makeText(this, "Stock count submitted successfully", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Error processing server response", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception ex) {
                    ex.printStackTrace();
                    // Update UI on the main thread
                    runOnUiThread(() -> {
                        ad.dismiss();
                        Toast.makeText(this, "Error uploading stock count. Please try again.", Toast.LENGTH_SHORT).show();
                    });
                }
            });

        } catch (Exception exc) {
            exc.printStackTrace();
            Toast.makeText(this, "Error preparing stock count. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Method to get the consolidated stock values
     * @return HashMap with product IDs and quantities
     */
    public HashMap<String, Double> getConsolidatedStockValues() {
        // This would typically be called after the user completes the stock count
        return adapter.getActualCounts();
    }
}
