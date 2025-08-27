package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.entities.CompanyEntity;
import com.zyoolah.salesblitzpro.services.CompanyService;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.GeneralService;
import com.zyoolah.salesblitzpro.services.LocationService;
import com.zyoolah.salesblitzpro.utils.SunmiPrintHelper;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class CompanyCodeActivity extends AppCompatActivity {

    private TopHeaderLayout header;
    private LocationService locationService;
    private Button confirmBtn;
    private EditText companyCode;
    private ProgressBar progressBar;
    private Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_code);

        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SunmiPrintHelper.getInstance().initPrinter();

        try (SQLiteDatabase db = new DBService(this).getWritableDatabase()) {
            new DBService(this).onCreate(db);
        } catch (Exception exc) {
            SQLiteDatabase db = new DBService(this).getWritableDatabase();
            new CompanyEntity(db).createTable();
            Toast.makeText(this, "Database initialized successfully.", Toast.LENGTH_LONG).show();
        }
        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        locationService = new LocationService(this);
        handler = new Handler(this.getMainLooper());

        String code = new GeneralService(this).generateUniqueId();
        TextView tv = findViewById(R.id.device_code);
        tv.setText(code);

        companyCode = findViewById(R.id.company_code);
        progressBar = findViewById(R.id.loading_bar);

        confirmBtn = findViewById(R.id.confirm_code);

        header = findViewById(R.id.top_header);
        header.configure(false, "SalesBlitz Pro. " + getString(R.string.app_version), "Linking the device to a company.", true);

        if (new LocationService(this).isLocationPermissionGranted()) {
            confirmBtn.setVisibility(View.VISIBLE);
        }

        confirmBtn.setOnClickListener(v -> {
            confirmCode();
        });

        this.requestLocationAndProcess();
        this.moveForward();
    }

    private void requestLocationAndProcess() {
        if (!locationService.checkLocationOn()) {
            Toast.makeText(this, "Please enable location services", Toast.LENGTH_LONG).show();
            return;
        }
        locationService.requestLocationPermission(this);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LocationService.LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                confirmBtn.setVisibility(View.VISIBLE);
            } else {
                Toast.makeText(this, "Cannot continue : Location permission denied", Toast.LENGTH_LONG).show();
            }
        }
    }

    public void confirmCode() {
        if (companyCode.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter a company code", Toast.LENGTH_LONG).show();
            return;
        }

        // Show progress bar
        progressBar.setVisibility(View.VISIBLE);
        confirmBtn.setEnabled(false);

        Executor executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            boolean created = new CompanyService(this).authorizeCompany(
                Integer.parseInt(companyCode.getText().toString()),
                GeneralService.DEVICE_ID
            );

            handler.post(() -> {
                // Hide progress bar
                progressBar.setVisibility(View.GONE);
                confirmBtn.setEnabled(true);

                if (created) {
                    Toast.makeText(this, "Device linked successfully.", Toast.LENGTH_LONG).show();
                    moveForward();
                } else {
                    Toast.makeText(this, "Failed to link device. Please try again.", Toast.LENGTH_LONG).show();
                    companyCode.setText("");
                }
            });
        });
    }

    private void moveForward() {
        if (new CompanyService(this).companyExists()) {
            Intent sellerSelection = new Intent(this, SellerSelectionActivity.class);
            startActivity(sellerSelection);
            finish();
        }
    }

}