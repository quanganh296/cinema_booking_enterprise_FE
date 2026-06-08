package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.databinding.FragmentCinemasBinding;
import com.google.android.material.card.MaterialCardView;

public class CinemasFragment extends Fragment {

    private FragmentCinemasBinding binding;

    public CinemasFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCinemasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        activity.initializeCinemasList();
        renderCinemas(activity);
    }

    private void renderCinemas(MainActivity activity) {
        binding.tvCinemasHeader.setText(activity.isEnglishActive ? "CINEPASS THEATRE SYSTEM" : "HỆ THỐNG RẠP CINEPASS");
        binding.layoutCinemasListContainer.removeAllViews();
        float density = getResources().getDisplayMetrics().density;

        for (final MainActivity.Cinema cinema : activity.getCinemasList()) {
            MaterialCardView card = new MaterialCardView(getContext());
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardLp.setMargins(0, 0, 0, (int) (16 * density));
            card.setLayoutParams(cardLp);
            card.setRadius(12 * density);
            card.setStrokeWidth(0);
            card.setCardElevation(0);
            card.setCardBackgroundColor(Color.parseColor("#131520"));

            LinearLayout cardInner = new LinearLayout(getContext());
            cardInner.setOrientation(LinearLayout.VERTICAL);
            cardInner.setPadding((int) (18 * density), (int) (18 * density), (int) (18 * density), (int) (18 * density));

            TextView mName = new TextView(getContext());
            mName.setText(cinema.name);
            mName.setTextColor(Color.parseColor("#E11D48"));
            mName.setTypeface(null, android.graphics.Typeface.BOLD);
            mName.setTextSize(16);
            cardInner.addView(mName);

            TextView mAddress = new TextView(getContext());
            mAddress.setText(cinema.address);
            mAddress.setTextColor(Color.parseColor("#CBD5E0"));
            mAddress.setTextSize(13);
            mAddress.setPadding(0, (int) (6 * density), 0, 0);
            cardInner.addView(mAddress);

            TextView mHours = new TextView(getContext());
            mHours.setText((activity.isEnglishActive ? "Opening Hours: " : "Giờ mở cửa: ") + cinema.hours);
            mHours.setTextColor(Color.parseColor("#A0AEC0"));
            mHours.setTextSize(12);
            mHours.setPadding(0, (int) (14 * density), 0, 0);
            cardInner.addView(mHours);

            TextView mPhone = new TextView(getContext());
            mPhone.setText((activity.isEnglishActive ? "Hotline: " : "Đường dây nóng: ") + cinema.phone);
            mPhone.setTextColor(Color.parseColor("#A0AEC0"));
            mPhone.setTextSize(12);
            mPhone.setPadding(0, (int) (2 * density), 0, 0);
            cardInner.addView(mPhone);

            TextView mAction = new TextView(getContext());
            mAction.setText(activity.isEnglishActive ? "■ TAP TO VIEW DETAILS" : "■ BẤM XEM CHI TIẾT & HÌNH ẢNH");
            mAction.setTextColor(Color.parseColor("#E11D48"));
            mAction.setTextSize(11);
            mAction.setTypeface(null, android.graphics.Typeface.BOLD);
            mAction.setPadding(0, (int) (14 * density), 0, 0);
            cardInner.addView(mAction);

            card.addView(cardInner);

            card.setOnClickListener(v -> {
                CinemaDetailFragment detailFrag = new CinemaDetailFragment();
                Bundle args = new Bundle();
                args.putString("cinema_name", cinema.name);
                args.putString("cinema_address", cinema.address);
                args.putString("cinema_hours", cinema.hours);
                args.putString("cinema_phone", cinema.phone);
                args.putString("cinema_accent", cinema.accentColor);
                detailFrag.setArguments(args);
                activity.navigateTo(detailFrag, false);
            });

            binding.layoutCinemasListContainer.addView(card);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
