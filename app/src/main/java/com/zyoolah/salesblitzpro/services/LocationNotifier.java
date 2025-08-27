package com.zyoolah.salesblitzpro.services;

import java.util.ArrayList;
import java.util.List;

public class LocationNotifier {

    public static List<SBLocationListener> listeners = new ArrayList<>();

    public static void registerListener(SBLocationListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static void unregisterListener(SBLocationListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public static void notifyLocationChanged(double latitude, double longitude, double accuracy) {
        for (SBLocationListener listener : listeners) {
            listener.onLocationChanged(latitude, longitude, accuracy);
        }
    }

    public static void notifyLocationError(String errorMessage) {
        for (SBLocationListener listener : listeners) {
            System.err.println("Location error: " + errorMessage);
            listener.onLocationError(errorMessage);
        }
    }

    public static void notifyLocationPermissionDenied() {
        for (SBLocationListener listener : listeners) {
            listener.onLocationPermissionDenied();
        }
    }

    public static void notifyLocationSettingsUnavailable() {
        for (SBLocationListener listener : listeners) {
            listener.onLocationSettingsUnavailable();
        }
    }

}
