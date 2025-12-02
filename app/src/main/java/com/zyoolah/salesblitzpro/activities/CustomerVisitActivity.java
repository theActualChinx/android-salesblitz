package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.dtos.SellerDTO;
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.SellerEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.LocationNotifier;
import com.zyoolah.salesblitzpro.services.LocationService;
import com.zyoolah.salesblitzpro.services.SBLocationListener;
import com.zyoolah.salesblitzpro.views.LocationFetcher;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class CustomerVisitActivity extends AppCompatActivity implements SBLocationListener {

    List<CustomerEntity.Customer> customers;
    CustomerEntity.Customer selectedCustomer;
    Spinner customerSpinner;
    Button startVisitButton;
    LocationFetcher locFetcher;
    String location;
    Handler handler;
    TopHeaderLayout topHeader;

    SellerDTO seller;
    BlitzEntity.Blitz blitz;
    LocationService.LocationUpdatesHandle handle;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customer_visit);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        handler = new Handler(this.getMainLooper());

        locFetcher = findViewById(R.id.location_fetcher);
        handle = locFetcher.fetchLocation();

        customerSpinner = findViewById(R.id.customer_spinner);
        startVisitButton = findViewById(R.id.btn_start_visit);

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            seller = new SellerEntity(db).getSeller();
            blitz = new BlitzEntity(db).getCurrentBlitz();

            customers = new CustomerEntity(db).getAllCustomers();
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, customers.stream().map(a -> a.getName()).collect(Collectors.toList()));
            customerSpinner.setAdapter(adapter);

            customerSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    selectedCustomer = customers.get(position);
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    selectedCustomer = null;
                }

            });

            topHeader = findViewById(R.id.top_header);
            topHeader.configure(true, "Start Customer Visit", "Select the customer you have visited", true);

        } catch (Exception exc) {
            exc.printStackTrace();
        }

        this.registerListener();

        startVisitButton.setOnClickListener(v -> {
            v.setEnabled(false);
            try (SQLiteDatabase db = new DBService(this).getWritableDatabase()) {
                if (new LocationService(this).checkProximity(Double.valueOf(location.split(",")[0]), Double.valueOf(location.split(",")[1]), Double.valueOf(selectedCustomer.getGeoLocation().split(",")[0]), Double.valueOf(selectedCustomer.getGeoLocation().split(",")[1]), 50)) {
                    CustomerEntity.Customer selectedCustomer = customers.get(customerSpinner.getSelectedItemPosition());
                    new CustomerVisitEntity(db).insertCustomerVisit(seller.getId() + '-' + UUID.randomUUID(), blitz.getId().toString(), selectedCustomer.getId(), System.currentTimeMillis() / 1000, true);
                    Toast.makeText(CustomerVisitActivity.this, "Visit started successfully for " + selectedCustomer.getName(), Toast.LENGTH_LONG).show();

                    Intent intent = new Intent(this, CustomerViewActivity.class);
                    startActivity(intent);
                    finish();

                } else {
                    handler.post(() -> {
                        v.setEnabled(true);
                        Toast.makeText(CustomerVisitActivity.this, "You are too far from the customer location. Please move closer to start the visit.", Toast.LENGTH_LONG).show();
                    });
                }
            }
        });

    }

    @Override
    public void registerListener() {
        LocationNotifier.registerListener(this);
    }

    @Override
    public void onLocationChanged(double latitude, double longitude, double accuracy) {
        if (accuracy <= LocationService.ACCURACY_IN_METERS) {
            startVisitButton.setVisibility(View.VISIBLE);
            location = latitude + "," + longitude;
            startVisitButton.setEnabled(true);
        }
    }

    @Override
    public void onLocationError(String errorMessage) {

    }

    @Override
    public void onLocationPermissionDenied() {

    }

    @Override
    public void onLocationSettingsUnavailable() {

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        LocationNotifier.unregisterListener(this);
        handle.stopLocationUpdates();
    }
}