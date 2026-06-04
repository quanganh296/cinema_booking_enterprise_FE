package com.ptithcm.movieproject.storage;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.ptithcm.movieproject.response.BookingResponse;

public class BookingPreferences {
    private static final String PREF_NAME = "ActiveBookingPrefs";
    private static final String KEY_ACTIVE_BOOKING = "active_booking";
    private final SharedPreferences sharedPreferences;
    private final Gson gson;
    private static BookingPreferences instance;

    private BookingPreferences(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public static synchronized BookingPreferences getInstance(Context context) {
        if (instance == null) {
            instance = new BookingPreferences(context);
        }
        return instance;
    }

    public void saveActiveBooking(BookingResponse booking) {
        String json = gson.toJson(booking);
        sharedPreferences.edit().putString(KEY_ACTIVE_BOOKING, json).apply();
    }

    public BookingResponse getActiveBooking() {
        String json = sharedPreferences.getString(KEY_ACTIVE_BOOKING, null);
        if (json == null) return null;
        return gson.fromJson(json, BookingResponse.class);
    }

    public void clearActiveBooking() {
        sharedPreferences.edit().remove(KEY_ACTIVE_BOOKING).apply();
    }
}
