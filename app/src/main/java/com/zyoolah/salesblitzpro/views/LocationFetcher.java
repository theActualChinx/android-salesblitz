package com.zyoolah.salesblitzpro.views;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.services.LocationNotifier;
import com.zyoolah.salesblitzpro.services.LocationService;
import com.zyoolah.salesblitzpro.services.SBLocationListener;

public class LocationFetcher extends LinearLayout implements SBLocationListener {

    LinearLayout loading, success, error, off;
    TextView coordinatesText;
    Context context;

    public LocationFetcher(Context context) {
        super(context);
        init(context);
    }

    public LocationFetcher(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public LocationFetcher(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public LocationFetcher(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) {
        this.context = context;
        LayoutInflater.from(context).inflate(R.layout.location_determination, this, true);
        loading = findViewById(R.id.location_loading);
        success = findViewById(R.id.location_success);
        error = findViewById(R.id.location_error);
        off = findViewById(R.id.location_off);

        coordinatesText = findViewById(R.id.coordinates_text);

        loading.setVisibility(View.VISIBLE);
        success.setVisibility(View.GONE);
        error.setVisibility(View.GONE);
        off.setVisibility(View.GONE);

        registerListener();
    }

    public LocationService.LocationUpdatesHandle fetchLocation() {
        LocationService locationService = new LocationService(getContext());
        if (locationService.checkLocationOn()) {
            return locationService.getCurrentLocation();
        } else {
            this.off.setVisibility(View.VISIBLE);
            this.loading.setVisibility(View.GONE);
        }
        return null;
    }

    @Override
    public void registerListener() {
        LocationNotifier.registerListener(this);
    }

    @Override
    public void onLocationChanged(double latitude, double longitude, double accuracy) {

        if (accuracy <= LocationService.ACCURACY_IN_METERS) {
            this.loading.setVisibility(View.GONE);
            this.success.setVisibility(View.VISIBLE);
            this.off.setVisibility(View.GONE);
            this.error.setVisibility(View.GONE);
            coordinatesText.setText(String.format("Coordinates : %.6f, %.6f", latitude, longitude));
        }
    }

    @Override
    public void onLocationError(String errorMessage) {
        this.loading.setVisibility(View.GONE);
        this.success.setVisibility(View.GONE);
        this.off.setVisibility(View.GONE);
        this.error.setVisibility(View.VISIBLE);

        Toast.makeText(context, "Error fetching location: " + errorMessage, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onLocationPermissionDenied() {
        this.loading.setVisibility(View.GONE);
        this.success.setVisibility(View.GONE);
        this.off.setVisibility(View.VISIBLE);
        this.error.setVisibility(View.GONE);
        Toast.makeText(context, "Location permission denied. Please enable location permissions in settings.", Toast.LENGTH_LONG).show();
    }

    @Override
    public void onLocationSettingsUnavailable() {
        this.loading.setVisibility(View.GONE);
        this.success.setVisibility(View.GONE);
        this.off.setVisibility(View.GONE);
        this.error.setVisibility(View.VISIBLE);
        Toast.makeText(context, "Location settings are unavailable. Please enable location services.", Toast.LENGTH_LONG).show();
    }
}
