package com.ptithcm.movieproject.api;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.ptithcm.movieproject.LoginActivity;
import com.ptithcm.movieproject.models.RefreshTokenRequest;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.LoginResponse;
import com.ptithcm.movieproject.storage.TokenManager;
import java.io.IOException;
import okhttp3.Authenticator;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;
import retrofit2.Call;

public class AuthAuthenticator implements Authenticator {
    private static final String TAG = "AuthAuthenticator";
    private Context context;
    private TokenManager tokenManager;

    public AuthAuthenticator(Context context, TokenManager tokenManager) {
        this.context = context.getApplicationContext();
        this.tokenManager = tokenManager;
    }

    @Override
    public Request authenticate(Route route, Response response) throws IOException {
        Log.d(TAG, "authenticate: 401 Unauthorized caught!");
        
        // Prevent infinite loop if refresh token call itself fails with 401
        if (response.request().url().encodedPath().contains("auth/refresh")) {
            Log.e(TAG, "authenticate: Refresh token endpoint returned 401. Giving up.");
            return null;
        }

        synchronized (this) {
            String currentAccessToken = tokenManager.getAccessToken();
            String refreshToken = tokenManager.getRefreshToken();

            if (refreshToken == null) {
                Log.e(TAG, "authenticate: Refresh token is null. Redirecting to Login.");
                clearTokensAndRedirectToLogin();
                return null;
            }

            // If another request has already refreshed the token, retry this request with the new token
            String authHeader = response.request().header("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String requestToken = authHeader.substring(7);
                if (currentAccessToken != null && !requestToken.equals(currentAccessToken)) {
                    Log.d(TAG, "authenticate: Token already refreshed by another thread. Retrying with new token.");
                    return response.request().newBuilder()
                            .header("Authorization", "Bearer " + currentAccessToken)
                            .build();
                }
            }

            Log.d(TAG, "authenticate: Initiating synchronous token refresh call...");
            AuthApi authApi = ApiClient.getRawAuthApi(context);
            Call<ApiResponse<LoginResponse>> call = authApi.refresh(new RefreshTokenRequest(refreshToken));
            
            try {
                retrofit2.Response<ApiResponse<LoginResponse>> refreshResponse = call.execute();
                if (refreshResponse.isSuccessful() && refreshResponse.body() != null) {
                    ApiResponse<LoginResponse> apiResponse = refreshResponse.body();
                    if (apiResponse.success && apiResponse.data != null) {
                        String newAccessToken = apiResponse.data.accessToken;
                        String newRefreshToken = apiResponse.data.refreshToken;
                        
                        Log.d(TAG, "authenticate: Token refresh success! Saving tokens...");
                        tokenManager.saveTokens(newAccessToken, newRefreshToken);
                        
                        return response.request().newBuilder()
                                .header("Authorization", "Bearer " + newAccessToken)
                                .build();
                    }
                }
                
                Log.e(TAG, "authenticate: Token refresh failed. Status code: " + refreshResponse.code());
                clearTokensAndRedirectToLogin();
                return null;
            } catch (IOException e) {
                Log.e(TAG, "authenticate: Network error during token refresh", e);
                clearTokensAndRedirectToLogin();
                return null;
            }
        }
    }

    private void clearTokensAndRedirectToLogin() {
        tokenManager.clearTokens();
        Intent intent = new Intent(context, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }
}
