package com.bankingplatform.lowconnectivitylib;



import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;


import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;

public class NetworkChangeReceiver extends BroadcastReceiver {

    public interface ConnectivityListener {
        void onNetworkAvailable();
        void onNetworkLost();
        void onLowConnectivity();
    }

    private final ConnectivityListener listener;

    public NetworkChangeReceiver(ConnectivityListener listener) {
        this.listener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (isConnected(context)) {
            // Test real speed with ping
            new PingTestTask(listener).execute("8.8.8.8");
        } else {
            listener.onNetworkLost();
        }
    }

    private boolean isConnected(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
            return nc != null && (
                    nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                            nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                            nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            );
        } else {
            NetworkInfo ni = cm.getActiveNetworkInfo();
            return ni != null && ni.isConnected();
        }
    }

    /**
     * Async task to check actual ping speed
     */
    private static class PingTestTask extends AsyncTask<String, Void, Long> {

        private final ConnectivityListener listener;

        PingTestTask(ConnectivityListener listener) {
            this.listener = listener;
        }

        @Override
        protected Long doInBackground(String... params) {
            String host = params[0];
            long startTime, endTime;
            try {
                startTime = System.currentTimeMillis();
                Process p = Runtime.getRuntime().exec("/system/bin/ping -c 1 " + host);
                int status = p.waitFor();
                endTime = System.currentTimeMillis();

                if (status == 0) {
                    return endTime - startTime; // Latency in ms
                } else {
                    return -1L; // Ping failed
                }
            } catch (Exception e) {
                e.printStackTrace();
                return -1L;
            }
        }

        @Override
        protected void onPostExecute(Long latency) {
            if (latency == -1L) {
                listener.onLowConnectivity();
            } else if (latency > 300) { // More than 300ms = slow
                listener.onLowConnectivity();
            } else {
                listener.onNetworkAvailable();
            }
        }
    }
}

