package com.ptithcm.movieproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ptithcm.movieproject.models.LoginRequest;
import com.ptithcm.movieproject.models.RegisterRequest;
import com.ptithcm.movieproject.repositories.AuthRepository;
import com.ptithcm.movieproject.repositories.RepositoryCallback;
import com.ptithcm.movieproject.response.LoginResponse;

public class AuthViewModel extends ViewModel {

    private final AuthRepository authRepository;

    private final MutableLiveData<LoginResponse> _loginResult = new MutableLiveData<>();
    public LiveData<LoginResponse> getLoginResult() { return _loginResult; }

    private final MutableLiveData<Boolean> _registerResult = new MutableLiveData<>();
    public LiveData<Boolean> getRegisterResult() { return _registerResult; }

    private final MutableLiveData<String> _errorState = new MutableLiveData<>();
    public LiveData<String> getErrorState() { return _errorState; }

    private final MutableLiveData<Boolean> _loadingState = new MutableLiveData<>();
    public LiveData<Boolean> getLoadingState() { return _loadingState; }

    public AuthViewModel() {
        this.authRepository = new AuthRepository();
    }

    public void login(String email, String password) {
        _loadingState.setValue(true);
        LoginRequest request = new LoginRequest(email, password);
        authRepository.login(request, new RepositoryCallback<LoginResponse>() {
            @Override
            public void onSuccess(LoginResponse result) {
                _loadingState.setValue(false);
                _loginResult.setValue(result);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }

    public void register(String fullName, String email, String password, String phone) {
        _loadingState.setValue(true);
        RegisterRequest request = new RegisterRequest(fullName, email, password, phone);
        authRepository.register(request, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                _loadingState.setValue(false);
                _registerResult.setValue(true);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }

    public void logout(String refreshToken) {
        _loadingState.setValue(true);
        authRepository.logout(refreshToken, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                _loadingState.setValue(false);
                _loginResult.setValue(null);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _loginResult.setValue(null);
            }
        });
    }

    public void clearErrors() {
        _errorState.setValue(null);
    }
}
