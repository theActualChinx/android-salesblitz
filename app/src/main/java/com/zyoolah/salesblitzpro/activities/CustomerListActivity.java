package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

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
import com.zyoolah.salesblitzpro.persistence.entities.CustomerCategoryEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CustomerListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GenericListAdapter adapter;
    private List<GenericListItemDTO> allCustomers;
    private List<GenericListItemDTO> filteredCustomers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_list);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        // Header setup
        TopHeaderLayout header = findViewById(R.id.top_header);
        header.configure(true, "Customer List", "View and manage your customers", true);

        getWindow().setNavigationBarColor(getColor(R.color.black));
        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        // Initialize RecyclerView first
        recyclerView = findViewById(R.id.customers_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Customer type filter setup
        Spinner customerTypeFilter = findViewById(R.id.customer_type_filter);
        List<String> customerCategories = new ArrayList<>();
        allCustomers = new ArrayList<>();

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            customerCategories = new CustomerCategoryEntity(db).getAllCustomerCategories().stream()
                .map(a -> a.getName()).collect(Collectors.toList());
            customerCategories.add(0, "All Customers");

            allCustomers = new CustomerEntity(db).getAllCustomers().stream().map(a -> {
                return new GenericListItemDTO(R.drawable.user, a.getName(),
                    a.getPhoneNumber() + " | " + a.getType().getName(), a.getBalance() + "");
            }).collect(Collectors.toList());

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Set adapter outside try-catch to ensure it's always set
        filteredCustomers = new ArrayList<>(allCustomers);
        adapter = new GenericListAdapter(filteredCustomers);
        recyclerView.setAdapter(adapter);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item, customerCategories);
        customerTypeFilter.setAdapter(spinnerAdapter);

        // Add OnItemSelectedListener to implement filtering
        List<String> finalCustomerCategories = customerCategories;
        customerTypeFilter.setOnItemSelectedListener(new Spinner.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                filterCustomersByType(finalCustomerCategories.get(position));
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // Reset to show all customers
                filteredCustomers.clear();
                filteredCustomers.addAll(allCustomers);
                adapter.notifyDataSetChanged();
            }
        });

        // Set up Add Customer button
        findViewById(R.id.add_customer_button).setOnClickListener(v -> {
            Intent intent = new Intent(CustomerListActivity.this, CustomerCreateActivity.class);
            intent.putExtra("edit_mode", false);
            startActivity(intent);
        });
    }

    /**
     * Filters the customer list based on the selected category
     * @param selectedCategory The category to filter by
     */
    private void filterCustomersByType(String selectedCategory) {
        filteredCustomers.clear();

        if (selectedCategory.equals("All Customers")) {
            filteredCustomers.addAll(allCustomers);
        } else {
            // Filter customers based on the selected type
            for (GenericListItemDTO customer : allCustomers) {
                String customerType = customer.getDescription().split("\\|")[1].trim();
                if (customerType.equals(selectedCategory)) {
                    filteredCustomers.add(customer);
                }
            }
        }

        adapter.notifyDataSetChanged();

        // Display a message when no results are found
        TextView emptyView = findViewById(R.id.empty_view);
        if (emptyView != null) {
            if (filteredCustomers.isEmpty()) {
                recyclerView.setVisibility(android.view.View.GONE);
                emptyView.setVisibility(android.view.View.VISIBLE);
                emptyView.setText("No customers found for " + selectedCategory);
            } else {
                recyclerView.setVisibility(android.view.View.VISIBLE);
                emptyView.setVisibility(android.view.View.GONE);
            }
        }
    }
}
