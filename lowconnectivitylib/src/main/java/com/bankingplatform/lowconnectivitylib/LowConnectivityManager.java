package com.bankingplatform.lowconnectivitylib;


import android.content.Context;
import android.content.IntentFilter;
import android.net.ConnectivityManager;

public class LowConnectivityManager {

    private final Context context;
    private final NetworkChangeReceiver receiver;

    public LowConnectivityManager(Context context, NetworkChangeReceiver.ConnectivityListener listener) {
        this.context = context;
        this.receiver = new NetworkChangeReceiver(listener);
    }

    public void startListening() {
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        context.registerReceiver(receiver, filter);
    }

    public void stopListening() {
        try {
            context.unregisterReceiver(receiver);
        } catch (IllegalArgumentException ignored) {}
    }
}

