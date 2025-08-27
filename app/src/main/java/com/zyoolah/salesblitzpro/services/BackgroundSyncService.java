package com.zyoolah.salesblitzpro.services;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

import androidx.annotation.Nullable;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * A background service that periodically syncs data using SyncService
 */
public class BackgroundSyncService extends Service {

    private static final String TAG = "BackgroundSyncService";
    private static final long SYNC_INTERVAL_MINUTES = 15; // Default sync interval

    private ScheduledExecutorService scheduler;
    private PowerManager.WakeLock wakeLock;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "Background Sync Service created");

        // Create a wake lock to keep the CPU running during sync
        PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,
                "SalesBlitzPro:SyncWakeLock");

        scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.i(TAG, "Background Sync Service started");

        // Start periodic syncing
        startPeriodicSync();

        // If service is killed, restart it
        return START_STICKY;
    }

    private void startPeriodicSync() {
        // Using scheduleWithFixedDelay instead of scheduleAtFixedRate to avoid issues
        // when Android processes become cached
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                Log.i(TAG, "Starting scheduled sync...");
                wakeLock.acquire(10*60*1000L); // 10 minutes timeout

                // Run the sync operation
                SyncService syncService = new SyncService(getApplicationContext());
                syncService.syncAll();

                Log.i(TAG, "Scheduled sync initiated");
            } catch (Exception e) {
                Log.e(TAG, "Error during scheduled sync", e);
            } finally {
                if (wakeLock.isHeld()) {
                    wakeLock.release();
                }
            }
        }, 0, SYNC_INTERVAL_MINUTES, TimeUnit.MINUTES);
    }

    @Override
    public void onDestroy() {
        Log.i(TAG, "Background Sync Service being destroyed");

        // Shutdown the scheduler
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }

        // Release wake lock if it's held
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }

        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        // This service doesn't support binding
        return null;
    }

    /**
     * Utility method to start the sync service
     * @param context Application context
     */
    public static void startSync(Context context) {
        Intent intent = new Intent(context, BackgroundSyncService.class);
        context.startService(intent);
    }

    /**
     * Utility method to stop the sync service
     * @param context Application context
     */
    public static void stopSync(Context context) {
        Intent intent = new Intent(context, BackgroundSyncService.class);
        context.stopService(intent);
    }
}
