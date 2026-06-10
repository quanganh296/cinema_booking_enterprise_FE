package com.ptithcm.movieproject.network;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Handler;
import android.os.Looper;

public class NetworkMonitor {

    public interface NetworkStateListener {
        void onNetworkConnected();
        void onNetworkDisconnected();
    }

    private final ConnectivityManager connectivityManager;
    private final NetworkStateListener listener;
    private ConnectivityManager.NetworkCallback networkCallback;
    private boolean isConnected = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public NetworkMonitor(Context context, NetworkStateListener listener) {
        this.connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        this.listener = listener;
        this.isConnected = checkCurrentConnection();
    }

    public boolean isConnected() {
        return isConnected;
    }

    public boolean checkCurrentConnection() {
        if (connectivityManager == null) return false;
        Network activeNetwork = connectivityManager.getActiveNetwork();
        if (activeNetwork == null) return false;
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
        return capabilities != null && (
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        );
    }

    public void startMonitoring() {
        if (connectivityManager == null) return;

        NetworkRequest request = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                if (!isConnected) {
                    isConnected = true;
                    handler.post(listener::onNetworkConnected);
                }
            }

            @Override
            public void onLost(Network network) {
                if (isConnected) {
                    isConnected = false;
                    handler.post(listener::onNetworkDisconnected);
                }
            }
        };

        try {
            connectivityManager.registerNetworkCallback(request, networkCallback);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stopMonitoring() {
        if (connectivityManager != null && networkCallback != null) {
            try {
                connectivityManager.unregisterNetworkCallback(networkCallback);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
