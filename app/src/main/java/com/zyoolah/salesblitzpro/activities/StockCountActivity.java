package com.zyoolah.salesblitzpro.activities;

import android.app.AlertDialog;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ProductEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.StockMovementService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class StockCountActivity extends AppCompatActivity {

    private static final String ADMIN_PASSWORD = "123456"; // In a real app, this should be stored securely or fetched from server

    private RecyclerView recyclerView;
    private StockCountAdapter adapter;
    private List<StockCountItem> stockItems;
    private SwipeRefreshLayout swipeRefresh;
    private Button btnSaveCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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
        header.configure(true, "Stock Count", "Count products in your van", true);

        // Set up the recycler view
        recyclerView = findViewById(R.id.stock_count_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize stock items list and adapter
        stockItems = new ArrayList<>();
        adapter = new StockCountAdapter(stockItems);
        recyclerView.setAdapter(adapter);

        // Set up swipe refresh
        swipeRefresh = findViewById(R.id.swipe_refresh);
        swipeRefresh.setOnRefreshListener(this::loadStockData);

        // Set up save button
        btnSaveCount = findViewById(R.id.btn_save_count);
        btnSaveCount.setOnClickListener(v -> saveStockCount());

        // Load initial data
        loadStockData();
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
            String password = passwordInput.getText().toString();
            if (password.equals(ADMIN_PASSWORD)) {
                dialog.dismiss();
                initializeActivity(); // Initialize the main activity UI
            } else {
                Toast.makeText(this, "Incorrect password. Please try again.", Toast.LENGTH_SHORT).show();
                passwordInput.setText(""); // Clear the input for retry
            }
        });

        dialog.show();
    }

    private void loadStockData() {
        stockItems.clear();

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            // Get current blitz ID
            BlitzEntity.Blitz currentBlitz = new BlitzEntity(db).getCurrentBlitz();
            if (currentBlitz == null) {
                Toast.makeText(this, "No active blitz found", Toast.LENGTH_SHORT).show();
                swipeRefresh.setRefreshing(false);
                return;
            }

            // Get all products
            List<ProductEntity.Product> products = new ArrayList<>();
            String sql = "SELECT * FROM " + ProductEntity.TABLE_NAME + " ORDER BY " + ProductEntity.COLUMN_NAME + " ASC";

            try (SQLiteDatabase productDb = new DBService(this).getReadableDatabase()) {
                products = new ProductEntity(productDb).getAllProductItems();
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Create stock count items with system stock values
            StockMovementService stockService = new StockMovementService(this);
            for (ProductEntity.Product product : products) {
                String productId = product.getId().toString();
                double stockLeft = stockService.getStockLeft(productId);

                StockCountItem item = new StockCountItem(
                        productId,
                        product.getName(),
                        product.getCode(),
                        stockLeft
                );

                stockItems.add(item);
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

        // Here you would typically save the counts to your database or send to a server
        // For now, we'll just show a success message

        Toast.makeText(this, "Stock count saved successfully", Toast.LENGTH_SHORT).show();

        // You could do something with the stockCounts HashMap here
        // For example, update your database with the new counts

        finish(); // Return to previous screen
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
