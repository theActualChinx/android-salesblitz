package com.zyoolah.salesblitzpro.services;

import java.util.EventListener;

public interface SBSyncCompletionListener extends EventListener {

    void registerListener();

    void onSyncCompleted(boolean success);

}
