package com.ptithcm.movieproject.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.ptithcm.movieproject.repositories.StaffRepository;
import com.ptithcm.movieproject.response.ApiResponse;

public class StaffViewModel extends AndroidViewModel {
    private final StaffRepository repository;

    public StaffViewModel(@NonNull Application application) {
        super(application);
        repository = new StaffRepository(application);
    }

    public LiveData<ApiResponse<Void>> checkInTicket(String qrCode, Long staffId) {
        return repository.checkInTicket(qrCode, staffId);
    }
}
