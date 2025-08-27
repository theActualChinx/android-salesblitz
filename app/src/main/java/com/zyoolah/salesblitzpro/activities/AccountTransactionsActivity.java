package com.zyoolah.salesblitzpro.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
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

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.adapters.GenericListAdapter;
import com.zyoolah.salesblitzpro.persistence.dtos.GenericListItemDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.CompanyDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;
import com.zyoolah.salesblitzpro.services.CompanyService;
import com.zyoolah.salesblitzpro.services.HttpService;
import com.zyoolah.salesblitzpro.services.SellerService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AccountTransactionsActivity extends AppCompatActivity {

    private TopHeaderLayout header;
    private ProgressBar progressBar;
    private Spinner warehouseSpinner;
    private RecyclerView transactionsRecyclerView;
    private GenericListAdapter adapter;
    private List<GenericListItemDTO> transactionsList = new ArrayList<>();
    private List<IdNameDTO> warehouses = new ArrayList<>();
    private HttpService httpService;
    private CompanyDTO company;

    private LinearLayout noTransactionsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_transactions);

        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        // Initialize services and data
        httpService = new HttpService();
        company = new CompanyService(this).getCompany();
        warehouses = new SellerService(this).getWarehouses();

        // Initialize views
        header = findViewById(R.id.top_header);
        progressBar = findViewById(R.id.loading_bar);
        warehouseSpinner = findViewById(R.id.warehouse_spinner);
        transactionsRecyclerView = findViewById(R.id.transactions_recycler_view);
        noTransactionsLayout = findViewById(R.id.no_transactions);

        // Configure header
        header.configure(true, "Account Transactions", "View warehouse movements", true);

        // Setup RecyclerView
        transactionsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericListAdapter(transactionsList);
        transactionsRecyclerView.setAdapter(adapter);

        // Setup warehouse spinner
        setupWarehouseSpinner();
    }

    private void setupWarehouseSpinner() {
        List<String> warehouseNames = new ArrayList<>();

        // Add default option
        warehouseNames.add("Select a warehouse");

        // Add warehouse names
        for (IdNameDTO warehouse : warehouses) {
            warehouseNames.add(warehouse.getName());
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                warehouseNames
        );

        warehouseSpinner.setAdapter(spinnerAdapter);

        // Set listener for warehouse selection
        warehouseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    // Get selected warehouse
                    IdNameDTO selectedWarehouse = warehouses.get(position - 1);

                    // Fetch transactions for the selected warehouse
                    fetchTransactions(selectedWarehouse);
                } else {
                    // Clear the list for default selection
                    transactionsList.clear();
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void fetchTransactions(IdNameDTO warehouse) {
        // Show progress bar
        progressBar.setVisibility(View.VISIBLE);

        // Prepare parameters for the request
        Map<String, String> params = new HashMap<>();
        params.put("id", String.valueOf(company.getId()));
        params.put("value", warehouse.getId().toString());

        // Make the API call
        httpService.postRequestAsync("warehouseMovement", params, new HttpService.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                // Hide progress bar
                runOnUiThread(() -> progressBar.setVisibility(View.GONE));

                try {
                    // Parse the response
                    parseTransactionsResponse(response);
                } catch (JSONException e) {
                    // Handle error
                    runOnUiThread(() -> Toast.makeText(
                            AccountTransactionsActivity.this,
                            "Error parsing response: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show());
                }
            }

            @Override
            public void onFailure(Exception e) {
                // Hide progress bar and show error
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(
                            AccountTransactionsActivity.this,
                            "Failed to fetch transactions: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }
        });
    }

    private void parseTransactionsResponse(String response) throws JSONException {
        JSONObject jsonResponse = new JSONObject(response);

        // Clear existing data
        transactionsList.clear();

        // Check if response has data
        if (jsonResponse.has("data")) {
            JSONArray dataArray = jsonResponse.getJSONArray("data");

            // Process each transaction
            for (int i = 0; i < dataArray.length(); i++) {
                JSONObject transaction = dataArray.getJSONObject(i);

                // Extract transaction details
                String title = transaction.optString("name", "No Product");
                String description = transaction.optString("description", "No Description");
                String value = transaction.optString("value", "0.00");

                // Create a DTO for the transaction
                GenericListItemDTO transactionDTO = new GenericListItemDTO(
                        R.drawable.transfer,
                        title,
                        description,
                        value
                );

                // Add to the list
                transactionsList.add(transactionDTO);
            }
        }

        // Update the UI
        runOnUiThread(() -> {
            adapter.notifyDataSetChanged();

            // Show message if no data
            if (transactionsList.isEmpty()) {
                noTransactionsLayout.setVisibility(View.VISIBLE);
                transactionsRecyclerView.setVisibility(View.GONE);
                Toast.makeText(
                        AccountTransactionsActivity.this,
                        "No transactions found for this warehouse",
                        Toast.LENGTH_SHORT
                ).show();
            } else {
                noTransactionsLayout.setVisibility(View.GONE);
                transactionsRecyclerView.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cleanup
        if (httpService != null) {
            httpService.shutdown();
        }
    }
}