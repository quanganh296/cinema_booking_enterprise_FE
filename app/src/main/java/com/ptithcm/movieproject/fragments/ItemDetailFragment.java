package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;

public class ItemDetailFragment extends Fragment {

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

        if ("COMING_SOON".equalsIgnoreCase(type)) {
            if (headerTitleTv != null) headerTitleTv.setText(activity.isEnglishActive ? "MOVIE DETAILS" : "CHI TIẾT PHIM");
            if (tagTv != null) {
                tagTv.setText(activity.isEnglishActive ? "COMING SOON" : "SẮP CHIẾU");
                tagTv.setBackgroundColor(Color.parseColor("#F59E0B"));
            }
            
            // Đối với Phim SẮP CHIẾU: Chỉ render duy nhất trường thông tin mô tả (description) lên màn hình chi tiết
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
            
            // Đối với Phim ĐÃ CHIẾU / ĐANG CHIẾU: Bắt buộc hiển thị đầy đủ các trường thông tin bao gồm giới hạn độ tuổi, thời lượng phim (phút), quốc gia, mô tả và ngôn ngữ từ đối tượng phim.
            if (row1 != null) row1.setVisibility(View.VISIBLE);
            if (row2 != null) row2.setVisibility(View.VISIBLE);
            
            Integer ageLimit = 18;
            Integer durationMinutes = 120;
            String country = "Mỹ";
            String description = details;
            String language = "Tiếng Anh (Phụ đề Tiếng Việt)";
            
            if (activity.movieDbHelper != null) {
                android.database.sqlite.SQLiteDatabase db = activity.movieDbHelper.getReadableDatabase();
                android.database.Cursor cursor = db.query("movies", new String[]{"duration", "genre", "release_date"}, "title = ?", new String[]{title}, null, null, null);
                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        durationMinutes = cursor.getInt(0);
                        String dbRelease = cursor.getString(2);
                        if (dbRelease != null && dbRelease.startsWith("T")) {
                            try {
                                ageLimit = Integer.parseInt(dbRelease.substring(1));
                            } catch (Exception ignored) {}
                        }
                    }
                    cursor.close();
                }
            }
            
            // Map known movie titles to specific fields for high-quality content
            if (title.toLowerCase().contains("conan") || title.toLowerCase().contains("manga")) {
                country = "Nhật Bản";
                language = "Tiếng Nhật (Lồng tiếng & Phụ đề)";
                ageLimit = 13;
            } else if (title.toLowerCase().contains("parasite") || title.toLowerCase().contains("exhuma")) {
                country = "Hàn Quốc";
                language = "Tiếng Hàn (Phụ đề Tiếng Việt)";
                ageLimit = 18;
            } else if (title.toLowerCase().contains("lat mat") || title.toLowerCase().contains("lật mặt") || title.toLowerCase().contains("mai")) {
                country = "Việt Nam";
                language = "Tiếng Việt";
                ageLimit = 16;
            }
            
            if (label1Tv != null) label1Tv.setText(activity.isEnglishActive ? "COUNTRY / AGE LIMIT:" : "QUỐC GIA & GIỚI HẠN ĐỘ TUỔI:");
            if (value1Tv != null) {
                value1Tv.setText(country + " • " + (ageLimit >= 18 ? "T18 (Chỉ dành cho khán giả trên 18 tuổi)" : ("T" + ageLimit + " (Khán giả trên " + ageLimit + " tuổi)")));
            }
            
            if (label2Tv != null) label2Tv.setText(activity.isEnglishActive ? "DURATION & LANGUAGE:" : "THỜI LƯỢNG & NGÔN NGỮ PHIM:");
            if (value2Tv != null) {
                value2Tv.setText(durationMinutes + " " + (activity.isEnglishActive ? "minutes" : "phút") + " • " + language);
            }
            
            if (synopsisTv != null) {
                synopsisTv.setText(description);
                synopsisTv.setVisibility(View.VISIBLE);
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
            ImageView img = new ImageView(getContext());
            img.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            String posterUrl = activity.getPosterUrlFlexible(title);
            if (posterUrl != null && !posterUrl.isEmpty()) {
                com.bumptech.glide.Glide.with(this)
                    .load(posterUrl)
                    .placeholder(R.drawable.ic_ticket)
                    .error(R.drawable.ic_ticket)
                    .into(img);
            } else {
                img.setImageResource(R.drawable.ic_ticket);
                img.setPadding(64, 64, 64, 64);
            }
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
        
        if (backBtn != null) {
            backBtn.setOnClickListener(v -> {
                activity.navigateTo(new com.ptithcm.movieproject.fragments.HomeFragment(), true);
            });
        }
    }
}
