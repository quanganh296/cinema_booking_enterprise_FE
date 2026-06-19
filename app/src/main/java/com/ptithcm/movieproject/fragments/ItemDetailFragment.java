package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.helpers.ImageUtils;

public class ItemDetailFragment extends Fragment {

    private static final String TAG = "ItemDetailFragment";
    private MainActivity activity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        activity = (MainActivity) getActivity();
        if (activity != null) {
            View view = activity.getTabItemDetailView();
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
        if (args == null) return;

        view.setVisibility(View.VISIBLE);
        
        TextView headerTitleTv = view.findViewById(R.id.tv_detail_header_title);
        TextView titleTv = view.findViewById(R.id.tv_detail_title);
        TextView tagTv = view.findViewById(R.id.tv_detail_category_tag);
        TextView label1Tv = view.findViewById(R.id.tv_detail_label_row1);
        TextView value1Tv = view.findViewById(R.id.tv_detail_value_row1);
        TextView label2Tv = view.findViewById(R.id.tv_detail_label_row2);
        TextView value2Tv = view.findViewById(R.id.tv_detail_value_row2);
        TextView synopsisTv = view.findViewById(R.id.tv_detail_synopsis);
        android.widget.ImageButton backBtn = view.findViewById(R.id.btn_detail_back);
        com.google.android.material.button.MaterialButton actionBtn = view.findViewById(R.id.btn_detail_action);
        
        String title = args.getString("title", "Chi tiết");
        String details = args.getString("details", "");
        String summary = args.getString("summary", "");
        String genre = args.getString("genre", "");
        String type = args.getString("type", "");
               if (titleTv != null) titleTv.setText(title);
        
        View row1 = view.findViewById(R.id.layout_detail_row1);
        View row2 = view.findViewById(R.id.layout_detail_row2);
        View rowsContainer = view.findViewById(R.id.card_detail_rows_container);

        boolean isMovie = "COMING_SOON".equalsIgnoreCase(type) || "NOW_SHOWING".equalsIgnoreCase(type);
        if (isMovie) {
            FrameLayout visualBg = view.findViewById(R.id.layout_detail_visual_bg);
            loadMovieDataAndTrailer(
                    view,
                    title,
                    type,
                    details,
                    visualBg,
                    headerTitleTv,
                    tagTv,
                    label1Tv,
                    value1Tv,
                    label2Tv,
                    value2Tv,
                    synopsisTv,
                    row1,
                    row2,
                    rowsContainer,
                    actionBtn
            );
        } else {
            if (rowsContainer != null) {
                rowsContainer.setVisibility(View.VISIBLE);
            }
            if (row1 != null) row1.setVisibility(View.VISIBLE);
            if (row2 != null) row2.setVisibility(View.VISIBLE);
            if (synopsisTv != null) synopsisTv.setText(details);
            if (headerTitleTv != null) headerTitleTv.setText(activity.isEnglishActive ? "PROMOTION DETAILS" : "CHI TIẾT KHUYẾN MÃI");
            if (tagTv != null) {
                tagTv.setText(activity.isEnglishActive ? "PROMOTION" : "ƯU ĐÃI KHỦNG");
                tagTv.setBackgroundColor(Color.parseColor("#E11D48"));
            }
            if (label1Tv != null) label1Tv.setText(activity.isEnglishActive ? "VALID UNTIL:" : "THỜI HẠN CHƯƠNG TRÌNH:");
            if (value1Tv != null) value1Tv.setText(summary);
            if (label2Tv != null) label2Tv.setText(activity.isEnglishActive ? "APPLICABLE CONDITIONS:" : "ĐIỀU KIỆN ÁP DỤNG:");
            if (value2Tv != null) value2Tv.setText(activity.isEnglishActive ? "Applies only for online booking" : "Áp dụng duy nhất khi mua vé trực tuyến");
            
            // Hide movie-specific detailed elements
            TextView subtitleTv = view.findViewById(R.id.tv_detail_subtitle);
            if (subtitleTv != null) subtitleTv.setVisibility(View.GONE);
            View badgesRow = view.findViewById(R.id.layout_detail_badges_row);
            if (badgesRow != null) badgesRow.setVisibility(View.GONE);
            View genresScroll = view.findViewById(R.id.layout_detail_genres_scroll);
            if (genresScroll != null) genresScroll.setVisibility(View.GONE);
            View movieMetadataLayout = view.findViewById(R.id.layout_detail_movie_metadata);
            if (movieMetadataLayout != null) movieMetadataLayout.setVisibility(View.GONE);
            TextView synopsisTitleTv = view.findViewById(R.id.tv_detail_synopsis_title);
            if (synopsisTitleTv != null) {
                synopsisTitleTv.setText(activity.isEnglishActive ? "PROMOTION DETAILS" : "NỘI DUNG / MÔ TẢ CHI TIẾT");
            }

            if (actionBtn != null) {
                if (activity.currentUser == null) {
                    actionBtn.setVisibility(View.GONE);
                } else {
                    actionBtn.setVisibility(View.VISIBLE);
                    actionBtn.setText(activity.isEnglishActive ? "SAVE PROMOTION" : "LƯU ƯU ĐÃI");
                    actionBtn.setOnClickListener(v -> {
                        activity.savePromotionToWallet(title);
                    });
                }
            }

            FrameLayout visualBg = view.findViewById(R.id.layout_detail_visual_bg);
            if (visualBg != null) {
                visualBg.removeAllViews();
                
                ImageView img = new ImageView(getContext());
                img.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
                img.setScaleType(ImageView.ScaleType.CENTER_CROP);
                String posterUrl = activity.getPosterUrlFlexible(title);
                
                String resolvedPoster = ImageUtils.resolveImageUrl(posterUrl);
                Log.i(TAG, "Attempting to load Promotion poster: " + resolvedPoster);
                
                Glide.with(this)
                    .load(resolvedPoster)
                    .placeholder(R.drawable.ic_ticket)
                    .error(R.drawable.ic_ticket)
                    .into(img);
                    
                visualBg.addView(img);

                if (tagTv != null) {
                    if (tagTv.getParent() != null) {
                        ((ViewGroup) tagTv.getParent()).removeView(tagTv);
                    }
                    FrameLayout.LayoutParams tagLp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
                    tagLp.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.START;
                    tagLp.setMargins(32, 32, 32, 32);
                    tagTv.setLayoutParams(tagLp);
                    visualBg.addView(tagTv);
                }
            }
        }

        // Hide inline trailerWebView and container container since we are showing full trailer on top visual area
        final View trailerContainer = view.findViewById(R.id.layout_detail_trailer_container);
        if (trailerContainer != null) {
            trailerContainer.setVisibility(View.GONE);
        }

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> {
                activity.navigateTo(new com.ptithcm.movieproject.fragments.HomeFragment(), true);
            });
        }
    }

    private void loadMovieDataAndTrailer(
            final View root,
            final String title,
            final String type,
            final String details,
            final FrameLayout visualBg,
            final TextView headerTitleTv,
            final TextView tagTv,
            final TextView label1Tv,
            final TextView value1Tv,
            final TextView label2Tv,
            final TextView value2Tv,
            final TextView synopsisTv,
            final View row1,
            final View row2,
            final View rowsContainer,
            final com.google.android.material.button.MaterialButton actionBtn) {
            
        if (getContext() == null || visualBg == null) return;
        
        final WebView webView = new WebView(getContext());
        webView.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        
        visualBg.removeAllViews();
        visualBg.addView(webView);

        if (tagTv != null) {
            if (tagTv.getParent() != null) {
                ((ViewGroup) tagTv.getParent()).removeView(tagTv);
            }
            FrameLayout.LayoutParams tagLp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            tagLp.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.START;
            tagLp.setMargins(32, 32, 32, 32);
            tagTv.setLayoutParams(tagLp);
            visualBg.addView(tagTv);
        }

        final int[] durationMinutes = {120};
        final int[] ageLimit = {18};
        final String[] country = {"Mỹ"};
        final String[] description = {details};
        final String[] language = {"Tiếng Anh (Phụ đề Tiếng Việt)"};
        final String[] releaseDate = {"2026"};
        final String[] director = {"Christopher Nolan"};
        final String[] finalGenres = {getArguments() != null ? getArguments().getString("genre", "") : ""};
        final String[] initialTrailerUrl = {null};

        // In-memory MySQL cache representation direct from live backend
        com.ptithcm.movieproject.response.MovieResponseDTO foundMovieDto = null;
        if (activity != null && activity.movieResponseDTOList != null) {
            for (com.ptithcm.movieproject.response.MovieResponseDTO dto : activity.movieResponseDTOList) {
                if (dto.getTitle() != null && dto.getTitle().equalsIgnoreCase(title)) {
                    foundMovieDto = dto;
                    break;
                }
            }
        }
        if (foundMovieDto != null) {
            durationMinutes[0] = foundMovieDto.getDurationMinutes() != null ? foundMovieDto.getDurationMinutes() : 120;
            if (foundMovieDto.getGenreNames() != null && !foundMovieDto.getGenreNames().isEmpty()) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    finalGenres[0] = String.join(", ", foundMovieDto.getGenreNames());
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (int s = 0; s < foundMovieDto.getGenreNames().size(); s++) {
                        sb.append(foundMovieDto.getGenreNames().get(s));
                        if (s < foundMovieDto.getGenreNames().size() - 1) sb.append(", ");
                    }
                    finalGenres[0] = sb.toString();
                }
            }
            if (foundMovieDto.getReleaseDate() != null) {
                if (foundMovieDto.getReleaseDate().length() >= 4) {
                    releaseDate[0] = foundMovieDto.getReleaseDate().substring(0, 4);
                } else {
                    releaseDate[0] = foundMovieDto.getReleaseDate();
                }
            }
            if (foundMovieDto.getDescription() != null && !foundMovieDto.getDescription().isEmpty()) {
                description[0] = foundMovieDto.getDescription();
            }
            if (foundMovieDto.getAgeLimit() != null && foundMovieDto.getAgeLimit() > 0) {
                ageLimit[0] = foundMovieDto.getAgeLimit();
            }
            if (foundMovieDto.getCountry() != null && !foundMovieDto.getCountry().isEmpty()) {
                country[0] = foundMovieDto.getCountry();
            }
            if (foundMovieDto.getDirectorName() != null && !foundMovieDto.getDirectorName().isEmpty()) {
                director[0] = foundMovieDto.getDirectorName();
            }
            
            // Build direct language representations based on country
            String countryValue = foundMovieDto.getCountry() != null ? foundMovieDto.getCountry() : "Việt Nam";
            String langValue = "Tiếng Anh (Phụ đề Tiếng Việt)";
            if (countryValue.equalsIgnoreCase("Việt Nam")) {
                langValue = "Tiếng Việt";
            } else if (countryValue.equalsIgnoreCase("Hàn Quốc")) {
                langValue = "Tiếng Hàn (Phụ đề Tiếng Việt)";
            } else if (countryValue.equalsIgnoreCase("Nhật Bản")) {
                langValue = "Tiếng Nhật (Lồng tiếng & Phụ đề)";
            }
            language[0] = langValue;

            if (foundMovieDto.getTrailerUrl() != null && !foundMovieDto.getTrailerUrl().isEmpty()) {
                initialTrailerUrl[0] = foundMovieDto.getTrailerUrl();
            }
        }
        
        // Setup precise cultural representations based on title patterns as fallbacks if not in DB
        String targetVideoId = "vG9tD-Y_R-I"; // Default general fallback: Lật Mặt 7
        String lowercaseTitle = title.toLowerCase();
        if (lowercaseTitle.contains("lật mặt") || lowercaseTitle.contains("lat mat")) {
            targetVideoId = "vG9tD-Y_R-I"; // Lật mặt 7 official trailer
        } else if (lowercaseTitle.contains("avengers")) {
            targetVideoId = "fT4p87PZtGk"; // Avengers: Secret Wars fan/official
        } else if (lowercaseTitle.contains("dune")) {
            targetVideoId = "Way9DexNy3w"; // Dune 3
        } else if (lowercaseTitle.contains("deadpool")) {
            targetVideoId = "I7vN_Zrk02A"; // Deadpool 3
        } else if (lowercaseTitle.contains("mai")) {
            targetVideoId = "ex3N_N0K86A"; // Mai official trailer
        } else if (lowercaseTitle.contains("conan") || lowercaseTitle.contains("manga")) {
            targetVideoId = "b9mKzL15_N8"; // Conan Movie official trailer
        }

        String dbExtractedVideoId = extractYoutubeVideoId(initialTrailerUrl[0]);
        if (dbExtractedVideoId != null) {
            targetVideoId = dbExtractedVideoId;
        }
        final String fallbackVideoId = targetVideoId;

        Runnable updateUi = () -> {
            if (headerTitleTv != null) headerTitleTv.setText(activity.isEnglishActive ? "MOVIE DETAILS" : "CHI TIẾT PHIM");
            if (tagTv != null) {
                if ("COMING_SOON".equalsIgnoreCase(type)) {
                    tagTv.setText(activity.isEnglishActive ? "COMING SOON" : "SẮP CHIẾU");
                    tagTv.setBackgroundColor(Color.parseColor("#F59E0B"));
                } else {
                    tagTv.setText(activity.isEnglishActive ? "NOW SHOWING" : "ĐANG CHIẾU");
                    tagTv.setBackgroundColor(Color.parseColor("#10B981"));
                }
            }

            // Hide old card detail rows container for movies
            if (rowsContainer != null) rowsContainer.setVisibility(View.GONE);
            if (row1 != null) row1.setVisibility(View.GONE);
            if (row2 != null) row2.setVisibility(View.GONE);

            // 1. Bind Subtitle
            TextView subtitleTv = root.findViewById(R.id.tv_detail_subtitle);
            if (subtitleTv != null) {
                String englishTitle = getEnglishTitle(title);
                if (englishTitle != null && !englishTitle.isEmpty()) {
                    subtitleTv.setText(englishTitle);
                    subtitleTv.setVisibility(View.VISIBLE);
                } else {
                    subtitleTv.setVisibility(View.GONE);
                }
            }

            // 2. Bind Badges row (IMDb, Age limit, Release Year)
            View badgesRow = root.findViewById(R.id.layout_detail_badges_row);
            if (badgesRow != null) {
                badgesRow.setVisibility(View.VISIBLE);
            }
            TextView imdbValueTv = root.findViewById(R.id.tv_detail_imdb_value);
            if (imdbValueTv != null) {
                double imdbRating = 0.0;
                String lowerTitle = title.toLowerCase();
                if (lowerTitle.contains("lật mặt") || lowerTitle.contains("lat mat")) imdbRating = 8.8;
                else if (lowerTitle.contains("mai")) imdbRating = 8.2;
                else if (lowerTitle.contains("avengers")) imdbRating = 9.0;
                else if (lowerTitle.contains("dune")) imdbRating = 8.6;
                else if (lowerTitle.contains("conan")) imdbRating = 7.9;
                else if (lowerTitle.contains("mùa hè nồng nhiệt") || lowerTitle.contains("mua he nong nhiet")) imdbRating = 8.5;
                
                imdbValueTv.setText(" " + (imdbRating > 0 ? String.valueOf(imdbRating) : "0.0"));
            }
            TextView ageValueTv = root.findViewById(R.id.badge_detail_age);
            if (ageValueTv != null) {
                ageValueTv.setText("T" + ageLimit[0]);
            }
            TextView yearValueTv = root.findViewById(R.id.badge_detail_year);
            if (yearValueTv != null) {
                yearValueTv.setText(releaseDate[0]);
            }

            // 3. Bind dynamic category pills (genres scroll list)
            View genresScroll = root.findViewById(R.id.layout_detail_genres_scroll);
            LinearLayout genresContainer = root.findViewById(R.id.layout_detail_genres_container);
            if (genresScroll != null && genresContainer != null) {
                genresContainer.removeAllViews();
                String currGenres = finalGenres[0];
                if (currGenres != null && !currGenres.isEmpty()) {
                    genresScroll.setVisibility(View.VISIBLE);
                    String[] genresArray = currGenres.split("[,•|]");
                    for (String g : genresArray) {
                        String trimmed = g.trim();
                        if (trimmed.isEmpty()) continue;
                        TextView gTv = new TextView(getContext());
                        gTv.setText(trimmed);
                        gTv.setTextColor(Color.parseColor("#E2E8F0"));
                        gTv.setTextSize(12);
                        gTv.setTypeface(null, Typeface.BOLD);
                        gTv.setBackgroundResource(R.drawable.bg_genre_pill);
                        gTv.setPadding(30, 12, 30, 12);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        );
                        lp.setMargins(0, 0, 16, 0);
                        gTv.setLayoutParams(lp);
                        genresContainer.addView(gTv);
                    }
                } else {
                    genresScroll.setVisibility(View.GONE);
                }
            }

            // 4. Update Synopsis & heading
            TextView synopsisTitleTv = root.findViewById(R.id.tv_detail_synopsis_title);
            if (synopsisTitleTv != null) {
                synopsisTitleTv.setText(activity.isEnglishActive ? "Introduction:" : "Giới thiệu:");
            }
            if (synopsisTv != null) {
                synopsisTv.setText(description[0]);
                synopsisTv.setVisibility(View.VISIBLE);
            }

            // 5. Update bottom structured metadata fields
            View movieMetadataLayout = root.findViewById(R.id.layout_detail_movie_metadata);
            if (movieMetadataLayout != null) {
                if ("COMING_SOON".equalsIgnoreCase(type)) {
                    movieMetadataLayout.setVisibility(View.GONE);
                } else {
                    movieMetadataLayout.setVisibility(View.VISIBLE);
                    TextView metaDurationTv = root.findViewById(R.id.tv_detail_meta_duration);
                    if (metaDurationTv != null) {
                        metaDurationTv.setText(durationMinutes[0] + (activity.isEnglishActive ? " mins" : " phút"));
                    }
                    TextView metaCountryTv = root.findViewById(R.id.tv_detail_meta_country);
                    if (metaCountryTv != null) {
                        metaCountryTv.setText(country[0]);
                    }
                    TextView metaDirectorTv = root.findViewById(R.id.tv_detail_meta_director);
                    if (metaDirectorTv != null) {
                        metaDirectorTv.setText(director[0]);
                    }
                }
            }

            // 6. Action Button for booking ticket
            if (actionBtn != null) {
                if ("COMING_SOON".equalsIgnoreCase(type)) {
                    actionBtn.setVisibility(View.GONE);
                } else {
                    actionBtn.setVisibility(View.VISIBLE);
                    actionBtn.setText(activity.isEnglishActive ? "BOOK NOW" : "ĐẶT VÉ NGAY");
                    actionBtn.setOnClickListener(v -> {
                        com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment showtimeFrag = new com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment();
                        Bundle bundle = new Bundle();
                        bundle.putString("movie_title", title);
                        Bundle fragmentArgs = getArguments();
                        bundle.putString("movie_summary", fragmentArgs != null ? fragmentArgs.getString("summary", "") : "");
                        bundle.putString("movie_genre", fragmentArgs != null ? fragmentArgs.getString("genre", "") : "");
                        bundle.putString("movie_details", details);
                        bundle.putString("movie_type", type);
                        showtimeFrag.setArguments(bundle);
                        activity.navigateTo(showtimeFrag, false);
                    });
                }
            }
        };

        // Render UI with local database fallbacks
        updateUi.run();

        // Single live Retrofit callback
        com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
        if (api != null) {
            retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> movieCall;
            if ("COMING_SOON".equalsIgnoreCase(type)) {
                movieCall = api.getComingSoonMovies(0, 100);
            } else {
                movieCall = api.getMovies("NOW_SHOWING", 0, 100);
            }
            movieCall.enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>>() {
                @Override
                public void onResponse(
                        retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> call,
                        retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> response) {
                    
                    String liveTrailerUrl = null;
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                        java.util.List<com.ptithcm.movieproject.response.MovieResponseDTO> content = response.body().getData().getContent();
                        if (content != null) {
                            for (com.ptithcm.movieproject.response.MovieResponseDTO dto : content) {
                                if (dto.getTitle() != null && dto.getTitle().equalsIgnoreCase(title)) {
                                    if (dto.getCountry() != null && !dto.getCountry().isEmpty()) {
                                        country[0] = dto.getCountry();
                                        if (dto.getCountry().equalsIgnoreCase("Việt Nam")) {
                                            language[0] = "Tiếng Việt";
                                        } else if (dto.getCountry().equalsIgnoreCase("Hàn Quốc")) {
                                            language[0] = "Tiếng Hàn (Phụ đề Tiếng Việt)";
                                        } else if (dto.getCountry().equalsIgnoreCase("Nhật Bản")) {
                                            language[0] = "Tiếng Nhật (Lồng tiếng & Phụ đề)";
                                        } else {
                                            language[0] = "Tiếng Anh (Phụ đề Tiếng Việt)";
                                        }
                                    }
                                    if (dto.getAgeLimit() != null && dto.getAgeLimit() > 0) {
                                        ageLimit[0] = dto.getAgeLimit();
                                    }
                                    if (dto.getDurationMinutes() != null && dto.getDurationMinutes() > 0) {
                                        durationMinutes[0] = dto.getDurationMinutes();
                                    }
                                    if (dto.getDescription() != null && !dto.getDescription().isEmpty()) {
                                        description[0] = dto.getDescription();
                                    }
                                    if (dto.getReleaseDate() != null && dto.getReleaseDate().length() >= 4) {
                                        releaseDate[0] = dto.getReleaseDate().substring(0, 4);
                                    } else if (dto.getReleaseDate() != null) {
                                        releaseDate[0] = dto.getReleaseDate();
                                    }
                                    if (dto.getDirectorName() != null && !dto.getDirectorName().isEmpty()) {
                                        director[0] = dto.getDirectorName();
                                    }
                                    if (dto.getGenreNames() != null && !dto.getGenreNames().isEmpty()) {
                                        StringBuilder sb = new StringBuilder();
                                        for (int i = 0; i < dto.getGenreNames().size(); i++) {
                                            if (i > 0) sb.append(", ");
                                            sb.append(dto.getGenreNames().get(i));
                                        }
                                        finalGenres[0] = sb.toString();
                                    }
                                    liveTrailerUrl = dto.getTrailerUrl();
                                    break;
                                }
                            }
                        }
                    }
                    
                    // Render UI with latest retrieved data
                    updateUi.run();
                    
                    // Load live YouTube trailer or fallback
                    String finalVideoId = extractYoutubeVideoId(liveTrailerUrl);
                    if (finalVideoId == null) {
                        finalVideoId = fallbackVideoId;
                    }
                    loadYoutubeVideo(webView, finalVideoId);
                }

                @Override
                public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> call, Throwable t) {
                    Log.e(TAG, "API fetch failed, reading fallback video id", t);
                    loadYoutubeVideo(webView, fallbackVideoId);
                }
            });
        } else {
            loadYoutubeVideo(webView, fallbackVideoId);
        }
    }

    private String getEnglishTitle(String title) {
        if (title == null) return "";
        String t = title.toLowerCase();
        if (t.contains("mùa hè nồng nhiệt") || t.contains("mua he nong nhiet")) {
            return "Never-Ending Summer";
        } else if (t.contains("lật mặt 7") || t.contains("lat mat 7")) {
            return "One Wish";
        } else if (t.contains("avengers")) {
            return "Secret Wars";
        } else if (t.contains("dune")) {
            return "Part Three - Messiah";
        } else if (t.contains("deadpool")) {
            return "Deadpool & Wolverine";
        } else if (t.contains("mai")) {
            return "Mai";
        }
        if (title.contains(":")) {
            String[] parts = title.split(":");
            if (parts.length > 1) {
                return parts[1].trim();
            }
        }
        return "";
    }

    private String extractYoutubeVideoId(String ytUrl) {
        if (ytUrl == null || ytUrl.isEmpty()) {
            return null;
        }
        ytUrl = ytUrl.trim();
        
        if (ytUrl.contains("v=")) {
            int index = ytUrl.indexOf("v=");
            String substring = ytUrl.substring(index + 2);
            int ampIndex = substring.indexOf("&");
            if (ampIndex != -1) {
                return substring.substring(0, ampIndex);
            }
            return substring;
        }
        
        if (ytUrl.contains("youtu.be/")) {
            int index = ytUrl.indexOf("youtu.be/");
            return ytUrl.substring(index + 9);
        } else if (ytUrl.contains("youtube.com/embed/")) {
            int index = ytUrl.indexOf("youtube.com/embed/");
            return ytUrl.substring(index + 18);
        } else if (ytUrl.contains("youtube.com/v/")) {
            int index = ytUrl.indexOf("youtube.com/v/");
            return ytUrl.substring(index + 14);
        }
        
        if (ytUrl.startsWith("http://") || ytUrl.startsWith("https://")) {
            int lastSlash = ytUrl.lastIndexOf("/");
            if (lastSlash != -1 && lastSlash < ytUrl.length() - 1) {
                String candidate = ytUrl.substring(lastSlash + 1);
                if (!candidate.contains("?") && !candidate.contains("&") && !candidate.contains("youtube")) {
                    return candidate;
                }
            }
        }
        
        return null;
    }

    private void loadYoutubeVideo(WebView webView, String videoId) {
        String html = "<!DOCTYPE html><html><body style='margin:0;padding:0;background-color:#000;'>" +
                "<iframe width='100%' height='100%' src='https://www.youtube.com/embed/" + videoId + "?autoplay=0&mute=0' " +
                "frameborder='0' allow='accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share' " +
                "allowfullscreen style='position:absolute;top:0;left:0;width:100%;height:100%;'></iframe>" +
                "</body></html>";
        webView.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null);
    }
}
