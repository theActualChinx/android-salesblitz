package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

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
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.LocationNotifier;
import com.zyoolah.salesblitzpro.services.LocationService;
import com.zyoolah.salesblitzpro.services.SBLocationListener;
import com.zyoolah.salesblitzpro.views.LocationFetcher;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class NearMeActivity extends AppCompatActivity implements SBLocationListener {

    double latitude, longitude;
    RecyclerView theList;
    GenericListAdapter adapter;
    LocationFetcher fetcher;
    TopHeaderLayout topHeader;
    LinearLayout ll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_near_me);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        this.topHeader = findViewById(R.id.top_header);
        this.topHeader.configure(true, "Customers Near Me", "Customers within a specified radius", true);
        this.ll = findViewById(R.id.filter_container);

        theList = findViewById(R.id.recycler_view);
        theList.setLayoutManager(new LinearLayoutManager(this));
        fetcher = findViewById(R.id.location_fetcher);
        fetcher.fetchLocation();
        this.registerListener();

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                LocationNotifier.unregisterListener(NearMeActivity.this);
                finish();
            }
        });

    }

    private void theLogic() {

        Spinner radiusSpinner = findViewById(R.id.radius_filter);
        List<String> radiusOptions = List.of("Within 1 km", "Within 2 km", "Within 5 km", "Within 10 km", "Within 20 km");
        radiusSpinner.setAdapter(new ArrayAdapter<>(this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, radiusOptions));

        radiusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {

                String selectedRadius = radiusOptions.get(position);
                int radiusInMeters = Integer.parseInt(selectedRadius.split(" ")[1]) * 1000;
                displayCustomerList(radiusInMeters);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                if (adapter != null) {
                    adapter.updateItems(List.of());
                    adapter.notifyDataSetChanged();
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
        if (accuracy < LocationService.ACCURACY_IN_METERS) {
            this.latitude = latitude;
            this.longitude = longitude;
            theList.setVisibility(View.VISIBLE);
            fetcher.setVisibility(View.GONE);
            ll.setVisibility(View.VISIBLE);
            this.theLogic();
        }
    }

    private void displayCustomerList(double radiusInMeters) {

        try (SQLiteDatabase db = new DBService(NearMeActivity.this).getReadableDatabase()) {

            List<GenericListItemDTO> customers = new CustomerEntity(db).getAllCustomers().stream().map(customer -> {
                String location = customer.getGeoLocation();
                double latitude = Double.parseDouble(location.split(",")[0]);
                double longitude = Double.parseDouble(location.split(",")[1]);
                if (new LocationService(NearMeActivity.this).checkProximity(latitude, longitude, NearMeActivity.this.latitude, NearMeActivity.this.longitude, (float) radiusInMeters)) {
                    return new GenericListItemDTO(R.drawable.map_marker, customer.getName(), "Phone Number : " + customer.getPhoneNumber(), "Go", customer.getId().toString());
                } else {
                    return null;
                }
            }).filter(Objects::nonNull).collect(Collectors.toList());

            adapter = new GenericListAdapter(customers, (pos, item) -> {
                try (SQLiteDatabase theDb = new DBService(NearMeActivity.this).getReadableDatabase()) {
                    CustomerEntity.Customer customer = new CustomerEntity(theDb).getCustomerById(item.getId());
                    Uri gmmIntentUri = Uri.parse("google.navigation:q=" + customer.getGeoLocation());
                    Intent intent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                    intent.setPackage("com.google.android.apps.maps");
                    if (intent.resolveActivity(getPackageManager()) != null) {
                        startActivity(intent);
                        Toast.makeText(NearMeActivity.this, "Navigating to " + customer.getName(), Toast.LENGTH_SHORT).show();
                    } else {
                        Intent fallbackIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + customer.getGeoLocation()));
                        startActivity(fallbackIntent);
                        Toast.makeText(NearMeActivity.this, "Google Maps app not found, opening in browser", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Log.e("NearMeActivity", "Error navigating to customer location", e);
                    Toast.makeText(NearMeActivity.this, "Error navigating to customer location: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
            theList.setAdapter(adapter);
            adapter.notifyDataSetChanged();
        } catch (Exception exc) {
            exc.printStackTrace();
        }
        if (adapter.getItemCount() == 0) {
            Toast.makeText(this, "No customers found within the specified radius", Toast.LENGTH_SHORT).show();
        }
        theList.setVisibility(View.VISIBLE);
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
    protected void onDestroy() {
        super.onDestroy();
        LocationNotifier.unregisterListener(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocationNotifier.unregisterListener(this);
    }

}