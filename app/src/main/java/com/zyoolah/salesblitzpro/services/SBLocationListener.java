package com.zyoolah.salesblitzpro.services;

public interface SBLocationListener {

    void registerListener();

    void onLocationChanged(double latitude, double longitude, double accuracy);

    void onLocationError(String errorMessage);

    void onLocationPermissionDenied();

    void onLocationSettingsUnavailable();

}
