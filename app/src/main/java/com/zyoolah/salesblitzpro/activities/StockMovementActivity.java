package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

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
import com.zyoolah.salesblitzpro.persistence.entities.ProductEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.StockMovementService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StockMovementActivity extends AppCompatActivity {

    List<GenericListItemDTO> stockItems;
    List<GenericListItemDTO> allStockItems; // Store all items for filtering
    Spinner spinner;
    GenericListAdapter adapter; // Hold adapter as class variable
    RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_movement);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        spinner = findViewById(R.id.category_filter);

        // Header setup
        getWindow().setStatusBarColor(getColor(R.color.offWhite));
        TopHeaderLayout header = findViewById(R.id.top_header);
        header.configure(true, "Stock Movement", "Track stock levels and movements", true);

        // RecyclerView setup
        recyclerView = findViewById(R.id.stock_list_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        stockItems = new ArrayList<>();
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            stockItems.addAll(new ProductEntity(db).getAllProducts().stream().map(a -> {
                return new GenericListItemDTO(R.drawable.help, a.getName(), "Click to select this product", new StockMovementService(this).getStockLeft(a.getId().toString()) + "", a.getId().toString());
            }).collect(Collectors.toList()));
            allStockItems = new ArrayList<>(stockItems); // Keep a copy of all items
            List<String> categories = new ProductEntity(db).getProductCategories();
            categories.add(0, "All Categories");
            ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
            categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(categoryAdapter);
        }

        adapter = new GenericListAdapter(stockItems, (position, item) -> {
            // Navigate to StockTransactionsActivity when item is clicked
            try (SQLiteDatabase db = new DBService(StockMovementActivity.this).getReadableDatabase()) {
                Intent intent = new Intent(StockMovementActivity.this, StockTransactionsActivity.class);
                intent.putExtra("product_id", item.getId());
                startActivity(intent);
            } catch (Exception exc) {
                exc.printStackTrace();
            }
        });

        recyclerView.setAdapter(adapter);

        // Filter setup
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = parent.getItemAtPosition(position).toString();
                filterStockItems(selectedCategory);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No action needed
            }
        });
    }

    private void filterStockItems(String category) {
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            stockItems.clear();

            if (category.equals("All Categories")) {
                // If "All Categories" is selected, show all products
                stockItems.addAll(allStockItems);
            } else {
                // Get products for the selected category using ProductEntity's method
                ProductEntity productEntity = new ProductEntity(db);
                List<ProductEntity.Product> categoryProducts = productEntity.getProductsByCategory(category);

                // Convert to GenericListItemDTO objects and add to stockItems
                for (ProductEntity.Product product : categoryProducts) {
                    String stockLeft = new StockMovementService(this).getStockLeft(product.getId().toString()) + "";
                    stockItems.add(new GenericListItemDTO(
                        R.drawable.help,
                        product.getName(),
                        "Click to select this product",
                        stockLeft,
                        product.getId().toString()
                    ));
                }
            }

            // Update the adapter
            adapter.notifyDataSetChanged();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
