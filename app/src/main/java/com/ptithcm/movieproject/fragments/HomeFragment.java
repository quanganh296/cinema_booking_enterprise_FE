package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.models.BannerSlide;
import com.ptithcm.movieproject.models.ComingSoonMovie;
import com.ptithcm.movieproject.models.NowShowingMovie;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private MainActivity activity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        activity = (MainActivity) getActivity();
        if (activity != null) {
            View view = activity.getTabHomeView();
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

        activity.populateHotMoviesSection();

        // 1. Dynamic Banner Sliding & Page Indicator Dots using bannerSlides
        final int[] activeBannerIndex = {0};
        final View cardBigBanner = view.findViewById(R.id.card_big_banner);
        Runnable updateBannerUi = () -> {
            if (activity.bannerSlides.isEmpty()) {
                if (cardBigBanner != null) {
                    cardBigBanner.setVisibility(View.GONE);
                }
                return;
            } else {
                if (cardBigBanner != null) {
                    cardBigBanner.setVisibility(View.VISIBLE);
                }
            }
            if (activeBannerIndex[0] >= activity.bannerSlides.size()) activeBannerIndex[0] = 0;
            if (activeBannerIndex[0] < 0) activeBannerIndex[0] = activity.bannerSlides.size() - 1;

            BannerSlide slide = activity.bannerSlides.get(activeBannerIndex[0]);
            ImageView bannerBg = view.findViewById(R.id.img_banner_sub_bg);
            TextView subTitle = view.findViewById(R.id.tv_banner_sub_title);
            TextView titleTv = view.findViewById(R.id.tv_banner_title);
            TextView dateLabel = view.findViewById(R.id.tv_banner_date_info_label);

            if (subTitle != null) subTitle.setText(slide.subTitle);
            if (titleTv != null) titleTv.setText(slide.title);
            if (dateLabel != null) {
                String labelStr = activity.isEnglishActive ? "NOW SHOWING" : "DỰ KIẾN KHỞI CHIẾU";
                dateLabel.setText(labelStr + " • " + slide.dateInfo);
            }

            // Fetch dynamic poster url for the banner from movieDbHelper
            String posterUrl = activity.getPosterUrlFlexible(slide.movieTitleToBook);
            if (bannerBg != null) {
                if (posterUrl != null && !posterUrl.isEmpty()) {
                    com.bumptech.glide.Glide.with(this)
                        .load(posterUrl)
                        .placeholder(R.drawable.ic_ticket)
                        .error(R.drawable.ic_ticket)
                        .into(bannerBg);
                } else {
                    bannerBg.setImageDrawable(null);
                    bannerBg.setBackgroundColor(slide.colorBg);
                }
            }

            // Update dots color indicator
            View[] dots = {
                view.findViewById(R.id.banner_dot0),
                view.findViewById(R.id.banner_dot1),
                view.findViewById(R.id.banner_dot2),
                view.findViewById(R.id.banner_dot3)
            };
            for (int i = 0; i < dots.length; i++) {
                if (dots[i] != null) {
                    dots[i].setBackgroundColor(Color.parseColor(i == activeBannerIndex[0] % dots.length ? "#F59E0B" : "#4A5568"));
                }
            }
        };

        // Configure banner prev/next arrows
        View prevBtn = view.findViewById(R.id.btn_banner_prev);
        View nextBtn = view.findViewById(R.id.btn_banner_next);
        if (prevBtn != null) {
            prevBtn.setOnClickListener(v -> {
                activeBannerIndex[0]--;
                updateBannerUi.run();
            });
        }
        if (nextBtn != null) {
            nextBtn.setOnClickListener(v -> {
                activeBannerIndex[0]++;
                updateBannerUi.run();
            });
        }

        // Configure banner click to open ticket booking
        if (cardBigBanner != null) {
            cardBigBanner.setOnClickListener(v -> {
                if (!activity.bannerSlides.isEmpty() && activeBannerIndex[0] < activity.bannerSlides.size()) {
                    BannerSlide slide = activity.bannerSlides.get(activeBannerIndex[0]);
                    if (slide.movieTitleToBook != null && !slide.movieTitleToBook.isEmpty()) {
                        com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment showtimeFrag = new com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment();
                        Bundle bundle = new Bundle();
                        bundle.putString("movie_title", slide.movieTitleToBook);
                        showtimeFrag.setArguments(bundle);
                        activity.navigateTo(showtimeFrag, false);
                    }
                }
            });
        }

        // Initialize banner UI
        updateBannerUi.run();

        // 2. Modern Search Bar (Search by Title or Genre)
        EditText etSearch = view.findViewById(R.id.et_home_search);
        View resultsLayout = view.findViewById(R.id.layout_search_results);
        LinearLayout resultsList = view.findViewById(R.id.layout_search_results_list);

        if (etSearch != null && resultsLayout != null && resultsList != null) {
            etSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String query = s.toString().trim().toLowerCase();
                    if (query.isEmpty()) {
                        resultsLayout.setVisibility(View.GONE);
                    } else {
                        resultsLayout.setVisibility(View.VISIBLE);
                        resultsList.removeAllViews();

                        // Query local DB movies matching title/genres
                        List<NowShowingMovie> matchedNow = new ArrayList<>();
                        for (NowShowingMovie m : activity.nowShowingMoviesList) {
                            if (m.title.toLowerCase().contains(query) || m.genre.toLowerCase().contains(query)) {
                                matchedNow.add(m);
                            }
                        }
                        List<ComingSoonMovie> matchedComing = new ArrayList<>();
                        for (ComingSoonMovie m : activity.comingSoonMoviesList) {
                            if (m.title.toLowerCase().contains(query) || m.genre.toLowerCase().contains(query)) {
                                matchedComing.add(m);
                            }
                        }

                        if (matchedNow.isEmpty() && matchedComing.isEmpty()) {
                            TextView tvNoResult = new TextView(getContext());
                            tvNoResult.setText(activity.isEnglishActive ? "No movies found." : "Không tìm thấy phim phù hợp.");
                            tvNoResult.setTextColor(Color.GRAY);
                            tvNoResult.setPadding(16, 16, 16, 16);
                            resultsList.addView(tvNoResult);
                        } else {
                            // Render matched results inline as clickable rows
                            for (NowShowingMovie m : matchedNow) {
                                resultsList.addView(createSearchResultRow(m.title, m.genre, true));
                            }
                            for (ComingSoonMovie m : matchedComing) {
                                resultsList.addView(createSearchResultRow(m.title, m.genre, false));
                            }
                        }
                    }
                }
                @Override public void afterTextChanged(android.text.Editable s) {}
            });
        }

        float density = getResources().getDisplayMetrics().density;

        // 3. Dynamic Home Film Cards & Poster Binding for Now Showing
        LinearLayout llNowShowing = view.findViewById(R.id.ll_now_showing_container);
        if (llNowShowing != null) {
            llNowShowing.removeAllViews();
            if (activity.nowShowingMoviesList.isEmpty()) {
                TextView emptyTv = new TextView(getContext());
                emptyTv.setText(activity.isEnglishActive ? "No movies showing currently." : "Chưa có phim đang chiếu hiện tại.");
                emptyTv.setTextColor(Color.GRAY);
                emptyTv.setPadding((int)(16 * density), (int)(16 * density), (int)(16 * density), (int)(16 * density));
                llNowShowing.addView(emptyTv);
            } else {
                for (final NowShowingMovie movie : activity.nowShowingMoviesList) {
                    LinearLayout itemLayout = new LinearLayout(getContext());
                    itemLayout.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams((int)(140 * density), LinearLayout.LayoutParams.WRAP_CONTENT);
                    itemLp.setMargins(0, 0, (int)(16 * density), 0);
                    itemLayout.setLayoutParams(itemLp);

                    com.google.android.material.card.MaterialCardView imgCard = new com.google.android.material.card.MaterialCardView(getContext());
                    LinearLayout.LayoutParams imgCardLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int)(195 * density));
                    imgCard.setLayoutParams(imgCardLp);
                    imgCard.setRadius(12 * density);
                    imgCard.setStrokeWidth(0);

                    ImageView imgView = new ImageView(getContext());
                    imgView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    imgView.setScaleType(ImageView.ScaleType.CENTER_CROP);

                    String pUrl = activity.getPosterUrlFlexible(movie.title);
                    if (pUrl != null && !pUrl.isEmpty()) {
                        com.bumptech.glide.Glide.with(this)
                            .load(pUrl)
                            .placeholder(R.drawable.ic_ticket)
                            .error(R.drawable.ic_ticket)
                            .into(imgView);
                    } else {
                        imgView.setImageResource(R.drawable.ic_ticket);
                    }

                    imgCard.addView(imgView);
                    itemLayout.addView(imgCard);

                    TextView tvTitle = new TextView(getContext());
                    LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    titleLp.setMargins(0, (int)(8 * density), 0, 0);
                    tvTitle.setLayoutParams(titleLp);
                    tvTitle.setText(movie.title);
                    tvTitle.setTextColor(Color.WHITE);
                    tvTitle.setTextSize(13);
                    tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
                    tvTitle.setSingleLine(true);
                    tvTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    itemLayout.addView(tvTitle);

                    TextView tvGenre = new TextView(getContext());
                    tvGenre.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                    tvGenre.setText(movie.genre);
                    tvGenre.setTextColor(Color.parseColor("#94A3B8"));
                    tvGenre.setTextSize(11);
                    tvGenre.setSingleLine(true);
                    tvGenre.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    itemLayout.addView(tvGenre);

                    TextView tvBook = new TextView(getContext());
                    LinearLayout.LayoutParams bookLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    bookLp.setMargins(0, (int)(4 * density), 0, 0);
                    tvBook.setLayoutParams(bookLp);
                    tvBook.setText(activity.isEnglishActive ? "Book Now" : "Đặt vé ngay");
                    tvBook.setTextColor(Color.parseColor("#E11D48"));
                    tvBook.setTextSize(12);
                    tvBook.setTypeface(null, android.graphics.Typeface.BOLD);
                    itemLayout.addView(tvBook);

                    itemLayout.setClickable(true);
                    itemLayout.setFocusable(true);
                    itemLayout.setOnClickListener(v -> {
                        com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment showtimeFrag = new com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment();
                        Bundle bundle = new Bundle();
                        bundle.putString("movie_title", movie.title);
                        showtimeFrag.setArguments(bundle);
                        activity.navigateTo(showtimeFrag, false);
                    });

                    llNowShowing.addView(itemLayout);
                }
            }
        }

        // 4. Dynamic Home Film Cards & Poster Binding for Coming Soon
        LinearLayout llComingSoon = view.findViewById(R.id.ll_coming_soon_container);
        if (llComingSoon != null) {
            llComingSoon.removeAllViews();
            if (activity.comingSoonMoviesList.isEmpty()) {
                TextView emptyTv = new TextView(getContext());
                emptyTv.setText(activity.isEnglishActive ? "Coming soon." : "Chưa có phim sắp chiếu.");
                emptyTv.setTextColor(Color.GRAY);
                emptyTv.setPadding((int)(16 * density), (int)(16 * density), (int)(16 * density), (int)(16 * density));
                llComingSoon.addView(emptyTv);
            } else {
                for (final ComingSoonMovie movie : activity.comingSoonMoviesList) {
                    LinearLayout itemLayout = new LinearLayout(getContext());
                    itemLayout.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams((int)(140 * density), LinearLayout.LayoutParams.WRAP_CONTENT);
                    itemLp.setMargins(0, 0, (int)(16 * density), 0);
                    itemLayout.setLayoutParams(itemLp);

                    com.google.android.material.card.MaterialCardView imgCard = new com.google.android.material.card.MaterialCardView(getContext());
                    LinearLayout.LayoutParams imgCardLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int)(195 * density));
                    imgCard.setLayoutParams(imgCardLp);
                    imgCard.setRadius(12 * density);
                    imgCard.setStrokeWidth(0);

                    ImageView imgView = new ImageView(getContext());
                    imgView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    imgView.setScaleType(ImageView.ScaleType.CENTER_CROP);

                    String pUrl = activity.getPosterUrlFlexible(movie.title);
                    if (pUrl != null && !pUrl.isEmpty()) {
                        com.bumptech.glide.Glide.with(this)
                            .load(pUrl)
                            .placeholder(R.drawable.ic_ticket)
                            .error(R.drawable.ic_ticket)
                            .into(imgView);
                    } else {
                        imgView.setImageResource(R.drawable.ic_ticket);
                    }

                    imgCard.addView(imgView);
                    itemLayout.addView(imgCard);

                    TextView tvTitle = new TextView(getContext());
                    LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    titleLp.setMargins(0, (int)(8 * density), 0, 0);
                    tvTitle.setLayoutParams(titleLp);
                    tvTitle.setText(movie.title);
                    tvTitle.setTextColor(Color.WHITE);
                    tvTitle.setTextSize(13);
                    tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
                    tvTitle.setSingleLine(true);
                    tvTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    itemLayout.addView(tvTitle);

                    TextView tvGenre = new TextView(getContext());
                    tvGenre.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                    tvGenre.setText(movie.genre);
                    tvGenre.setTextColor(Color.parseColor("#94A3B8"));
                    tvGenre.setTextSize(11);
                    tvGenre.setSingleLine(true);
                    tvGenre.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    itemLayout.addView(tvGenre);

                    TextView tvBook = new TextView(getContext());
                    LinearLayout.LayoutParams bookLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    bookLp.setMargins(0, (int)(4 * density), 0, 0);
                    tvBook.setLayoutParams(bookLp);
                    tvBook.setText(activity.isEnglishActive ? "Showtime Info" : "Thông tin chiếu");
                    tvBook.setTextColor(Color.parseColor("#10B981"));
                    tvBook.setTextSize(12);
                    tvBook.setTypeface(null, android.graphics.Typeface.BOLD);
                    itemLayout.addView(tvBook);

                    itemLayout.setClickable(true);
                    itemLayout.setFocusable(true);
                    itemLayout.setOnClickListener(v -> {
                        com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment showtimeFrag = new com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment();
                        Bundle bundle = new Bundle();
                        bundle.putString("movie_title", movie.title);
                        showtimeFrag.setArguments(bundle);
                        activity.navigateTo(showtimeFrag, false);
                    });

                    llComingSoon.addView(itemLayout);
                }
            }
        }

        // 5. Connect "Xem tất cả" redirects
        View btnViewAllNow = view.findViewById(R.id.btn_view_all_now_showing);
        if (btnViewAllNow != null) {
            btnViewAllNow.setOnClickListener(v -> activity.showViewAllDialog(activity.isEnglishActive ? "NOW SHOWING" : "PHIM ĐANG CHIẾU", "NOW_SHOWING"));
        }

        View btnViewAllSoon = view.findViewById(R.id.btn_view_all_coming_soon);
        if (btnViewAllSoon != null) {
            btnViewAllSoon.setOnClickListener(v -> activity.showViewAllDialog(activity.isEnglishActive ? "COMING SOON" : "PHIM SẮP CHIẾU", "COMING_SOON"));
        }

        View btnViewAllPromo = view.findViewById(R.id.btn_view_all_promotions);
        if (btnViewAllPromo != null) {
            btnViewAllPromo.setOnClickListener(v -> activity.showSavedPromotionsPage());
        }
    }

    private View createSearchResultRow(String title, String genre, boolean isNowShowing) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(32, 24, 32, 24);
        row.setBackgroundColor(Color.parseColor("#131520"));
        row.setClickable(true);
        row.setFocusable(true);

        TextView titleTv = new TextView(getContext());
        titleTv.setText(title + (isNowShowing ? " (Đang chiếu)" : " (Sắp chiếu)"));
        titleTv.setTextColor(Color.WHITE);
        titleTv.setTextSize(14);
        titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
        row.addView(titleTv);

        TextView genreTv = new TextView(getContext());
        genreTv.setText(genre);
        genreTv.setTextColor(Color.GRAY);
        genreTv.setTextSize(12);
        genreTv.setPadding(0, 4, 0, 0);
        row.addView(genreTv);

        View divider = new View(getContext());
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1);
        dp.setMargins(0, 16, 0, 0);
        divider.setLayoutParams(dp);
        divider.setBackgroundColor(Color.parseColor("#2E303A"));
        row.addView(divider);

        row.setOnClickListener(v -> {
            com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment showtimeFrag = new com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment();
            Bundle bundle = new Bundle();
            bundle.putString("movie_title", title);
            showtimeFrag.setArguments(bundle);
            activity.navigateTo(showtimeFrag, false);
        });
        return row;
    }
}
