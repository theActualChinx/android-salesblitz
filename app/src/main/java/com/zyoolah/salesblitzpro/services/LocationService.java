package com.zyoolah.salesblitzpro.services;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

public class LocationService {
    public static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final int REQUEST_CHECK_SETTINGS = 1002;
    private static final float DEFAULT_PROXIMITY_RADIUS = 100f; // 100 meters
    public static final float ACCURACY_IN_METERS = 16;
    private Context context;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;

    public interface LocationResultCallback {
        void onLocationResult(Location location);
        void onLocationError(String error);
    }

    public LocationService(Context context) {
        this.context = context;
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
        createLocationRequest();
    }

    private void createLocationRequest() {
        locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
                .setWaitForAccurateLocation(false)
                .setMinUpdateIntervalMillis(1000)
                .setMaxUpdateDelayMillis(10000)
                .build();
    }

    /**
     * Get precise location using FusedLocationProviderClient
     * @param callback Callback to receive location or error
     * @return LocationUpdatesHandle that can be used to stop location updates
     */
    private LocationUpdatesHandle getFineLocation(final LocationResultCallback callback) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            callback.onLocationError("Location permission not granted");
            return new LocationUpdatesHandle(null);
        }

        if (!checkLocationOn()) {
            callback.onLocationError("Location services not enabled");
            return new LocationUpdatesHandle(null);
        }

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult.getLocations().size() > 0) {
                    Location location = locationResult.getLocations().get(0);

                    // Always notify subscribers of any location update we receive
                    System.out.println("> Location update received: " + location.getLatitude() + ", " +
                                       location.getLongitude() + ", accuracy: " + location.getAccuracy());
                    LocationNotifier.notifyLocationChanged(location.getLatitude(), location.getLongitude(), location.getAccuracy());

                    // Check if the location accuracy is good enough (lower value means better accuracy)
                    if (location.getAccuracy() <= ACCURACY_IN_METERS) {
                        // Accuracy is good enough, stop location updates and return the result
                        System.out.println("> Accuracy threshold met. Stopping location updates.");
                        fusedLocationClient.removeLocationUpdates(locationCallback);
                        callback.onLocationResult(location);
                    } else {
                        // Location accuracy is not good enough, continue receiving updates
                        System.out.println("> Location accuracy not sufficient: " + location.getAccuracy() +
                                          " m (required: " + ACCURACY_IN_METERS + " m). Continuing updates...");
                    }
                } else {
                    // No locations received in this update, continue receiving updates
                }
            }
        };

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());

        // Return a handle that can be used to stop location updates
        return new LocationUpdatesHandle(locationCallback);
    }

    /**
     * A handle class that can be used to stop location updates
     */
    public class LocationUpdatesHandle {
        private LocationCallback locationCallback;

        public LocationUpdatesHandle(LocationCallback callback) {
            this.locationCallback = callback;
        }

        /**
         * Stop location updates
         * @return true if updates were stopped, false if handle was invalid
         */
        public boolean stopLocationUpdates() {
            if (locationCallback != null) {
                fusedLocationClient.removeLocationUpdates(locationCallback);
                return true;
            }
            return false;
        }

        /**
         * Check if this handle is valid
         * @return true if valid, false otherwise
         */
        public boolean isValid() {
            return locationCallback != null;
        }
    }

    /**
     * Check if device location services are enabled
     * @return true if location is enabled, false otherwise
     */
    public boolean checkLocationOn() {
        LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        return locationManager != null &&
               (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER));
    }

    /**
     * Request location permission from user
     * @param activity Activity to request permission
     */
    public void requestLocationPermission(Activity activity) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(activity,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    /**
     * Check if location permission is granted
     * @return true if location permission is granted, false otherwise
     */
    public boolean isLocationPermissionGranted() {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Check if user is within a specified radius of a target location
     * @param currentLocation User's current location
     * @param targetLocation Target location to check proximity against
     * @param radius Radius in meters to consider "near"
     * @return true if user is within the specified radius of the target
     */
    public boolean checkProximity(Location currentLocation, Location targetLocation, float radius) {
        if (currentLocation == null || targetLocation == null) {
            return false;
        }

        float distance = currentLocation.distanceTo(targetLocation);
        Log.i("NearMeActivity", "Distance to target: " + distance + " meters. Checking within radius: " + radius + " meters.");
        return distance <= radius;
    }

    /**
     * Overloaded method that uses default proximity radius
     */
    public boolean checkProximity(Location currentLocation, Location targetLocation) {
        return checkProximity(currentLocation, targetLocation, DEFAULT_PROXIMITY_RADIUS);
    }

    /**
     * Check proximity using latitude and longitude values
     */
    public boolean checkProximity(double currentLat, double currentLng,
                                 double targetLat, double targetLng,
                                 float radius) {
        Location currentLocation = new Location("current");
        currentLocation.setLatitude(currentLat);
        currentLocation.setLongitude(currentLng);

        Location targetLocation = new Location("target");
        targetLocation.setLatitude(targetLat);
        targetLocation.setLongitude(targetLng);

        return checkProximity(currentLocation, targetLocation, radius);
    }

    public LocationUpdatesHandle getCurrentLocation() {
        return getFineLocation(new LocationResultCallback() {
            @Override
            public void onLocationResult(Location location) {
                if (location == null) {
                    LocationNotifier.notifyLocationError("Failed to retrieve location");
                    return;
                }
                System.out.println("> Current location: " + location.getLatitude() + ", " + location.getLongitude() + ", accuracy: " + location.getAccuracy());
                LocationNotifier.notifyLocationChanged(location.getLatitude(), location.getLongitude(), location.getAccuracy());
            }

            @Override
            public void onLocationError(String error) {
                System.err.println("Location error: " + error);
                LocationNotifier.notifyLocationError(error);
            }
        });
    }
}
