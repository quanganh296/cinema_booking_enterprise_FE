package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;

public class ShowtimeSelectionFragment extends Fragment {

    private MainActivity activity;
    private java.util.List<com.ptithcm.movieproject.response.CinemaResponse> cinemasList = new java.util.ArrayList<>();
    private Long selectedCinemaId = -1L; // -1L for All Cinemas

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        activity = (MainActivity) getActivity();
        if (activity != null) {
            View view = activity.getTabShowtimeSelectionView();
            if (view != null) {
                if (view.getParent() != null) {
                    ((ViewGroup) view.getParent()).removeView(view);
                }
                return view;
            }
        }
        return new View(getContext());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (activity == null) return;

        Bundle args = getArguments();
        view.setVisibility(View.VISIBLE);
        
        String movieTitle = args != null ? args.getString("movie_title", "") : "";
        if (movieTitle.isEmpty()) {
            movieTitle = activity.bookingMovieTitle;
        } else {
            activity.bookingMovieTitle = movieTitle;
        }
        final String finalMovieTitle = movieTitle;
        
        TextView movieTitleTv = view.findViewById(R.id.tv_showtime_movie_title);
        if (movieTitleTv != null) movieTitleTv.setText(movieTitle);
        
        ImageView posterImg = view.findViewById(R.id.img_showtime_movie_poster);
        if (posterImg != null) {
            String posterUrl = activity.getPosterUrlFlexible(movieTitle);
            if (posterUrl != null && !posterUrl.isEmpty()) {
                com.bumptech.glide.Glide.with(this)
                    .load(posterUrl)
                    .placeholder(R.drawable.ic_ticket)
                    .error(R.drawable.ic_ticket)
                    .into(posterImg);
            } else {
                posterImg.setImageResource(R.drawable.ic_ticket);
            }
        }
        
        android.widget.ImageButton backBtn = view.findViewById(R.id.btn_showtime_back);
        if (backBtn != null) {
            backBtn.setOnClickListener(v -> {
                com.ptithcm.movieproject.fragments.ItemDetailFragment detailsFrag = new com.ptithcm.movieproject.fragments.ItemDetailFragment();
                Bundle bundle = new Bundle();
                bundle.putString("title", args != null ? args.getString("movie_title", finalMovieTitle) : finalMovieTitle);
                bundle.putString("summary", args != null ? args.getString("movie_summary", "") : "");
                bundle.putString("genre", args != null ? args.getString("movie_genre", "") : "");
                bundle.putString("details", args != null ? args.getString("movie_details", "") : "");
                bundle.putString("type", args != null ? args.getString("movie_type", "NOW_SHOWING") : "NOW_SHOWING");
                detailsFrag.setArguments(bundle);
                activity.navigateTo(detailsFrag, false);
            });
        }
        
