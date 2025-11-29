package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.dtos.CompanyDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.SellerDTO;
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.services.BlitzService;
import com.zyoolah.salesblitzpro.services.CompanyService;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.GeneralService;
import com.zyoolah.salesblitzpro.services.PrintService;
import com.zyoolah.salesblitzpro.services.SellerService;
import com.zyoolah.salesblitzpro.services.SyncWorker;
import com.zyoolah.salesblitzpro.utils.SunmiPrintHelper;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class RestingActivity extends AppCompatActivity {

    TopHeaderLayout topHeader;
    TextView companyName, customerCode, warehouses, phoneNumber, accountBalance, creditLimit;
    ImageView companyLogo;
    Spinner channelSpinner, routeSpinner;
    Button startBlitzButton;
    ProgressBar progressBar;
    Handler handler;
    LinearLayout forTransactions;

    private List<IdNameDTO> channels = new ArrayList<>();
    private List<IdNameDTO> routes = new ArrayList<>();
    private IdNameDTO selectedChannel;
    private IdNameDTO selectedRoute;
    private GeneralService generalService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resting);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Set status bar color
        this.moveToMenu();
        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        handler = new Handler(getMainLooper());
        generalService = new GeneralService(this);

        // Initialize views
        companyName = findViewById(R.id.company_name);
        customerCode = findViewById(R.id.customer_code);
        warehouses = findViewById(R.id.linked_warehouses);
        phoneNumber = findViewById(R.id.phone_number);
        accountBalance = findViewById(R.id.account_balance);
        creditLimit = findViewById(R.id.credit_limit);
        companyLogo = findViewById(R.id.company_logo);
        channelSpinner = findViewById(R.id.channel_dropdown);
        routeSpinner = findViewById(R.id.route_dropdown);
        startBlitzButton = findViewById(R.id.start_blitz);
        progressBar = findViewById(R.id.loading_bar);
        forTransactions = findViewById(R.id.account_transactions);
        LinearLayout btnStockCount = findViewById(R.id.btn_stock_count);


        forTransactions.setOnClickListener(v -> {
            Intent intent = new Intent(this, AccountTransactionsActivity.class);
            startActivity(intent);
        });

        btnStockCount.setOnClickListener(v -> {
            Intent intent = new Intent(this, StockCountActivity.class);
            startActivity(intent);
        });

        // Load company and seller data
        CompanyDTO company = new CompanyService(this).getCompany();
        SellerDTO sellerDetails = new SellerService(this).getSeller();
        List<IdNameDTO> warehouseList = new SellerService(this).getWarehouses();

        topHeader = findViewById(R.id.top_header);
        topHeader.configure(false, sellerDetails.getName(), "Start a blitz and view your stock on wheels", true);

        companyName.setText(company.getName());
        customerCode.setText("Customer Code : " + sellerDetails.getCode());
        warehouses.setText("Linked Warehouses : " + warehouseList.size());
        phoneNumber.setText("Phone Number : " + sellerDetails.getPhoneNumber());
        accountBalance.setText("Balance : " + String.format("$%,.2f", sellerDetails.getBalance()));
        creditLimit.setText("Credit Limit : " + String.format("$%,.2f", sellerDetails.getCreditLimit()));
        companyLogo.setImageBitmap(company.getLogo());

        if (sellerDetails.getBalance() < 0) {
            accountBalance.setTextColor(getResources().getColor(R.color.red, getTheme()));
        } else {
            accountBalance.setTextColor(getResources().getColor(R.color.green, getTheme()));
        }

        if (sellerDetails.getCreditLimit() < 0) {
            creditLimit.setTextColor(getResources().getColor(R.color.red, getTheme()));
        } else {
            creditLimit.setTextColor(getResources().getColor(R.color.green, getTheme()));
        }

        // Setup spinners with empty adapters initially
        setupSpinners();

        // Load channels
        loadChannels();

        // Setup channel selection listener
        channelSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < channels.size()) {
                    selectedChannel = channels.get(position);
                    loadRoutes(selectedChannel.getId());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });

        // Setup route selection listener
        routeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < routes.size()) {
                    selectedRoute = routes.get(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });

        // Setup start blitz button
        startBlitzButton.setOnClickListener(v -> {
            if (selectedChannel == null) {
                Toast.makeText(this, "Please select a channel", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedRoute == null) {
                Toast.makeText(this, "Please select a route", Toast.LENGTH_SHORT).show();
                return;
            }

            Executor executor = Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                try {
                    handler.post(() -> {
                        progressBar.setVisibility(View.VISIBLE);
                        startBlitzButton.setEnabled(false);
                    });
                    // Start the blitz
                    String started = new BlitzService(this).startBlitz(selectedRoute.getId().toString());
                    if (started.equalsIgnoreCase("true")) {
                        handler.post(() -> {
                            Toast.makeText(RestingActivity.this, "Blitz started successfully", Toast.LENGTH_SHORT).show();
                            progressBar.setVisibility(View.GONE);
                            this.moveToMenu();
                        });
                    } else {
                        handler.post(() -> {
                            Toast.makeText(RestingActivity.this, started, Toast.LENGTH_SHORT).show();
                            progressBar.setVisibility(View.GONE);
                            startBlitzButton.setEnabled(true);
                        });
                    }
                } catch (Exception e) {
                    handler.post(() -> {
                        Toast.makeText(RestingActivity.this, "Error starting blitz: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        progressBar.setVisibility(View.GONE);
                        startBlitzButton.setEnabled(true);
                    });
                }
            });
        });
    }

    private void setupSpinners() {
        // Create empty adapters for spinners
        ArrayAdapter<String> channelAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new ArrayList<>());
        channelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        channelSpinner.setAdapter(channelAdapter);

        ArrayAdapter<String> routeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new ArrayList<>());
        routeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        routeSpinner.setAdapter(routeAdapter);
    }

    private void loadChannels() {
        progressBar.setVisibility(View.VISIBLE);

        Executor executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                channels = generalService.getChannels();

                handler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    updateChannelSpinner();
                });
            } catch (Exception e) {
                handler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(RestingActivity.this, "Failed to load channels: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void loadRoutes(UUID channelId) {
        progressBar.setVisibility(View.VISIBLE);

        routeSpinner.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, new ArrayList<>()));

        Executor executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                routes = generalService.getRoutes(channelId);

                handler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    updateRouteSpinner();
                });

            } catch (Exception e) {
                handler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(RestingActivity.this, "Failed to load routes: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void updateChannelSpinner() {
        List<String> channelNames = new ArrayList<>();
        for (IdNameDTO channel : channels) {
            channelNames.add(channel.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, channelNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        channelSpinner.setAdapter(adapter);

        // Clear routes when channels are updated
        routes.clear();
        updateRouteSpinner();
    }

    private void updateRouteSpinner() {
        List<String> routeNames = new ArrayList<>();
        for (IdNameDTO route : routes) {
            routeNames.add(route.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, routeNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        routeSpinner.setAdapter(adapter);
    }

    private void moveToMenu() {
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            if (new BlitzEntity(db).getCurrentBlitz() != null) {
                SyncWorker.schedulePeriodic(this, 15);
                Intent intent = new Intent(this, MenuActivity.class);
                startActivity(intent);
                finish();
            }
        } catch (Exception exc) {
            exc.printStackTrace();
            Toast.makeText(this, "Error moving to menu: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

}