package com.ptithcm.movieproject.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.ptithcm.movieproject.repositories.PaymentRepository;
import com.ptithcm.movieproject.response.ApiResponse;

public class PaymentViewModel extends AndroidViewModel {
    private final PaymentRepository repository;

    public PaymentViewModel(@NonNull Application application) {
        super(application);
        repository = new PaymentRepository(application);
    }

    public LiveData<ApiResponse<String>> initiatePayment(Long bookingId) {
        return repository.initiatePayment(bookingId);
    }

    public LiveData<ApiResponse<Void>> simulateWebhook(String transactionCode, String responseCode) {
        return repository.simulateWebhook(transactionCode, responseCode);
    }
}