        // Load Cinemas list and populate horizontal selection container
        LinearLayout cinemasContainer = view.findViewById(R.id.layout_showtime_cinemas_container);
        if (cinemasContainer != null) {
            cinemasContainer.removeAllViews();
            com.ptithcm.movieproject.api.ApiClient.getInstance().getApi()
                .getAllCinemas()
                .enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<java.util.List<com.ptithcm.movieproject.response.CinemaResponse>>>() {
                    @Override
                    public void onResponse(
                        retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<java.util.List<com.ptithcm.movieproject.response.CinemaResponse>>> call,
                        retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<java.util.List<com.ptithcm.movieproject.response.CinemaResponse>>> response
                    ) {
                        if (getContext() == null || activity == null) return;
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            java.util.List<com.ptithcm.movieproject.response.CinemaResponse> list = response.body().getData();
                            if (list != null) {
                                cinemasList.clear();
                                cinemasList.addAll(list);
                            }
                        }
                        renderCinemasSelectionCards(cinemasContainer, view);
                    }

                    @Override
                    public void onFailure(
                        retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<java.util.List<com.ptithcm.movieproject.response.CinemaResponse>>> call,
                        Throwable t
                    ) {
                        if (getContext() == null || activity == null) return;
                        renderCinemasSelectionCards(cinemasContainer, view);
                    }
                });
        }
        
        LinearLayout datesContainer = view.findViewById(R.id.layout_showtime_dates_container);
        if (datesContainer != null) {
            datesContainer.removeAllViews();
            
            java.util.Calendar cal = java.util.Calendar.getInstance();
            java.text.SimpleDateFormat apiDateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
            final String[] selectedDateStr = {""};
            final String[] selectedTimeStr = {""};
            
            MaterialButton proceedBtn = view.findViewById(R.id.btn_showtime_proceed);
            if (proceedBtn != null) {
                proceedBtn.setEnabled(false);
                proceedBtn.setAlpha(0.5f);
            }
            
            LinearLayout clocksContainer = view.findViewById(R.id.layout_showtime_clocks_container);
            
            for (int i = 0; i < 7; i++) {
                final int dayOffset = i;
                java.util.Date date = cal.getTime();
                final String apiDateString = apiDateFormat.format(date);
                
                // Keep standard locale formatting based on app configuration
                java.text.SimpleDateFormat dayFormat = new java.text.SimpleDateFormat("EEEE", activity.isEnglishActive ? java.util.Locale.ENGLISH : new java.util.Locale("vi"));
                java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd/MM", activity.isEnglishActive ? java.util.Locale.ENGLISH : new java.util.Locale("vi"));
                java.text.SimpleDateFormat fullDateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy", activity.isEnglishActive ? java.util.Locale.ENGLISH : new java.util.Locale("vi"));
                
                String dayName = dayFormat.format(date);
                String dateStr = dateFormat.format(date);
                final String fullDateString = fullDateFormat.format(date);
                
                if (dayName.length() > 0) {
                    dayName = dayName.substring(0, 1).toUpperCase() + dayName.substring(1);
                }
                
                // Show clean relative names visually on the selection cards
                String displayDayName = dayName;
                if (dayOffset == 0) {
                    displayDayName = activity.isEnglishActive ? "Today" : "Hôm nay";
                } else if (dayOffset == 1) {
                    displayDayName = activity.isEnglishActive ? "Tomorrow" : "Ngày mai";
                }
                
                MaterialCardView dateCard = new MaterialCardView(getContext());
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    (int) (90 * getResources().getDisplayMetrics().density),
                    LinearLayout.LayoutParams.WRAP_CONTENT
                );
                lp.setMargins(0, 0, (int) (12 * getResources().getDisplayMetrics().density), 0);
                dateCard.setLayoutParams(lp);
                dateCard.setCardBackgroundColor(Color.parseColor("#1B1D2C"));
                dateCard.setStrokeColor(Color.parseColor("#2E303A"));
                dateCard.setStrokeWidth((int) (1 * getResources().getDisplayMetrics().density));
                dateCard.setRadius((float) (12 * getResources().getDisplayMetrics().density));
                dateCard.setClickable(true);
                dateCard.setFocusable(true);
                
                LinearLayout cardInner = new LinearLayout(getContext());
                cardInner.setOrientation(LinearLayout.VERTICAL);
                cardInner.setGravity(android.view.Gravity.CENTER);
                cardInner.setPadding(12, 16, 12, 16);
                
                TextView tvDay = new TextView(getContext());
                tvDay.setText(displayDayName);
                tvDay.setTextColor(Color.parseColor("#94A3B8"));
                tvDay.setTextSize(11);
                tvDay.setTypeface(null, android.graphics.Typeface.BOLD);
                
                // Capitalize or format display date beautifully
                TextView tvDate = new TextView(getContext());
                tvDate.setText(dateStr);
                tvDate.setTextColor(Color.WHITE);
                tvDate.setTextSize(16);
                tvDate.setTypeface(null, android.graphics.Typeface.BOLD);
                tvDate.setPadding(0, 4, 0, 0);
                
                cardInner.addView(tvDay);
                cardInner.addView(tvDate);
                dateCard.addView(cardInner);
                
                dateCard.setTag(dateStr);
                
                final String fDayName = dayName;
                final String fDateStr = dateStr;
                final String fFullDateStr = fullDateString;
                dateCard.setOnClickListener(v -> {
                    for (int c = 0; c < datesContainer.getChildCount(); c++) {
                        View child = datesContainer.getChildAt(c);
                        if (child instanceof MaterialCardView) {
                            ((MaterialCardView) child).setCardBackgroundColor(Color.parseColor("#1B1D2C"));
                            ((MaterialCardView) child).setStrokeColor(Color.parseColor("#2E303A"));
                            LinearLayout inner = (LinearLayout) ((MaterialCardView) child).getChildAt(0);
                            ((TextView) inner.getChildAt(0)).setTextColor(Color.parseColor("#94A3B8"));
                            ((TextView) inner.getChildAt(1)).setTextColor(Color.WHITE);
                        }
                    }
                    
                    dateCard.setCardBackgroundColor(Color.parseColor("#E11D48"));
                    dateCard.setStrokeColor(Color.parseColor("#E11D48"));
                    tvDay.setTextColor(Color.parseColor("#FCA5A5"));
                    tvDate.setTextColor(Color.WHITE);
                    
                    // Store the absolute, persistent day & date in selectedDateStr (e.g., "Thứ Năm, 18/06/2026")
                    selectedDateStr[0] = fDayName + ", " + fFullDateStr;
                    selectedTimeStr[0] = "";
                    if (proceedBtn != null) {
                        proceedBtn.setEnabled(false);
                        proceedBtn.setAlpha(0.5f);
                    }
                    
                    loadShowtimesFromApi(clocksContainer, finalMovieTitle, apiDateString, selectedDateStr[0], selectedTimeStr, proceedBtn);
                });
                
                datesContainer.addView(dateCard);
                
                if (i == 0) {
                    dateCard.performClick();
                }
                
                cal.add(java.util.Calendar.DATE, 1);
            }
        }
    }

    private void renderCinemasSelectionCards(LinearLayout container, View root) {
        if (container == null || getContext() == null) return;
        container.removeAllViews();
        
        float density = getResources().getDisplayMetrics().density;
        
        com.ptithcm.movieproject.response.CinemaResponse allCinemasOpt = new com.ptithcm.movieproject.response.CinemaResponse();
        allCinemasOpt.setId(-1L);
        allCinemasOpt.setName(activity.isEnglishActive ? "All Cinemas" : "Tất cả rạp");
        
        java.util.List<com.ptithcm.movieproject.response.CinemaResponse> items = new java.util.ArrayList<>();
        items.add(allCinemasOpt);
        items.addAll(cinemasList);
        
        for (com.ptithcm.movieproject.response.CinemaResponse c : items) {
            MaterialCardView card = new MaterialCardView(getContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, (int) (12 * density), 0);
            card.setLayoutParams(lp);
            card.setRadius(10 * density);
            card.setStrokeWidth((int) (1 * density));
            
            boolean isSelected = c.getId().equals(selectedCinemaId);
            if (isSelected) {
                card.setCardBackgroundColor(Color.parseColor("#E11D48"));
                card.setStrokeColor(Color.parseColor("#E11D48"));
            } else {
                card.setCardBackgroundColor(Color.parseColor("#1B1D2C"));
                card.setStrokeColor(Color.parseColor("#2E303A"));
            }
            
            TextView tvName = new TextView(getContext());
            tvName.setText(c.getName());
            tvName.setTextSize(12);
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);
            tvName.setPadding((int)(16 * density), (int)(12 * density), (int)(16 * density), (int)(12 * density));
            if (isSelected) {
                tvName.setTextColor(Color.WHITE);
            } else {
                tvName.setTextColor(Color.parseColor("#94A3B8"));
            }
            card.addView(tvName);
            
            card.setOnClickListener(v -> {
                selectedCinemaId = c.getId();
                renderCinemasSelectionCards(container, root);
                
                LinearLayout datesContainer = root.findViewById(R.id.layout_showtime_dates_container);
                if (datesContainer != null) {
                    for (int i = 0; i < datesContainer.getChildCount(); i++) {
                        View child = datesContainer.getChildAt(i);
                        if (child instanceof MaterialCardView) {
                            if (((MaterialCardView) child).getCardBackgroundColor().getDefaultColor() == Color.parseColor("#E11D48")) {
                                child.performClick();
                                break;
                            }
                        }
                    }
                }
            });
            
            container.addView(card);
        }
    }

    private Object[] getRoomAndCinemaInfo(long roomId) {
        long currentOffset = 0;
        for (com.ptithcm.movieproject.response.CinemaResponse c : cinemasList) {
            int rCount = c.getRoomCount() != null ? c.getRoomCount() : 6;
            if (roomId > currentOffset && roomId <= currentOffset + rCount) {
                long roomNum = roomId - currentOffset;
                String roomName = activity.isEnglishActive ? "Screen 0" + roomNum : "Phòng chiếu 0" + roomNum;
                return new Object[] { c.getName(), roomName, c.getId() };
            }
            currentOffset += rCount;
        }
        long fallbackCinemaIndex = ((roomId - 1) % (cinemasList.isEmpty() ? 3 : cinemasList.size()));
        com.ptithcm.movieproject.response.CinemaResponse fallbackCinema = cinemasList.isEmpty() ? null : cinemasList.get((int)fallbackCinemaIndex);
        String cName = fallbackCinema != null ? fallbackCinema.getName() : "National Cinema Center";
        Long cId = fallbackCinema != null ? fallbackCinema.getId() : 1L;
        long rNum = ((roomId - 1) % 6) + 1;
        String rName = activity.isEnglishActive ? "Screen 0" + rNum : "Phòng chiếu 0" + rNum;
        return new Object[] { cName, rName, cId };
    }

    private void loadShowtimesFromApi(LinearLayout clocksContainer, String movieTitle, String apiDate, String selectedDate, final String[] selectedTimeStr, final Button proceedBtn) {
        if (clocksContainer == null) return;
        clocksContainer.removeAllViews();

        long movieId = -1L;
        if (activity != null && activity.movieResponseDTOList != null) {
            for (com.ptithcm.movieproject.response.MovieResponseDTO dto : activity.movieResponseDTOList) {
                if (dto.getTitle() != null && dto.getTitle().equalsIgnoreCase(movieTitle)) {
                    movieId = dto.getId();
                    break;
                }
            }
        }

        if (movieId == -1L) {
            showEmptyShowtimesMsg(clocksContainer, "Movie not found");
            return;
        }

        TextView tvStatus = new TextView(getContext());
        tvStatus.setText(activity.isEnglishActive ? "Loading schedules..." : "Đang tải lịch chiếu từ database...");
        tvStatus.setTextColor(Color.parseColor("#94A3B8"));
        tvStatus.setTextSize(13);
        tvStatus.setGravity(android.view.Gravity.CENTER);
        tvStatus.setPadding(0, 32, 0, 32);
        clocksContainer.addView(tvStatus);

        com.ptithcm.movieproject.api.ApiClient.getInstance().getApi()
            .getShowtimesByMovie(movieId, apiDate)
            .enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<java.util.List<Object>>>() {
                @Override
                public void onResponse(
                    retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<java.util.List<Object>>> call,
                    retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<java.util.List<Object>>> response
                ) {
                    if (activity == null || getContext() == null) return;
                    clocksContainer.removeAllViews();

                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        java.util.List<Object> data = response.body().getData();
                        if (data != null && !data.isEmpty()) {
                            java.util.Map<String, java.util.List<com.ptithcm.movieproject.response.ShowtimeResponse>> groupedByCinema = new java.util.LinkedHashMap<>();
                            com.google.gson.Gson gson = new com.google.gson.Gson();

                            for (Object obj : data) {
                                try {
                                    String json = gson.toJson(obj);
                                    com.ptithcm.movieproject.response.ShowtimeResponse sr = gson.fromJson(json, com.ptithcm.movieproject.response.ShowtimeResponse.class);
                                    if (sr != null && sr.getStartTime() != null) {
                                        Object[] info = getRoomAndCinemaInfo(sr.getRoomId());
                                        String cinemaName = (String) info[0];
                                        Long cinemaId = (Long) info[2];
                                        
                                        if (selectedCinemaId != -1L && !cinemaId.equals(selectedCinemaId)) {
                                            continue;
                                        }
                                        
                                        if (!groupedByCinema.containsKey(cinemaName)) {
                                            groupedByCinema.put(cinemaName, new java.util.ArrayList<>());
                                        }
                                        groupedByCinema.get(cinemaName).add(sr);
                                    }
                                } catch (Exception ex) {
                                    ex.printStackTrace();
                                }
                            }

                            renderGroupedCinemaShowtimes(clocksContainer, groupedByCinema, selectedDate, selectedTimeStr, proceedBtn);
                        } else {
                            showEmptyShowtimesMsg(clocksContainer, null);
                        }
                    } else {
                        showEmptyShowtimesMsg(clocksContainer, "API Error: " + response.code());
                    }
                }

                @Override
                public void onFailure(
                    retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<java.util.List<Object>>> call,
                    Throwable t
                ) {
                    if (activity == null || getContext() == null) return;
                    clocksContainer.removeAllViews();
                    showEmptyShowtimesMsg(clocksContainer, "Connect Error: " + t.getLocalizedMessage());
                }
            });
    }

    private void renderGroupedCinemaShowtimes(
        LinearLayout clocksContainer,
        java.util.Map<String, java.util.List<com.ptithcm.movieproject.response.ShowtimeResponse>> groupedByCinema,
        String selectedDate,
        final String[] selectedTimeStr,
        final Button proceedBtn
    ) {
        if (clocksContainer == null) return;
        clocksContainer.removeAllViews();

        float density = getResources().getDisplayMetrics().density;

        if (groupedByCinema.isEmpty()) {
            showEmptyShowtimesMsg(clocksContainer, activity.isEnglishActive ? "No matching showtimes for this cinema." : "Không có suất chiếu nào phù hợp tại rạp này.");
            return;
        }

        final java.util.List<MaterialCardView> allHourCards = new java.util.ArrayList<>();
        final java.util.List<TextView> allHourTexts = new java.util.ArrayList<>();
        final java.util.List<TextView> allRoomTexts = new java.util.ArrayList<>();
        final java.util.List<Long> allHourShowtimeIds = new java.util.ArrayList<>();
        final java.util.List<String> allHourNames = new java.util.ArrayList<>();
        final java.util.List<String> allHourRoomNames = new java.util.ArrayList<>();
        final java.util.List<String> allHourCinemaNames = new java.util.ArrayList<>();

        for (java.util.Map.Entry<String, java.util.List<com.ptithcm.movieproject.response.ShowtimeResponse>> entry : groupedByCinema.entrySet()) {
            String cinemaName = entry.getKey();
            java.util.List<com.ptithcm.movieproject.response.ShowtimeResponse> showtimes = entry.getValue();

            TextView tvCinemaHeader = new TextView(getContext());
            tvCinemaHeader.setText("📍 " + cinemaName);
            tvCinemaHeader.setTextColor(Color.parseColor("#E11D48"));
            tvCinemaHeader.setTextSize(14);
            tvCinemaHeader.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            );
            headerLp.setMargins(0, (int)(16 * density), 0, (int)(10 * density));
            tvCinemaHeader.setLayoutParams(headerLp);
            clocksContainer.addView(tvCinemaHeader);

            LinearLayout rowGrid = new LinearLayout(getContext());
            rowGrid.setOrientation(LinearLayout.VERTICAL);
            clocksContainer.addView(rowGrid);

            LinearLayout row = null;
            for (int i = 0; i < showtimes.size(); i++) {
                if (i % 3 == 0) {
                    row = new LinearLayout(getContext());
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setWeightSum(3);
                    LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    rowLp.setMargins(0, 0, 0, (int) (10 * density));
                    row.setLayoutParams(rowLp);
                    rowGrid.addView(row);
                }

                final com.ptithcm.movieproject.response.ShowtimeResponse sr = showtimes.get(i);
                final String hour = formatStartTimeToTimeOnly(sr.getStartTime());
                final Long showtimeId = sr.getId();

                Object[] info = getRoomAndCinemaInfo(sr.getRoomId());
                final String roomName = (String) info[1];

                MaterialCardView hourCard = new MaterialCardView(getContext());
                LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                if (i % 3 != 2) {
                    cellLp.setMargins(0, 0, (int) (10 * density), 0);
                }
                hourCard.setLayoutParams(cellLp);
                hourCard.setCardBackgroundColor(Color.parseColor("#1B1D2C"));
                hourCard.setStrokeColor(Color.parseColor("#2E303A"));
                hourCard.setStrokeWidth((int) (1 * density));
                hourCard.setRadius((float) (8 * density));
                hourCard.setClickable(true);
                hourCard.setFocusable(true);

                LinearLayout cellInner = new LinearLayout(getContext());
                cellInner.setOrientation(LinearLayout.VERTICAL);
                cellInner.setGravity(android.view.Gravity.CENTER);
                cellInner.setPadding((int)(8 * density), (int)(12 * density), (int)(8 * density), (int)(12 * density));

                TextView tvHour = new TextView(getContext());
                tvHour.setText(hour);
                tvHour.setTextColor(Color.WHITE);
                tvHour.setTextSize(14);
                tvHour.setTypeface(null, android.graphics.Typeface.BOLD);
                cellInner.addView(tvHour);

                TextView tvRoom = new TextView(getContext());
                tvRoom.setText(roomName);
                tvRoom.setTextColor(Color.parseColor("#94A3B8"));
                tvRoom.setTextSize(10);
                tvRoom.setPadding(0, (int)(2 * density), 0, 0);
                cellInner.addView(tvRoom);

                hourCard.addView(cellInner);

                allHourCards.add(hourCard);
                allHourTexts.add(tvHour);
                allRoomTexts.add(tvRoom);
                allHourShowtimeIds.add(showtimeId);
                allHourNames.add(hour);
                allHourRoomNames.add(roomName);
                allHourCinemaNames.add(cinemaName);

                final MaterialCardView fHourCard = hourCard;
                final TextView fTvHour = tvHour;
                final TextView fTvRoom = tvRoom;

                hourCard.setOnClickListener(v -> {
                    for (int j = 0; j < allHourCards.size(); j++) {
                        allHourCards.get(j).setCardBackgroundColor(Color.parseColor("#1B1D2C"));
                        allHourCards.get(j).setStrokeColor(Color.parseColor("#2E303A"));
                        allHourTexts.get(j).setTextColor(Color.WHITE);
                        allRoomTexts.get(j).setTextColor(Color.parseColor("#94A3B8"));
                    }

                    fHourCard.setCardBackgroundColor(Color.parseColor("#E11D48"));
                    fHourCard.setStrokeColor(Color.parseColor("#E11D48"));
                    fTvHour.setTextColor(Color.WHITE);
                    fTvRoom.setTextColor(Color.parseColor("#FCA5A5"));

                    selectedTimeStr[0] = hour;
                    activity.bookingShowtime = selectedDate + " • " + hour + " • " + roomName + " (" + cinemaName + ")";

                    if (showtimeId != null) {
                        activity.getSharedPreferences("CinePass_Prefs", android.content.Context.MODE_PRIVATE)
                                .edit()
                                .putLong("current_showtime_id", showtimeId)
                                .putString("current_showtime_cinema", cinemaName)
                                .putString("current_showtime_room", roomName)
                                .apply();
                    }

                    if (proceedBtn != null) {
                        proceedBtn.setEnabled(true);
                        proceedBtn.setAlpha(1.0f);
                    }
                });

                if (row != null) {
                    row.addView(hourCard);
                }
            }
        }

        if (proceedBtn != null) {
            proceedBtn.setOnClickListener(v -> {
                activity.binding.layoutShowtimeSelection.setVisibility(View.GONE);
                activity.setupBookingFlow(activity.bookingMovieTitle, activity.bookingShowtime);
            });
        }
    }

    private void showEmptyShowtimesMsg(LinearLayout clocksContainer, String extraErrorMsg) {
        if (clocksContainer == null) return;
        clocksContainer.removeAllViews();

        TextView tvNo = new TextView(getContext());
        String txt = activity.isEnglishActive ? "No showtimes available for this date." : "Không có suất chiếu nào vào ngày này.";
        if (extraErrorMsg != null) {
            txt = extraErrorMsg;
        }
        tvNo.setText(txt);
        tvNo.setTextColor(Color.parseColor("#94A3B8"));
        tvNo.setTextSize(13);
        tvNo.setGravity(android.view.Gravity.CENTER);
        tvNo.setPadding(0, 32, 0, 32);
        clocksContainer.addView(tvNo);
    }

    private String formatStartTimeToTimeOnly(String rawTime) {
        if (rawTime == null) return "00:00";
        rawTime = rawTime.trim();
        if (rawTime.contains("T")) {
            try {
                String timePart = rawTime.split("T")[1];
                if (timePart.contains(":")) {
                    String[] parts = timePart.split(":");
                    return parts[0] + ":" + parts[1];
                }
            } catch (Exception e) {}
        }
        if (rawTime.contains(" ")) {
            try {
                String timePart = rawTime.split(" ")[1];
                if (timePart.contains(":")) {
                    String[] parts = timePart.split(":");
                    return parts[0] + ":" + parts[1];
                }
            } catch (Exception e) {}
        }
        if (rawTime.contains(":")) {
            try {
                String[] parts = rawTime.split(":");
                if (parts.length >= 2) {
                    return parts[0] + ":" + parts[1];
                }
            } catch (Exception e) {}
        }
        return rawTime;
    }
}
