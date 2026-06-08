package com.ptithcm.movieproject.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.databinding.FragmentCinemaDetailBinding;

public class CinemaDetailFragment extends Fragment {

    private FragmentCinemaDetailBinding binding;

    public CinemaDetailFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCinemaDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        // Apply language/locale
        applyLanguage(activity.isEnglishActive);

        // Bind incoming arguments
        Bundle args = getArguments();
        if (args != null) {
            String name = args.getString("cinema_name", "");
            String address = args.getString("cinema_address", "");
            String hours = args.getString("cinema_hours", "");
            String phone = args.getString("cinema_phone", "");
            String accent = args.getString("cinema_accent", "#1E3A8A");

            binding.tvCinemaDetailName.setText(name);
            binding.tvCinemaDetailAddress.setText(address);
            binding.tvCinemaDetailHours.setText(hours);
            binding.tvCinemaDetailPhone.setText(phone);
            try {
                binding.layoutCinemaVisualBg.setBackgroundColor(Color.parseColor(accent));
            } catch (Exception e) {
                binding.layoutCinemaVisualBg.setBackgroundColor(Color.parseColor("#1E3A8A"));
            }
        }

        binding.btnCinemaDetailBack.setOnClickListener(v -> {
            activity.navigateTo(new CinemasFragment(), true);
        });
    }

    private void applyLanguage(boolean isEnglish) {
        binding.tvCinemaDetailHeader.setText(isEnglish ? "THEATRE DETAILS" : "CHI TIẾT RẠP CHIẾU");
        binding.tvCinemaDetailTagline.setText(isEnglish ? "Premium cinema booking experience" : "Trải nghiệm đỉnh cao điện ảnh");
        binding.tvCinemaDetailAmenitiesHeader.setText(isEnglish ? "STANDARD AMENITIES" : "TIỆN ÍCH TIÊU CHUẨN RẠP");
        binding.tvCinemaDetailAmenitiesContent.setText(isEnglish ?
            "■ Multi-directional Dolby Atmos surround sound system\n■ Outstanding RGB Laser digital projector technology\n■ Premium comfortable seats with spacious legroom\n■ Varied popcorn and drink concession counters" :
            "■ Hệ thống âm thanh vòm Dolby Atmos đa hướng trung thực\n■ Công nghệ máy chiếu kỹ thuật số Laser RGB sắc nét vượt trội\n■ Ghế ngồi cao cấp, êm ái với không gian để chân rộng rãi\n■ Khu vực quầy bỏng nước đa dạng nhiều hương vị thơm ngon"
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
