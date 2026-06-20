package com.ptithcm.movieproject.helpers;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.ptithcm.movieproject.api.ApiClient;

public class ImageUtils {

    private static final String TAG = "ImageUtils";

    /**
     * Resolves the server-side image URL correctly.
     * If the path is a full absolute URL (http/https), keeps it.
     * If the path is a relative path (e.g., 'combo1.jpg'), prepends the server's base host URL.
     */
    public static String resolveImageUrl(String path) {
        if (path == null || path.trim().isEmpty()) {
            return "";
        }
        
        String trimmedPath = path.trim();
        
        // If it starts with http or https, it's an absolute URL, return after checking for localhost loopback
        if (trimmedPath.startsWith("http://") || trimmedPath.startsWith("https://")) {
            String baseUrl = ApiClient.getBaseUrl();
            if (baseUrl != null && (trimmedPath.contains("localhost") || trimmedPath.contains("127.0.0.1"))) {
                try {
                    java.net.URL base = new java.net.URL(baseUrl);
                    String hostPort = base.getAuthority();
                    if (hostPort != null) {
                        trimmedPath = trimmedPath.replace("localhost:8080", hostPort)
                                                 .replace("127.0.0.1:8080", hostPort)
                                                 .replace("localhost", base.getHost())
                                                 .replace("127.0.0.1", base.getHost());
                    }
                } catch (Exception e) {
                    trimmedPath = trimmedPath.replace("localhost", "10.0.2.2")
                                             .replace("127.0.0.1", "10.0.2.2");
                }
            }
            return trimmedPath;
        }
        
        // Resolve from raw folder names or default assets
        String baseUrl = ApiClient.getBaseUrl(); // e.g. "http://10.0.2.2:8080/api/v1/"
        String serverUrl = baseUrl;
        
        // Extract base server url: "http://host:port/" by removing "api/v1/" or "api/"
        if (baseUrl.contains("/api/")) {
            serverUrl = baseUrl.substring(0, baseUrl.indexOf("/api/") + 1);
        }
        
        // Ensure slashed connections
        if (!serverUrl.endsWith("/")) {
            serverUrl += "/";
        }
        
        // Handle image context prefixes
        if (trimmedPath.startsWith("/")) {
            trimmedPath = trimmedPath.substring(1);
        }
        
        // Build clear resource reference
        return serverUrl + trimmedPath;
    }

    /**
     * Loads an image URL onto an ImageView using Glide with placeholders and a debug error listener.
     */
    public static void loadImage(Context context, ImageView imageView, String rawPath, int placeholderRes, int errorRes) {
        if (context == null || imageView == null) return;
        
        String finalUrl = resolveImageUrl(rawPath);
        Log.i(TAG, "Requesting Image Load from Resolved URL: " + finalUrl);

        Glide.with(context)
                .load(finalUrl)
                .placeholder(placeholderRes)
                .error(errorRes)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        String errorMessage = (e != null) ? e.getMessage() : "Unknown GLide error";
                        Log.e(TAG, "❌ Image Load FAILED for URL {" + finalUrl + "}. Error details: " + errorMessage);
                        if (e != null) {
                            e.logRootCauses(TAG);
                            for (Throwable r : e.getRootCauses()) {
                                Log.e(TAG, "   Root cause: " + r.getMessage());
                            }
                        }
                        return false; // Let glide handle setting the error placeholder drawable
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        Log.i(TAG, "✅ Image Load SUCCESSFUL for URL {" + finalUrl + "} from source: " + dataSource.name());
                        return false; // Let glide set the resource drawable on ImageView
                    }
                })
                .into(imageView);
    }
}
