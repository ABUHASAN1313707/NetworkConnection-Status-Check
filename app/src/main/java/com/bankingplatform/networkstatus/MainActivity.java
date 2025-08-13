package com.bankingplatform.networkstatus;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Toast;

import com.bankingplatform.lowconnectivitylib.LowConnectivityManager;
import com.bankingplatform.lowconnectivitylib.NetworkChangeReceiver;

public class MainActivity extends AppCompatActivity {

    LowConnectivityManager lowConnectivityManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        lowConnectivityManager = new LowConnectivityManager(this, new NetworkChangeReceiver.ConnectivityListener() {
            @Override
            public void onNetworkAvailable() {
                Toast.makeText(MainActivity.this, "Fast Internet Connected", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNetworkLost() {
                Toast.makeText(MainActivity.this, "No Internet Connection", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onLowConnectivity() {
                Toast.makeText(MainActivity.this, "Low Internet Speed Detected", Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        lowConnectivityManager.startListening();
    }

    @Override
    protected void onPause() {
        super.onPause();
        lowConnectivityManager.stopListening();
    }
}