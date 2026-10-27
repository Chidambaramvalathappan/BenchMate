package com.chida.benchmate.util;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;

public class LocationHelper {

    private LocationManager locationManager;
    private Context context;
    private boolean isGpsEnabled = false;
    private boolean isNetworkEnabled = false;

    public LocationHelper(Context context) {
        this.context = context;
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        checkProviders();
    }

    public void checkProviders() {
        if (locationManager != null) {
            try {
                isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
            } catch (Exception ex) {
                isGpsEnabled = false;
            }

            try {
                isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
            } catch (Exception ex) {
                isNetworkEnabled = false;
            }
        }
    }

    public boolean isGpsAvailable() {
        return isGpsEnabled;
    }

    public boolean isNetworkAvailable() {
        return isNetworkEnabled;
    }

    public boolean isAnyProviderAvailable() {
        return isGpsEnabled || isNetworkEnabled;
    }

    public void startLocationUpdates(LocationListener listener) {
        if (locationManager == null) return;
        
        checkProviders();

        // Register for GPS if available
        if (isGpsEnabled) {
            try {
                locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        2000, // 2 seconds
                        2,    // 2 meters
                        listener
                );
            } catch (SecurityException e) {
                // Should not happen as we target API 19 and have manifest permissions
            }
        }
        
        // Register for Network if available, as fallback or for faster initial lock
        if (isNetworkEnabled) {
            try {
                locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        2000, // 2 seconds
                        2,    // 2 meters
                        listener
                );
            } catch (SecurityException e) {
                // Ignore
            }
        }
    }

    public void stopLocationUpdates(LocationListener listener) {
        if (locationManager != null) {
            try {
                locationManager.removeUpdates(listener);
            } catch (SecurityException e) {
                // Ignore
            }
        }
    }
}
