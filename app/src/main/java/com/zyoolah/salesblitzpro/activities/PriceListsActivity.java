package com.zyoolah.salesblitzpro.activities;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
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
import com.zyoolah.salesblitzpro.persistence.entities.PriceListEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ProductEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PriceListsActivity extends AppCompatActivity {

    TopHeaderLayout header;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_price_lists);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        // Header setup
        header = findViewById(R.id.top_header);
        header.configure(true, "Price Lists", "Select a price list to show prices", true);

        // RecyclerView setup
        RecyclerView recyclerView = findViewById(R.id.price_list_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<GenericListItemDTO> products = new ArrayList<>();
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            products.addAll(new PriceListEntity(db).getAllPrices().stream().map(a -> {
                ProductEntity.Product product = new ProductEntity(db).getProductItemById(a.getProductId());
                GenericListItemDTO item = new GenericListItemDTO(R.drawable.shopping_bag, product.getName(), "[" + product.getCode() + "] - Applicable for : " + a.getMinAmount() + " to " + a.getMaxAmount(), new DecimalFormat("0.00").format(a.getPrice()));
                return item;
            }).collect(Collectors.toList()));
        }
        GenericListAdapter adapter = new GenericListAdapter(products);
        recyclerView.setAdapter(adapter);
    }
}