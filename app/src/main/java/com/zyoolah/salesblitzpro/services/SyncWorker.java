package com.zyoolah.salesblitzpro.services;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.util.concurrent.TimeUnit;

/**
 * A WorkManager Worker that performs background syncing using SyncService.
 * This is more efficient than a traditional Service as it:
 * 1. Is optimized for battery by the system
 * 2. Handles work constraints (network, battery, etc.)
 * 3. Persists and reschedules work across reboots
 * 4. Has automatic retry mechanism
 */
public class SyncWorker extends Worker {

    private static final String TAG = "SyncWorker";
    private static final String SYNC_WORK_NAME = "salesblitz_periodic_sync_work";

    public SyncWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.i(TAG, "Starting sync work...");
        try {
            // Create and execute the sync operation
            SyncService syncService = new SyncService(getApplicationContext());
            syncService.syncAll();

            Log.i(TAG, "Sync work completed successfully");
            return Result.success();
        } catch (Exception e) {
            Log.e(TAG, "Error during sync work", e);
            return Result.retry();
        }
    }

    /**
     * Schedule periodic sync with WorkManager.
     * This replaces the BackgroundSyncService's functionality.
     *
     * @param context The application context
     * @param intervalMinutes The interval in minutes between syncs
     */
    public static void schedulePeriodic(Context context, long intervalMinutes) {
        // Define work constraints
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        // Create the periodic work request
        PeriodicWorkRequest syncWorkRequest = new PeriodicWorkRequest.Builder(
                SyncWorker.class,
                intervalMinutes,
                TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build();

        // Enqueue unique periodic work
        // REPLACE = cancel any existing work and replace it with new work
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                SYNC_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                syncWorkRequest);

        Log.i(TAG, "Periodic sync scheduled every " + intervalMinutes + " minutes");
    }

    /**
     * Schedule a one-time immediate sync
     *
     * @param context The application context
     */
    public static void syncNow(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        // Create one-time work request
        androidx.work.OneTimeWorkRequest syncWorkRequest = new androidx.work.OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(constraints)
                .build();

        // Enqueue the work
        WorkManager.getInstance(context).enqueue(syncWorkRequest);

        Log.i(TAG, "One-time sync work enqueued");
    }

    /**
     * Cancel all scheduled sync work
     *
     * @param context The application context
     */
    public static void cancelWork(Context context) {
        WorkManager.getInstance(context).cancelUniqueWork(SYNC_WORK_NAME);
        Log.i(TAG, "Periodic sync work canceled");
    }
}
