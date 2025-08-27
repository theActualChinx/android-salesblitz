package com.zyoolah.salesblitzpro.services;

import java.util.ArrayList;
import java.util.List;

public class SyncCompletionNotifier {

    private static List<SBSyncCompletionListener> listeners = new ArrayList<>();

    public void registerListener(SBSyncCompletionListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void notifySyncCompleted(boolean success) {
        for (SBSyncCompletionListener listener : listeners) {
            listener.onSyncCompleted(success);
        }
    }

    public void unregisterListener(SBSyncCompletionListener listener) {
        listeners.remove(listener);
    }

}
