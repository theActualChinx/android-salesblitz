package com.zyoolah.salesblitzpro.activities;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import com.zyoolah.salesblitzpro.adapters.ReturnableItemAdapter;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameValueDTO;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ReturnableEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.ReturnablesService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ReturnablePickUpActivity extends AppCompatActivity {

    private Spinner returnableSpinner;
    private EditText quantityEditText;
    private Button pickupReturnableButton;
    private RecyclerView returnablesRecyclerView;
    private LinearLayout emptyView;
    private TopHeaderLayout header;

    private List<ReturnableEntity.Returnable> returnablesList;
    private List<IdNameValueDTO<Double>> returnableBalances;
    private ReturnableItemAdapter adapter;
    private String customerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_returnable_pick_up);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWindow().setNavigationBarColor(getColor(R.color.black));

        returnableSpinner = findViewById(R.id.returnable_spinner);
        quantityEditText = findViewById(R.id.returnable_quantity);
        pickupReturnableButton = findViewById(R.id.pickup_returnable_button);
        returnablesRecyclerView = findViewById(R.id.returnables_recycler);
        emptyView = findViewById(R.id.empty_returnables);
        header = findViewById(R.id.top_header);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        returnablesRecyclerView.setLayoutManager(layoutManager);

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getActiveVisit();
            customerId = visit.getCustomer().getId().toString();

            header.configure(true, "Returnable Pick-up", visit.getCustomer().getName(), false);

            // Load returnables and customer balances
            ReturnablesService service = new ReturnablesService(this);
            returnablesList = new ReturnableEntity(db).getAllReturnables();
            returnableBalances = service.getCustomerReturnableBalances(customerId);

            List<String> returnableNames = new ArrayList<>();
            returnableNames.add("Select Returnable");

            // Only show returnables with positive balance
            for (IdNameValueDTO<Double> balance : returnableBalances) {
                if (balance.getValue() > 0) {
                    String name = balance.getName() + " (Available: " +
                            String.format("%.0f", balance.getValue()) + ")";
                    returnableNames.add(name);
                }
            }

            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, returnableNames);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            returnableSpinner.setAdapter(spinnerAdapter);
        } catch (Exception e) {
            Log.e("ReturnablePickUp", "Error loading data: " + e.getMessage());
            Toast.makeText(this, "Error loading returnables", Toast.LENGTH_SHORT).show();
        }

        pickupReturnableButton.setOnClickListener(v -> pickupReturnable());

        updateReturnablesList();
    }

    private void pickupReturnable() {
        if (returnableSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a returnable", Toast.LENGTH_SHORT).show();
            return;
        }

        String quantityStr = quantityEditText.getText().toString().trim();
        if (quantityStr.isEmpty()) {
            quantityEditText.setError("Please enter quantity");
            return;
        }

        double quantity;
        try {
            quantity = Double.parseDouble(quantityStr);
            if (quantity <= 0) {
                quantityEditText.setError("Quantity must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            quantityEditText.setError("Invalid quantity");
            return;
        }

        // Get the selected returnable (accounting for positive balance filter)
        int selectedIndex = returnableSpinner.getSelectedItemPosition() - 1;
        List<IdNameValueDTO<Double>> availableBalances = returnableBalances.stream()
                .filter(b -> b.getValue() > 0)
                .collect(Collectors.toList());

        if (selectedIndex < 0 || selectedIndex >= availableBalances.size()) {
            Toast.makeText(this, "Invalid returnable selection", Toast.LENGTH_SHORT).show();
            return;
        }

        IdNameValueDTO<Double> selectedBalance = availableBalances.get(selectedIndex);

        // Check if quantity exceeds customer balance
        if (quantity > selectedBalance.getValue()) {
            quantityEditText.setError("Quantity exceeds customer balance of " +
                    String.format("%.0f", selectedBalance.getValue()));
            Toast.makeText(this, "Cannot pick up more than customer balance", Toast.LENGTH_LONG).show();
            return;
        }

        // Create negative transaction for pickup
        ReturnablesService service = new ReturnablesService(this);
        double result = service.createReturnableTransaction(
                selectedBalance.getId(), customerId, -quantity);

        if (result < 0) { // Negative because it's a pickup
            Toast.makeText(this, "Returnable picked up successfully", Toast.LENGTH_SHORT).show();
            quantityEditText.setText("");
            returnableSpinner.setSelection(0);

            // Reload balances
            returnableBalances = service.getCustomerReturnableBalances(customerId);
            updateSpinner();
            updateReturnablesList();
        } else {
            Toast.makeText(this, "Failed to pick up returnable", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateSpinner() {
        List<String> returnableNames = new ArrayList<>();
        returnableNames.add("Select Returnable");

        // Only show returnables with positive balance
        for (IdNameValueDTO<Double> balance : returnableBalances) {
            if (balance.getValue() > 0) {
                String name = balance.getName() + " (Available: " +
                        String.format("%.0f", balance.getValue()) + ")";
                returnableNames.add(name);
            }
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, returnableNames);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        returnableSpinner.setAdapter(spinnerAdapter);
    }

    private void updateReturnablesList() {
        ReturnablesService service = new ReturnablesService(this);
        List<IdNameValueDTO<String>> movements = service.getCustomerReturnableMovements(customerId);

        if (movements.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            returnablesRecyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            returnablesRecyclerView.setVisibility(View.VISIBLE);

            if (adapter == null) {
                adapter = new ReturnableItemAdapter(this, movements, null); // No delete for pickup activity
                returnablesRecyclerView.setAdapter(adapter);
            } else {
                adapter.updateData(movements);
            }
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}

