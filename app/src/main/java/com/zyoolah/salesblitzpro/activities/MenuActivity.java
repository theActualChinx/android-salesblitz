package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.adapters.CategoryContributionAdapter;
import com.zyoolah.salesblitzpro.adapters.GridItemAdapter;
import com.zyoolah.salesblitzpro.persistence.dtos.CategoryContributionDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.CompanyDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.GridItemDTO;
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CompanyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ProductEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.utils.SunmiPrintHelper;

import java.sql.Date;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class MenuActivity extends AppCompatActivity {

    RecyclerView grid;
    RecyclerView categorySplitRecycler;
    ImageView logo;
    TextView title, startTime, channel, route, amount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        this.gotoCustomerVisit();

        grid = findViewById(R.id.menu_grid);
        categorySplitRecycler = findViewById(R.id.category_split_recycler);
        logo = findViewById(R.id.company_logo_main);
        title = findViewById(R.id.company_name);
        startTime = findViewById(R.id.blitz_start);
        channel = findViewById(R.id.company_channel);
        route = findViewById(R.id.company_route);
        amount = findViewById(R.id.amount);

        logo.setOnClickListener(v -> {
            Executors.callable(() -> {
                SunmiPrintHelper.getInstance().print3Line();
            });
        });


        List<GridItemDTO> items = List.of(
            new GridItemDTO(getDrawable(R.drawable.users), "Customers", () -> {
                startActivity(new Intent(this, CustomerListActivity.class));
            }),
            new GridItemDTO(getDrawable(R.drawable.cash), "Pricelists", () -> {
                try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
                    if (new ProductEntity(db).getAllProducts().isEmpty()) {
                        Toast.makeText(this, "No products found for your linked warehouses.", Toast.LENGTH_LONG).show();
                    } else {
                        startActivity(new Intent(this, PriceListsActivity.class));
                    }
                } catch (Exception exc) {
                    exc.printStackTrace();
                }
            }),
            new GridItemDTO(getDrawable(R.drawable.transfer), "Stock Mvt.", () -> {
                startActivity(new Intent(this, StockMovementActivity.class));
            }),
            new GridItemDTO(getDrawable(R.drawable.piggy_bank), "Cash Book", () -> {
                startActivity(new Intent(this, CashBookActivity.class));
            }),
            new GridItemDTO(getDrawable(R.drawable.printer), "Invoices", () -> {
                startActivity(new Intent(this, InvoiceListActivity.class));
            }),
            new GridItemDTO(getDrawable(R.drawable.map_marker), "Near Me", () -> {
                startActivity(new Intent(this, NearMeActivity.class));
            })
        );

        findViewById(R.id.start_visit_btn).setOnClickListener(v -> {
            startCustomerVisit();
        });

        try {
            SunmiPrintHelper.getInstance().print3Line();
        } catch (Exception e) {
            e.printStackTrace();
        }

        grid.setAdapter(new GridItemAdapter(this, items));
        GridLayoutManager layoutManager = new GridLayoutManager(this, 3, GridLayoutManager.VERTICAL, false);
        grid.setLayoutManager(layoutManager);
        grid.setHasFixedSize(true);

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {

            CompanyDTO company = new CompanyEntity(db).getCompany();
            BlitzEntity.Blitz blitz = new BlitzEntity(db).getCurrentBlitz();
            this.title.setText(company.getName());
            this.logo.setImageBitmap(company.getLogo());
            this.startTime.setText("Blitz started on " + new Date(blitz.getStartTime() * 1000L));
            this.channel.setText("Channel: " + blitz.getChannel());
            this.route.setText("Route: " + blitz.getRoute());

            this.amount.setText("Total Sales : $" + new DecimalFormat("0.00").format(new InvoiceLineEntity(db).getInvoiceLinesByBlitz(new BlitzEntity(db).getCurrentBlitz().getId().toString()).stream().mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice).sum()));

            // Load category contribution data
            loadCategoryContribution();

        } catch (Exception exc) {
            exc.printStackTrace();
        }
    }

    private void startCustomerVisit() {
        Intent intent = new Intent(this, CustomerVisitActivity.class);
        startActivity(intent);
    }

    private void gotoCustomerVisit() {
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            CustomerVisitEntity cv = new CustomerVisitEntity(db);
            if (cv.getActiveVisit() != null) {
                Intent intent = new Intent(this, CustomerViewActivity.class);
                startActivity(intent);
                finish();
            }
        }
    }


    private void loadCategoryContribution() {
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {

            BlitzEntity.Blitz blitz = new BlitzEntity(db).getCurrentBlitz();
            List<String> categories = new ProductEntity(db).getProductCategories();
            List<CategoryContributionDTO> categoryContributions = new ArrayList<>();
            double totalSales = new InvoiceEntity(db).getInvoiceByBlitz(blitz.getId())
                    .stream()
                    .mapToDouble(a -> {
                        return new InvoiceLineEntity(db).getInvoiceLinesByInvoice(a.getId())
                                .stream()
                                .mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice)
                                .sum();
                    }).sum();

            for (String category : categories) {
                List<String> productsInCategory = new ProductEntity(db).getProductsByCategory(category).stream().map(a->a.getId().toString()).collect(Collectors.toList());
                Set<String> invoices = new InvoiceLineEntity(db).getAllInvoiceLines()
                        .stream()
                        .filter(line -> productsInCategory.contains(line.getProduct().getId().toString()))
                        .map(InvoiceLineEntity.InvoiceLine::getInvoiceId)
                        .collect(Collectors.toSet());
                double totalAmount = new InvoiceLineEntity(db).getAllInvoiceLines()
                        .stream()
                        .filter(line -> productsInCategory.contains(line.getProduct().getId().toString()))
                        .mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice)
                        .sum();
                categoryContributions.add(new CategoryContributionDTO(category, totalAmount, invoices.size(), totalSales > 0 ? (totalAmount / totalSales) * 100 : 0));
            }



            // Sort by contribution percentage (highest first)
            categoryContributions.sort((a, b) -> Double.compare(b.getPercentage(), a.getPercentage()));

            // Set up the RecyclerView
            LinearLayoutManager layoutManager = new LinearLayoutManager(this);
            categorySplitRecycler.setLayoutManager(layoutManager);
            CategoryContributionAdapter adapter = new CategoryContributionAdapter(this, categoryContributions);
            categorySplitRecycler.setAdapter(adapter);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}