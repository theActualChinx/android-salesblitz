package com.zyoolah.salesblitzpro.activities;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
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
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ProductEntity;
import com.zyoolah.salesblitzpro.persistence.entities.StockMovementEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.StockMovementService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StockTransactionsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_transactions);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        // Get product details from intent
        String productId = getIntent().getStringExtra("product_id");

        System.out.println("Product ID: " + productId);

        String productName = null;
        String productCategory = null;
        String currentStock = null;
        double numStockSold = 0.0;

        // Header setup with product name
        TopHeaderLayout header = findViewById(R.id.top_header);

        try (SQLiteDatabase sql = new DBService(this).getReadableDatabase()) {
            ProductEntity.Product product = new ProductEntity(sql).getProductItemById(productId);
            productName = product != null ? product.getName() : null;
            productCategory = product != null ? "Detailed transaction history : " + product.getCode() : null;
            currentStock = product != null ? new StockMovementService(this).getStockLeft(productId) + "" : null;
            numStockSold = new StockMovementEntity(sql).getStockMovementsByProduct(productId);
        } catch (Exception exc) {
            exc.printStackTrace();
        }

        String title = productName != null ? productName + "" : "Stock Transactions";
        header.configure(true, title, productCategory, true);

        // Stock summary setup
        TextView stockSold = findViewById(R.id.stock_sold_value);
        TextView stockRemaining = findViewById(R.id.stock_remaining_value);

        // Calculate sold amount (assuming starting stock was higher)
        double currentStockValue = currentStock != null ? Double.parseDouble(currentStock) : 0;

        stockSold.setText(numStockSold + " items");
        stockRemaining.setText(currentStockValue + " items");

        // RecyclerView setup
        RecyclerView recyclerView = findViewById(R.id.transactions_list_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<GenericListItemDTO> transactions = new ArrayList<>();
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            transactions.addAll(new StockMovementEntity(db).getStockMvtsByProduct(productId).stream().map(movement -> {
                try {
                    InvoiceLineEntity.InvoiceLine line = new InvoiceLineEntity(db).getById(movement.getId());
                    System.out.println("Invoice id - " + line.getInvoiceId());
                    InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getInvoiceById(line.getInvoiceId());
                    CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getCustomerVisitById(invoice.getVisitId());
                    String description = movement.getOpeningStock() ? "Opening stock" : "Sold to : " + visit.getCustomer().getName();
                    return new GenericListItemDTO(R.drawable.transfer, description, "Date " + visit.getStartTimeAsDate().toString().split("GMT")[0], movement.getQuantity().toString());
                } catch (Exception e) {
                    return new GenericListItemDTO(R.drawable.transfer, "Opening Stock", "Blitz take on stock balance", movement.getQuantity().toString());
                }
            }).collect(Collectors.toList()));
        } catch (Exception exc) {
            exc.printStackTrace();
        }

        GenericListAdapter adapter = new GenericListAdapter(transactions);
        recyclerView.setAdapter(adapter);
    }
}
