package com.ptithcm.movieproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ptithcm.movieproject.models.BookingRequest;
import com.ptithcm.movieproject.repositories.BookingRepository;
import com.ptithcm.movieproject.repositories.RepositoryCallback;
import com.ptithcm.movieproject.response.BookingResponse;
import com.ptithcm.movieproject.response.ShowtimeSeatResponse;

import java.util.List;

public class BookingViewModel extends ViewModel {

    private final BookingRepository bookingRepository;

    private final MutableLiveData<List<ShowtimeSeatResponse>> _seatMap = new MutableLiveData<>();
    public LiveData<List<ShowtimeSeatResponse>> getSeatMap() { return _seatMap; }

    private final MutableLiveData<BookingResponse> _bookingResult = new MutableLiveData<>();
    public LiveData<BookingResponse> getBookingResult() { return _bookingResult; }

    private final MutableLiveData<String> _paymentUrl = new MutableLiveData<>();
    public LiveData<String> getPaymentUrl() { return _paymentUrl; }

    private final MutableLiveData<List<BookingResponse>> _userBookings = new MutableLiveData<>();
    public LiveData<List<BookingResponse>> getUserBookings() { return _userBookings; }

    private final MutableLiveData<String> _errorState = new MutableLiveData<>();
    public LiveData<String> getErrorState() { return _errorState; }

    private final MutableLiveData<Boolean> _loadingState = new MutableLiveData<>();
    public LiveData<Boolean> getLoadingState() { return _loadingState; }

    public BookingViewModel() {
        this.bookingRepository = new BookingRepository();
    }

    public void fetchUserBookings(Long userId) {
        _loadingState.setValue(true);
        bookingRepository.getBookingsByUser(userId, new RepositoryCallback<List<BookingResponse>>() {
            @Override
            public void onSuccess(List<BookingResponse> result) {
                _loadingState.setValue(false);
                _userBookings.setValue(result);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }

    public void loadSeatMap(Long showtimeId) {
        _loadingState.setValue(true);
        bookingRepository.getSeatsByShowtime(showtimeId, new RepositoryCallback<List<ShowtimeSeatResponse>>() {
            @Override
            public void onSuccess(List<ShowtimeSeatResponse> result) {
                _loadingState.setValue(false);
                _seatMap.setValue(result);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }

    public void processBooking(Long userId, Long showtimeId, List<Long> seatIds) {
        _loadingState.setValue(true);
        BookingRequest request = new BookingRequest(userId, showtimeId, seatIds);
        bookingRepository.createBooking(request, new RepositoryCallback<BookingResponse>() {
            @Override
            public void onSuccess(BookingResponse result) {
                _loadingState.setValue(false);
                _bookingResult.setValue(result);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }

    public void addCombo(Long bookingId, Long concessionId, Integer quantity) {
        _loadingState.setValue(true);
        bookingRepository.addComboToBooking(bookingId, concessionId, quantity, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                _loadingState.setValue(false);
                // Refresh booking or invoke state complete
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }

    public void applyVoucher(Long bookingId, String code) {
        _loadingState.setValue(true);
        bookingRepository.applyPromotion(bookingId, code, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                _loadingState.setValue(false);
                // Succeed and update state
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }

    public void initiateCheckout(Long bookingId) {
        _loadingState.setValue(true);
        bookingRepository.initiatePayment(bookingId, new RepositoryCallback<String>() {
            @Override
            public void onSuccess(String result) {
                _loadingState.setValue(false);
                _paymentUrl.setValue(result);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }
}
