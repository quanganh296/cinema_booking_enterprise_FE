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
        if (synopsisTv != null) synopsisTv.setText(details);
        
        if ("COMING_SOON".equalsIgnoreCase(type)) {
            if (headerTitleTv != null) headerTitleTv.setText(activity.isEnglishActive ? "MOVIE DETAILS" : "CHI TIẾT PHIM");
            if (tagTv != null) {
                tagTv.setText(activity.isEnglishActive ? "COMING SOON" : "SẮP CHIẾU");
                tagTv.setBackgroundColor(Color.parseColor("#F59E0B"));
            }
            if (label1Tv != null) label1Tv.setText(activity.isEnglishActive ? "EXPECTED RELEASE:" : "DỰ KIẾN KHỞI CHIẾU:");
            if (value1Tv != null) value1Tv.setText(summary);
            if (label2Tv != null) label2Tv.setText(activity.isEnglishActive ? "GENRE / CLASSIFICATION:" : "THỂ LOẠI / PHÂN LOẠI:");
            if (value2Tv != null) value2Tv.setText(genre);
            if (actionBtn != null) {
                actionBtn.setText(activity.isEnglishActive ? "REGISTER NOTIFICATION" : "ĐĂNG KÝ NHẬN TIN");
                actionBtn.setOnClickListener(v -> {
                    Toast.makeText(getContext(), activity.isEnglishActive ? "Alert register completed!" : "Đăng ký nhận báo tin phim thành công!", Toast.LENGTH_SHORT).show();
                });
            }
        } else {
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
                actionBtn.setText(activity.isEnglishActive ? "SAVE OFFER TO WALLET" : "LƯU ƯU ĐÃI VÀO VÍ");
                actionBtn.setOnClickListener(v -> {
                    activity.savePromotionToWallet(title);
                    Toast.makeText(getContext(), activity.isEnglishActive ? "Promotion saved successfully!" : "Lưu ưu đãi thành công!", Toast.LENGTH_SHORT).show();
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
