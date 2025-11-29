package com.zyoolah.salesblitzpro.services;

import java.util.concurrent.CopyOnWriteArrayList;

public class SyncCompletionNotifier {

    private static final CopyOnWriteArrayList<SBSyncCompletionListener> listeners = new CopyOnWriteArrayList<>();

    public synchronized void registerListener(SBSyncCompletionListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void notifySyncCompleted(boolean success) {
        for (SBSyncCompletionListener listener : listeners) {
            try {
                listener.onSyncCompleted(success);
            } catch (Exception e) {
                // Log but don't let one listener failure affect others
                android.util.Log.e("SyncCompletionNotifier", "Error notifying listener", e);
            }
        }
    }

    public synchronized void unregisterListener(SBSyncCompletionListener listener) {
        listeners.remove(listener);
    }

}
