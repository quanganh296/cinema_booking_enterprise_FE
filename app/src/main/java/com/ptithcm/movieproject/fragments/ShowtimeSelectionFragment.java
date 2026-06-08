package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;
import com.google.android.material.card.MaterialCardView;
import com.ptithcm.movieproject.databinding.FragmentShowtimeSelectionBinding;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ShowtimeSelectionFragment extends Fragment {

    private FragmentShowtimeSelectionBinding binding;

    public ShowtimeSelectionFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentShowtimeSelectionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        Bundle args = getArguments();
        String movieTitle = args != null ? args.getString("movie_title", "") : "";

        applyLanguage(activity.isEnglishActive);

        binding.tvShowtimeMovieTitle.setText(movieTitle.toUpperCase());

        // Load poster image
        String posterUrl = activity.getPosterUrlFlexible(movieTitle);
        if (posterUrl != null && !posterUrl.isEmpty()) {
            com.bumptech.glide.Glide.with(this)
                    .load(posterUrl)
                    .placeholder(R.drawable.ic_ticket)
                    .error(R.drawable.ic_ticket)
                    .into(binding.imgShowtimeMoviePoster);
        } else {
            binding.imgShowtimeMoviePoster.setImageResource(R.drawable.ic_ticket);
        }

        // Query description from SQLite
        String movieDescription = "";
        try {
            android.database.sqlite.SQLiteDatabase db = activity.getMovieDbHelper().getReadableDatabase();
            android.database.Cursor cursor = db.rawQuery(
                    "SELECT * FROM " + com.ptithcm.movieproject.storage.MovieDatabaseHelper.TABLE_MOVIES +
                            " WHERE LOWER(" + com.ptithcm.movieproject.storage.MovieDatabaseHelper.COLUMN_TITLE + ") = ?",
                    new String[]{movieTitle.toLowerCase().trim()}
            );
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    int descIdx = cursor.getColumnIndex("description");
                    if (descIdx == -1) descIdx = cursor.getColumnIndex("synopsis");
                    if (descIdx == -1) descIdx = cursor.getColumnIndex("movie_description");

                    if (descIdx != -1) {
                        movieDescription = cursor.getString(descIdx);
                    }
                }
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (movieDescription != null && !movieDescription.isEmpty()) {
            binding.tvShowtimeMovieDescription.setText(movieDescription);
            binding.tvShowtimeMovieDescription.setVisibility(View.VISIBLE);
            binding.viewShowtimeDescDivider.setVisibility(View.VISIBLE);
        } else {
            binding.tvShowtimeMovieDescription.setVisibility(View.GONE);
            binding.viewShowtimeDescDivider.setVisibility(View.GONE);
        }

        // Set up calendars (5 days)
        final Calendar calendar = Calendar.getInstance();
        final String[] dateLabels = new String[5];
        final String[] dateValueStrings = new String[5];
        final Calendar[] calendars = new Calendar[5];

        SimpleDateFormat dayLabelFormat = new SimpleDateFormat("dd/MM", new Locale("vi"));
        SimpleDateFormat dayOfWeekFormat = new SimpleDateFormat("EEEE", new Locale("vi"));
        
        for (int i = 0; i < 5; i++) {
            calendars[i] = (Calendar) calendar.clone();
            calendars[i].add(Calendar.DAY_OF_YEAR, i);
            
            String dayName;
            if (i == 0) {
                dayName = activity.isEnglishActive ? "Today" : "Hôm nay";
            } else if (i == 1) {
                dayName = activity.isEnglishActive ? "Tomorrow" : "Ngày mai";
            } else {
                dayName = dayOfWeekFormat.format(calendars[i].getTime());
                if (dayName.length() > 0) {
                    dayName = Character.toUpperCase(dayName.charAt(0)) + dayName.substring(1);
                }
            }
            dateLabels[i] = dayName + "\n" + dayLabelFormat.format(calendars[i].getTime());
            
            SimpleDateFormat fullDateFormat = new SimpleDateFormat("dd/MM/yyyy", new Locale("vi"));
            dateValueStrings[i] = dayName + " (" + fullDateFormat.format(calendars[i].getTime()) + ")";
        }

        final int[] selectedDateIndex = { -1 };
        final String[] selectedTimeStr = { "" };

        final Runnable renderTimes = new Runnable() {
            @Override
            public void run() {
                binding.layoutShowtimeClocksContainer.removeAllViews();
                
                if (selectedDateIndex[0] == -1) {
                    TextView prompt = new TextView(getContext());
                    prompt.setText(activity.isEnglishActive ? 
                        "Choose a screening date first to view available times." : 
                        "Cần chọn ngày xem phim trước để xem lịch chiếu tương ứng.");
                    prompt.setTextColor(Color.parseColor("#718096"));
                    prompt.setPadding(0, 24, 0, 24);
                    prompt.setGravity(android.view.Gravity.CENTER);
                    prompt.setTextSize(14);
                    binding.layoutShowtimeClocksContainer.addView(prompt);
                    
                    binding.btnShowtimeProceed.setEnabled(false);
                    binding.btnShowtimeProceed.setAlpha(0.5f);
                    return;
                }
                
                Calendar selectedCal = calendars[selectedDateIndex[0]];
                final String[] times = { "08:30", "10:15", "13:00", "15:45", "18:30", "21:00", "23:30" };
                
                int columns = 3;
                int numRows = (int) Math.ceil((double) times.length / columns);
                float density = getResources().getDisplayMetrics().density;
                
                for (int row = 0; row < numRows; row++) {
                    LinearLayout rowLayout = new LinearLayout(getContext());
                    rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    rowLp.setMargins(0, 0, 0, (int) (12 * density));
                    rowLayout.setLayoutParams(rowLp);
                    
                    for (int col = 0; col < columns; col++) {
                        int timesIndex = row * columns + col;
                        
                        if (timesIndex >= times.length) {
                            View spacer = new View(getContext());
                            LinearLayout.LayoutParams spacerLp = new LinearLayout.LayoutParams(0, 1);
                            spacerLp.weight = 1.0f;
                            spacerLp.setMargins(0, 0, (int) (10 * density), 0);
                            spacer.setLayoutParams(spacerLp);
                            rowLayout.addView(spacer);
                            continue;
                        }
                        
                        final String timeStr = times[timesIndex];
                        boolean isPast = isTimeSlotPast(selectedCal, timeStr);
                        
                        MaterialCardView timeCard = new MaterialCardView(getContext());
                        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(0, (int) (48 * density), 1.0f);
                        cardLp.setMargins(0, 0, (int) (10 * density), 0);
                        timeCard.setLayoutParams(cardLp);
                        timeCard.setRadius((float) (10 * density));
                        timeCard.setStrokeWidth(0);
                        timeCard.setCardElevation(0);
                        
                        if (isPast) {
                            timeCard.setAlpha(0.35f);
                            timeCard.setCardBackgroundColor(Color.parseColor("#1B1D2C"));
                        } else {
                            timeCard.setAlpha(1.0f);
                            if (selectedTimeStr[0].equals(timeStr)) {
                                timeCard.setCardBackgroundColor(Color.parseColor("#E11D48"));
                            } else {
                                timeCard.setCardBackgroundColor(Color.parseColor("#1B1D2C"));
                            }
                        }
                        
                        FrameLayout textFrame = new FrameLayout(getContext());
                        TextView tv = new TextView(getContext());
                        tv.setText(timeStr);
                        tv.setTextColor(Color.WHITE);
                        tv.setTextSize(14);
                        tv.setTypeface(null, android.graphics.Typeface.BOLD);
                        FrameLayout.LayoutParams textLp = new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.WRAP_CONTENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT
                        );
                        textLp.gravity = android.view.Gravity.CENTER;
                        tv.setLayoutParams(textLp);
                        textFrame.addView(tv);
                        timeCard.addView(textFrame);
                        
                        if (isPast) {
                            timeCard.setOnClickListener(null);
                        } else {
                            timeCard.setOnClickListener(v -> {
                                selectedTimeStr[0] = timeStr;
                                run();
                            });
                        }
                        
                        rowLayout.addView(timeCard);
                    }
                    binding.layoutShowtimeClocksContainer.addView(rowLayout);
                }
                
                if (!selectedTimeStr[0].equals("")) {
                    binding.btnShowtimeProceed.setEnabled(true);
                    binding.btnShowtimeProceed.setAlpha(1.0f);
                } else {
                    binding.btnShowtimeProceed.setEnabled(false);
                    binding.btnShowtimeProceed.setAlpha(0.5f);
                }
            }
        };

        // Render initial dates
        renderDates(dateLabels, dateValueStrings, selectedDateIndex, selectedTimeStr, renderTimes, calendars);
        renderTimes.run();

        // Back button click
        binding.btnShowtimeBack.setOnClickListener(v -> {
            activity.navigateTo(new HomeFragment(), true);
        });

        // Proceed click
        binding.btnShowtimeProceed.setOnClickListener(v -> {
            if (selectedDateIndex[0] != -1 && !selectedTimeStr[0].equals("")) {
                String chosenShowtime = dateValueStrings[selectedDateIndex[0]] + " - " + selectedTimeStr[0];
                activity.bookingMovieTitle = movieTitle;
                activity.bookingShowtime = chosenShowtime;

                BookingFragment bookingFrag = new BookingFragment();
                Bundle b = new Bundle();
                b.putString("movie_title", movieTitle);
                b.putString("showtime", chosenShowtime);
                bookingFrag.setArguments(b);
                activity.navigateTo(bookingFrag, false);
            }
        });
    }

    private void renderDates(final String[] dateLabels, final String[] dateValueStrings, final int[] selectedDateIndex, final String[] selectedTimeStr, final Runnable renderTimes, final Calendar[] calendars) {
        binding.layoutShowtimeDatesContainer.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < 5; i++) {
            final int index = i;
            MaterialCardView dateCard = new MaterialCardView(getContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                (int) (112 * density),
                (int) (72 * density)
            );
            lp.setMargins(0, 0, (int) (12 * density), 0);
            dateCard.setLayoutParams(lp);
            dateCard.setRadius((float) (14 * density));
            dateCard.setStrokeWidth(0);
            dateCard.setCardElevation(0);
            
            if (selectedDateIndex[0] == index) {
                dateCard.setCardBackgroundColor(Color.parseColor("#E11D48"));
            } else {
                dateCard.setCardBackgroundColor(Color.parseColor("#1B1D2C"));
            }
            
            LinearLayout inner = new LinearLayout(getContext());
            inner.setOrientation(LinearLayout.VERTICAL);
            inner.setGravity(android.view.Gravity.CENTER);
            inner.setPadding(8, 8, 8, 8);
            
            TextView tv = new TextView(getContext());
            tv.setText(dateLabels[i]);
            tv.setGravity(android.view.Gravity.CENTER);
            tv.setTextSize(13);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
            tv.setTextColor(Color.WHITE);
            
            inner.addView(tv);
            dateCard.addView(inner);
            
            dateCard.setOnClickListener(v -> {
                selectedDateIndex[0] = index;
                selectedTimeStr[0] = ""; // Reset time selection on date swap
                renderDates(dateLabels, dateValueStrings, selectedDateIndex, selectedTimeStr, renderTimes, calendars);
                renderTimes.run();
            });
            
            binding.layoutShowtimeDatesContainer.addView(dateCard);
        }
    }

    private boolean isTimeSlotPast(Calendar slotCal, String timeStr) {
        Calendar currentCal = Calendar.getInstance();
        
        String[] parts = timeStr.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);
        
        Calendar checkCal = (Calendar) slotCal.clone();
        checkCal.set(Calendar.HOUR_OF_DAY, hour);
        checkCal.set(Calendar.MINUTE, minute);
        checkCal.set(Calendar.SECOND, 0);
        checkCal.set(Calendar.MILLISECOND, 0);
        
        return checkCal.before(currentCal);
    }

    private void applyLanguage(boolean isEnglish) {
        binding.tvShowtimeHeaderTitle.setText(isEnglish ? "SELECT SHOWTIME" : "CHỌN SUẤT CHIẾU");
        binding.tvShowtimeFormatInfo.setText(isEnglish ? "2D DIGITAL • SUBTITLED / DUBBED" : "2D DIGITAL • THUYẾT MINH / PHỤ ĐỀ");
        binding.tvShowtimeDateHeader.setText(isEnglish ? "1. SELECT DATE:" : "1. CHỌN NGÀY LỊCH CHIẾU:");
        binding.tvShowtimeClockHeader.setText(isEnglish ? "2. SELECT SHOWTIME CLOCK:" : "2. CHỌN KHUNG GIỜ CHIẾU:");
        binding.tvShowtimeClockHint.setText(isEnglish ? 
            "* Past showtimes today are dimmed and unavailable." : 
            "* Các suất chiếu đã diễn ra trong ngày sẽ bị làm mờ và không thể chọn.");
        binding.btnShowtimeProceed.setText(isEnglish ? "CONFIRM CHOSEN SHOWTIME" : "XÁC NHẬN CHỌN SUẤT CHIẾU");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
