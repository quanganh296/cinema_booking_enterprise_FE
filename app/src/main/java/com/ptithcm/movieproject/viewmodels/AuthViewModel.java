package com.ptithcm.movieproject.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.ptithcm.movieproject.models.LoginRequest;
import com.ptithcm.movieproject.models.RegisterRequest;
import com.ptithcm.movieproject.models.RefreshTokenRequest;
import com.ptithcm.movieproject.repositories.AuthRepository;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.LoginResponse;

public class AuthViewModel extends AndroidViewModel {
    private final AuthRepository authRepository;

    public AuthViewModel(@NonNull Application application) {
        super(application);
        authRepository = new AuthRepository(application);
    }

    public LiveData<ApiResponse<LoginResponse>> login(String email, String password) {
        return authRepository.login(new LoginRequest(email, password));
    }

    public LiveData<ApiResponse<Void>> register(String fullName, String email, String phone, String password) {
        return authRepository.register(new RegisterRequest(fullName, email, phone, password));
    }

    public LiveData<ApiResponse<Void>> logout(String refreshToken) {
        return authRepository.logout(new RefreshTokenRequest(refreshToken));
    }
}
