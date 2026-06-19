package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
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

        if ("COMING_SOON".equalsIgnoreCase(type)) {
            if (headerTitleTv != null) headerTitleTv.setText(activity.isEnglishActive ? "MOVIE DETAILS" : "CHI TIẾT PHIM");
            if (tagTv != null) {
                tagTv.setText(activity.isEnglishActive ? "COMING SOON" : "SẮP CHIẾU");
                tagTv.setBackgroundColor(Color.parseColor("#F59E0B"));
            }
            if (rowsContainer != null) {
                rowsContainer.setVisibility(View.GONE);
            }
            if (row1 != null) row1.setVisibility(View.GONE);
            if (row2 != null) row2.setVisibility(View.GONE);
            
            String description = details;
            if (synopsisTv != null) {
                synopsisTv.setText(description);
                synopsisTv.setVisibility(View.VISIBLE);
            }
            if (actionBtn != null) {
                actionBtn.setVisibility(View.GONE);
            }
        } else if ("NOW_SHOWING".equalsIgnoreCase(type)) {
            if (headerTitleTv != null) headerTitleTv.setText(activity.isEnglishActive ? "MOVIE DETAILS" : "CHI TIẾT PHIM");
            if (tagTv != null) {
                tagTv.setText(activity.isEnglishActive ? "NOW SHOWING" : "ĐANG CHIẾU");
                tagTv.setBackgroundColor(Color.parseColor("#10B981"));
            }
            if (rowsContainer != null) {
                rowsContainer.setVisibility(View.VISIBLE);
            }
            if (row1 != null) row1.setVisibility(View.VISIBLE);
            if (row2 != null) row2.setVisibility(View.VISIBLE);
            
            // Default fallbacks represent system standard values
            final int[] durationMinutes = {120};
            final int[] ageLimit = {18};
            final String[] country = {"Mỹ"};
            final String[] description = {details};
            final String[] language = {"Tiếng Anh (Phụ đề Tiếng Việt)"};

            // SQLite / Local Helper fallback mapper logic
            if (activity.getMovieDbHelper() != null) {
                try {
                    android.database.sqlite.SQLiteDatabase db = activity.getMovieDbHelper().getReadableDatabase();
                    android.database.Cursor cursor = db.query("movies", new String[]{"duration", "genre", "release_date"}, "title = ?", new String[]{title}, null, null, null);
                    if (cursor != null) {
                        if (cursor.moveToFirst()) {
                            durationMinutes[0] = cursor.getInt(0);
                            String dbRelease = cursor.getString(2);
                            if (dbRelease != null && dbRelease.startsWith("T")) {
                                try {
                                    ageLimit[0] = Integer.parseInt(dbRelease.substring(1));
                                } catch (Exception ignored) {}
                            }
                        }
                        cursor.close();
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Failed reading fallback SQlite data", e);
                }
            }
            
            // Setup precise cultural representations based on title patterns
            String lowercaseTitle = title.toLowerCase();
            if (lowercaseTitle.contains("conan") || lowercaseTitle.contains("manga")) {
                country[0] = "Nhật Bản";
                language[0] = "Tiếng Nhật (Lồng tiếng & Phụ đề)";
                ageLimit[0] = 13;
            } else if (lowercaseTitle.contains("parasite") || lowercaseTitle.contains("exhuma")) {
                country[0] = "Hàn Quốc";
                language[0] = "Tiếng Hàn (Phụ đề Tiếng Việt)";
                ageLimit[0] = 18;
            } else if (lowercaseTitle.contains("lat mat") || lowercaseTitle.contains("lật mặt") || lowercaseTitle.contains("mai")) {
                country[0] = "Việt Nam";
                language[0] = "Tiếng Việt";
                ageLimit[0] = 16;
            }

            // Simple UI update helper
            final TextView finalLabel1 = label1Tv;
            final TextView finalValue1 = value1Tv;
            final TextView finalLabel2 = label2Tv;
            final TextView finalValue2 = value2Tv;
            final TextView finalSynopsis = synopsisTv;

            Runnable updateUi = () -> {
                if (finalLabel1 != null) finalLabel1.setText(activity.isEnglishActive ? "COUNTRY / AGE LIMIT:" : "QUỐC GIA & GIỚI HẠN ĐỘ TUỔI:");
                if (finalValue1 != null) {
                    String standardAgeLimit = "T" + ageLimit[0];
                    finalValue1.setText(country[0] + " • " + standardAgeLimit + " (Khán giả trên " + ageLimit[0] + " tuổi)");
                }
                
                if (finalLabel2 != null) finalLabel2.setText(activity.isEnglishActive ? "DURATION & LANGUAGE:" : "THỜI LƯỢNG & NGÔN NGỮ PHIM:");
                if (finalValue2 != null) {
                    finalValue2.setText(durationMinutes[0] + " phút • " + language[0]);
                }
                
                if (finalSynopsis != null) {
                    finalSynopsis.setText(description[0]);
                    finalSynopsis.setVisibility(View.VISIBLE);
                }
            };

            // Run initial UI rendering with fallbacks
            updateUi.run();

            // Fire dynamic async Retrofit API query to fetch properties from Live Database Backend (Java Spring Boot)
            com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
            if (api != null) {
                api.getMovies(null, 0, 100).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>>() {
                    @Override
                    public void onResponse(
                            retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> call,
                            retrofit2.Response<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> response) {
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
                                        // Update UI dynamically with Spring Boot sync data
                                        updateUi.run();
                                        break;
                                    }
                                }
                            }
                        }
                    }

                    @Override
                    public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> call, Throwable t) {
                        Log.e(TAG, "Dynamic properties fetch failed: " + t.getMessage());
                    }
                });
            }

            if (actionBtn != null) {
                actionBtn.setVisibility(View.VISIBLE);
                actionBtn.setText(activity.isEnglishActive ? "BOOK NOW" : "ĐẶT VÉ NGAY");
                actionBtn.setOnClickListener(v -> {
                    com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment showtimeFrag = new com.ptithcm.movieproject.fragments.ShowtimeSelectionFragment();
                    Bundle bundle = new Bundle();
                    bundle.putString("movie_title", title);
                    showtimeFrag.setArguments(bundle);
                    activity.navigateTo(showtimeFrag, false);
                });
            }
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
        }
        
        FrameLayout visualBg = view.findViewById(R.id.layout_detail_visual_bg);
        if (visualBg != null) {
            visualBg.removeAllViews();
            
            if ("COMING_SOON".equalsIgnoreCase(type) || "NOW_SHOWING".equalsIgnoreCase(type)) {
                // Play movie video trailer directly into Layout Detail Visual Bg instead of static poster image
                setupTrailerPlayerDirect(title, visualBg);
            } else {
                ImageView img = new ImageView(getContext());
                img.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
                img.setScaleType(ImageView.ScaleType.CENTER_CROP);
                String posterUrl = activity.getPosterUrlFlexible(title);
                
                // Yêu cầu 2: Loading poster with full error/debug listener
                String resolvedPoster = ImageUtils.resolveImageUrl(posterUrl);
                Log.i(TAG, "Attempting to load Movie poster: " + resolvedPoster);
                
                Glide.with(this)
                    .load(resolvedPoster)
                    .placeholder(R.drawable.ic_ticket)
                    .error(R.drawable.ic_ticket)
                    .listener(new RequestListener<android.graphics.drawable.Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<android.graphics.drawable.Drawable> target, boolean isFirstResource) {
                            Log.e(TAG, "❌ SQLite/API Poster Load Failed for title: " + title + ". Error: " + (e != null ? e.getMessage() : "null"));
                            if (e != null) {
                                e.logRootCauses(TAG);
                            }
                            return false; 
                        }

                        @Override
                        public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model, Target<android.graphics.drawable.Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            Log.i(TAG, "✅ Movie Poster Loaded Successfully for title: " + title);
                            return false;
                        }
                    })
                    .into(img);
                    
                visualBg.addView(img);
            }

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
        
        // Yêu cầu 4: Initialize inline Video Trailer Player in WebView for non-movie promotions or items only
        final View trailerContainer = view.findViewById(R.id.layout_detail_trailer_container);
        final WebView trailerWebView = view.findViewById(R.id.web_detail_trailer_player);
        if (trailerContainer != null) {
            trailerContainer.setVisibility(View.GONE);
        }

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> {
                activity.navigateTo(new com.ptithcm.movieproject.fragments.HomeFragment(), true);
            });
        }
    }

    private void setupTrailerPlayerDirect(String title, FrameLayout visualBg) {
        if (getContext() == null) return;
        
        WebView webView = new WebView(getContext());
        webView.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        
        visualBg.removeAllViews();
        visualBg.addView(webView);

        // Default fallbacks for direct experience if API/DB isn't synced
        String targetVideoId = "vG9tD-Y_R-I"; // Default: Lật mặt 7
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

        // Try to query dynamically from Api Client to see if we can get a live trailerUrl
        com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
        if (api != null) {
            final String fallbackId = targetVideoId;
            api.getMovies(null, 0, 100).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>>() {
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
                                    liveTrailerUrl = dto.getTrailerUrl();
                                    break;
                                }
                            }
                        }
                    }
                    
                    String finalVideoId = extractYoutubeVideoId(liveTrailerUrl);
                    if (finalVideoId == null) {
                        finalVideoId = fallbackId;
                    }
                    
                    loadYoutubeVideo(webView, finalVideoId);
                }

                @Override
                public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> call, Throwable t) {
                    loadYoutubeVideo(webView, fallbackId);
                }
            });
        } else {
            loadYoutubeVideo(webView, targetVideoId);
        }
    }

    private void setupTrailerPlayer(String title, String type, View trailerContainer, WebView webView) {
        // Default fallbacks for direct experience if API/DB isn't synced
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

        // Configure WebView parameters for optimal fullscreen autoplaying video stream
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());

        // Try to query dynamically from Api Client to see if we can get a live trailerUrl
        com.ptithcm.movieproject.api.MovieBookingApi api = com.ptithcm.movieproject.api.ApiClient.getInstance().getApi();
        if (api != null) {
            final String fallbackId = targetVideoId;
            api.getMovies(null, 0, 100).enqueue(new retrofit2.Callback<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>>() {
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
                                    liveTrailerUrl = dto.getTrailerUrl();
                                    break;
                                }
                            }
                        }
                    }
                    
                    String finalVideoId = extractYoutubeVideoId(liveTrailerUrl);
                    if (finalVideoId == null) {
                        finalVideoId = fallbackId;
                    }
                    
                    if (finalVideoId != null) {
                        loadYoutubeVideo(webView, finalVideoId);
                        trailerContainer.setVisibility(View.VISIBLE);
                    } else {
                        trailerContainer.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<com.ptithcm.movieproject.response.ApiResponse<com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO>> call, Throwable t) {
                    // Fall back to targetVideoId
                    if (fallbackId != null) {
                        loadYoutubeVideo(webView, fallbackId);
                        trailerContainer.setVisibility(View.VISIBLE);
                    } else {
                        trailerContainer.setVisibility(View.GONE);
                    }
                }
            });
        } else {
            // Offline/Local lookup fallback
            if (targetVideoId != null) {
                loadYoutubeVideo(webView, targetVideoId);
                trailerContainer.setVisibility(View.VISIBLE);
            } else {
                trailerContainer.setVisibility(View.GONE);
            }
        }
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
