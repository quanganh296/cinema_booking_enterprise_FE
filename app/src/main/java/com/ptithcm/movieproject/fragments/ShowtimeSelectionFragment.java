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
        
        LinearLayout datesContainer = view.findViewById(R.id.layout_showtime_dates_container);
        if (datesContainer != null) {
            datesContainer.removeAllViews();
            
            java.util.Calendar cal = java.util.Calendar.getInstance();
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
                    
                    renderHoursContainer(clocksContainer, selectedDateStr[0], selectedTimeStr, proceedBtn);
                });
                
                datesContainer.addView(dateCard);
                
                if (i == 0) {
                    dateCard.performClick();
                }
                
                cal.add(java.util.Calendar.DATE, 1);
            }
        }
    }

    private void renderHoursContainer(LinearLayout clocksContainer, String selectedDate, final String[] selectedTimeStr, final Button proceedBtn) {
        if (clocksContainer == null) return;
        clocksContainer.removeAllViews();
        
        String[] hours = {"09:30", "12:45", "15:30", "18:00", "20:30", "22:45"};
        
        LinearLayout row = null;
        for (int i = 0; i < hours.length; i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(getContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setWeightSum(3);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                );
                rowLp.setMargins(0, 0, 0, (int) (12 * getResources().getDisplayMetrics().density));
                row.setLayoutParams(rowLp);
                clocksContainer.addView(row);
            }
            
            final String hour = hours[i];
            
            MaterialCardView hourCard = new MaterialCardView(getContext());
            LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            if (i % 3 != 2) {
                cellLp.setMargins(0, 0, (int) (12 * getResources().getDisplayMetrics().density), 0);
            }
            hourCard.setLayoutParams(cellLp);
            hourCard.setCardBackgroundColor(Color.parseColor("#1B1D2C"));
            hourCard.setStrokeColor(Color.parseColor("#2E303A"));
            hourCard.setStrokeWidth((int) (1 * getResources().getDisplayMetrics().density));
            hourCard.setRadius((float) (10 * getResources().getDisplayMetrics().density));
            hourCard.setClickable(true);
            hourCard.setFocusable(true);
            
            TextView tvHour = new TextView(getContext());
            tvHour.setText(hour);
            tvHour.setTextColor(Color.WHITE);
            tvHour.setTextSize(14);
            tvHour.setTypeface(null, android.graphics.Typeface.BOLD);
            tvHour.setGravity(android.view.Gravity.CENTER);
            tvHour.setPadding(12, 16, 12, 16);
            hourCard.addView(tvHour);
            
            hourCard.setOnClickListener(v -> {
                for (int r = 0; r < clocksContainer.getChildCount(); r++) {
                    View rView = clocksContainer.getChildAt(r);
                    if (rView instanceof LinearLayout) {
                        LinearLayout lRow = (LinearLayout) rView;
                        for (int c = 0; c < lRow.getChildCount(); c++) {
                            View child = lRow.getChildAt(c);
                            if (child instanceof MaterialCardView) {
                                ((MaterialCardView) child).setCardBackgroundColor(Color.parseColor("#1B1D2C"));
                                ((MaterialCardView) child).setStrokeColor(Color.parseColor("#2E303A"));
                                ((TextView) ((MaterialCardView) child).getChildAt(0)).setTextColor(Color.WHITE);
                            }
                        }
                    }
                }
                
                hourCard.setCardBackgroundColor(Color.parseColor("#E11D48"));
                hourCard.setStrokeColor(Color.parseColor("#E11D48"));
                tvHour.setTextColor(Color.WHITE);
                
                selectedTimeStr[0] = hour;
                activity.bookingShowtime = selectedDate + " - " + hour;
                
                if (proceedBtn != null) {
                    proceedBtn.setEnabled(true);
                    proceedBtn.setAlpha(1.0f);
                }
            });
            
            if (row != null) {
                row.addView(hourCard);
            }
        }
        
        if (proceedBtn != null) {
            proceedBtn.setOnClickListener(v -> {
                activity.binding.layoutShowtimeSelection.setVisibility(View.GONE);
                activity.setupBookingFlow(activity.bookingMovieTitle, activity.bookingShowtime);
            });
        }
    }
}
