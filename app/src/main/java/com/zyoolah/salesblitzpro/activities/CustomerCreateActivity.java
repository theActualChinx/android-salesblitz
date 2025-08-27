package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.SellerDTO;
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerCategoryEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.SellerEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.LocationNotifier;
import com.zyoolah.salesblitzpro.services.LocationService;
import com.zyoolah.salesblitzpro.services.SBLocationListener;
import com.zyoolah.salesblitzpro.views.LocationFetcher;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class CustomerCreateActivity extends AppCompatActivity implements SBLocationListener {

    private EditText customerNameInput;
    private EditText customerPhoneInput;
    private Spinner customerCategoryInput;
    private Button saveButton;
    private boolean isEditMode = false;
    private String location = "";
    private LocationFetcher fetcher;
    private LocationService.LocationUpdatesHandle handle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_create);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        TopHeaderLayout header = findViewById(R.id.top_header);
        customerNameInput = findViewById(R.id.customer_name);
        customerPhoneInput = findViewById(R.id.customer_phone_number);
        customerPhoneInput.setText("+2637");
        customerCategoryInput = findViewById(R.id.customer_type);
        saveButton = findViewById(R.id.save_customer);

        fetcher = findViewById(R.id.location_fetcher);
        handle = fetcher.fetchLocation();

        this.registerListener();

        header.configure(true, "Add Customer", "Enter details to create a new customer", true);
        List<IdNameDTO> categories = null;
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            categories = new CustomerCategoryEntity(db).getAllCustomerCategories();
            customerCategoryInput.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories.stream().map(IdNameDTO::getName).collect(Collectors.toList())));
        } catch (Exception exc) {
            exc.printStackTrace();
        }

        List<IdNameDTO> finalCategories = categories;
        saveButton.setOnClickListener(v -> {
            if (customerNameInput.getText().toString().isEmpty() || customerNameInput.getText().toString().length() < 3) {
                Toast.makeText(this, "Please enter a valid customer name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (customerPhoneInput.getText().toString().isEmpty() || !customerPhoneInput.getText().toString().matches("^\\+?\\d{10,15}$")) {
                Toast.makeText(this, "Please enter a valid customer phone number", Toast.LENGTH_SHORT).show();
                return;
            }
            if (customerCategoryInput.getSelectedItemPosition() < 0 || customerCategoryInput.getSelectedItemPosition() >= finalCategories.size()) {
                Toast.makeText(this, "Please select a valid customer category", Toast.LENGTH_SHORT).show();
                return;
            }
            if (location.isEmpty()) {
                Toast.makeText(this, "Please wait while we determine your location", Toast.LENGTH_SHORT).show();
                return;
            }
            Executor exec = Executors.newSingleThreadExecutor();
            exec.execute(() -> {
                try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
                    SellerDTO dto = new SellerEntity(db).getSeller();
                    BlitzEntity.Blitz blitz = new BlitzEntity(db).getCurrentBlitz();
                    new CustomerEntity(db).insertCustomer(
                        dto.getId() + '-' + UUID.randomUUID(),
                        blitz.getId().toString(),
                        customerNameInput.getText().toString(),
                        finalCategories.get(customerCategoryInput.getSelectedItemPosition()).getId().toString(),
                        customerPhoneInput.getText().toString(),
                        location,
                        System.currentTimeMillis()/1000,
                            0d, 0d);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Customer created successfully", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(CustomerCreateActivity.this, CustomerListActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    });
                } catch (Exception exc) {
                    exc.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Error creating customer: " + exc.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            });
        });

    }

    @Override
    public void registerListener() {
        LocationNotifier.registerListener(this);
    }

    @Override
    public void onLocationChanged(double latitude, double longitude, double accuracy) {
        System.out.println("=> Location changed: " + latitude + ", " + longitude + ", accuracy: " + accuracy);
        if (accuracy <= LocationService.ACCURACY_IN_METERS) {
            this.saveButton.setVisibility(View.VISIBLE);
            this.location = latitude + "," + longitude;
        } else {
            Toast.makeText(this, String.format("Location accuracy is too low - %2f", accuracy), Toast.LENGTH_SHORT).show();
            this.saveButton.setVisibility(View.GONE);
        }
    }

    @Override
    public void onLocationError(String errorMessage) { }

    @Override
    public void onLocationPermissionDenied() { }

    @Override
    public void onLocationSettingsUnavailable() { }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        LocationNotifier.unregisterListener(this);
        this.handle.stopLocationUpdates();
    }
}