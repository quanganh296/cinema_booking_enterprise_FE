package com.ptithcm.movieproject.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.ptithcm.movieproject.models.Combo;
import com.ptithcm.movieproject.repositories.ConcessionPromotionRepository;
import com.ptithcm.movieproject.response.ApiResponse;
import java.util.List;

public class ConcessionPromotionViewModel extends AndroidViewModel {
    private final ConcessionPromotionRepository repository;

    public ConcessionPromotionViewModel(@NonNull Application application) {
        super(application);
        repository = new ConcessionPromotionRepository(application);
    }

    public LiveData<List<Combo>> getCombos() {
        return repository.getCombos();
    }

    public LiveData<ApiResponse<Void>> addComboToBooking(Long bookingId, Long concessionId, int quantity) {
        return repository.addComboToBooking(bookingId, concessionId, quantity);
    }

    public LiveData<ApiResponse<Void>> applyPromotion(Long bookingId, String code) {
        return repository.applyPromotion(bookingId, code);
    }
}
