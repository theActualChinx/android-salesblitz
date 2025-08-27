package com.zyoolah.salesblitzpro.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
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
import com.zyoolah.salesblitzpro.services.CompanyService;
import com.zyoolah.salesblitzpro.services.HttpService;
import com.zyoolah.salesblitzpro.services.SellerService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class SellerSelectionActivity extends AppCompatActivity {

    ImageView logo;
    TextView companyName;
    Spinner seller;
    Button confirmBtn;
    ProgressBar progress;
    TopHeaderLayout header;

    Handler handler;

    List<IdNameDTO> sellers;
    IdNameDTO selectedSeller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_selection);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        moveForward();

        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        logo = findViewById(R.id.company_logo);
        companyName = findViewById(R.id.company_name);
        seller = findViewById(R.id.seller_dropdown);
        confirmBtn = findViewById(R.id.confirm_button);
        progress = findViewById(R.id.loading_bar);
        header = findViewById(R.id.top_header);

        handler = new Handler(this.getMainLooper());

        CompanyDTO company = new CompanyService(this).getCompany();
        this.logo.setImageBitmap(company.getLogo());
        this.companyName.setText(company.getName());

        header.configure(false, "Select Seller", "Choose a seller to link to this device", true);

        Executor executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            sellers = new SellerService(this).getAllSellers();
            List<String> sellerNames = new ArrayList<>();
            sellerNames.add("Select a Seller");

            handler.post(() -> {

                sellerNames.addAll(sellers.stream().map(IdNameDTO::getName).collect(Collectors.toList()));
                seller.setAdapter(new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sellerNames));
                progress.setVisibility(View.GONE);

            });
        });

        seller.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    confirmBtn.setEnabled(true);
                    selectedSeller = sellers.get(position - 1);
                } else {
                    confirmBtn.setEnabled(false);
                    selectedSeller = null;
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                confirmBtn.setEnabled(false);
                selectedSeller = null;
            }
        });

        confirmBtn.setOnClickListener(v -> {
            Executor ex = Executors.newSingleThreadExecutor();
            ex.execute(() -> {
                handler.post(() -> {
                    confirmBtn.setEnabled(false);
                    progress.setVisibility(View.VISIBLE);
                });

                boolean linked = new SellerService(this).linkToSeller(selectedSeller.getId());

                handler.post(() -> {
                    if (linked) {
                        moveForward();
                    } else {
                        confirmBtn.setEnabled(true);
                        progress.setVisibility(View.GONE);
                    }
                });
            });
        });

    }

    public void moveForward() {
        if (new SellerService(this).checkExists()) {
            Intent intent = new Intent(this, RestingActivity.class);
            startActivity(intent);
            finish();
        }
    }

}