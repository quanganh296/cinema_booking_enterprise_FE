package com.ptithcm.movieproject.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.databinding.FragmentItemDetailBinding;

public class ItemDetailFragment extends Fragment {

    private FragmentItemDetailBinding binding;

    public ItemDetailFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentItemDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        Bundle args = getArguments();
        if (args != null) {
            String title = args.getString("title", "");
            String details = args.getString("details", "");
            String summary = args.getString("summary", "");
            String type = args.getString("type", "");

            binding.tvDetailTitle.setText(title);
            binding.tvDetailSynopsis.setText(details);

            boolean isEnglish = activity.isEnglishActive;

            if ("PROMOTIONS".equalsIgnoreCase(type)) {
                binding.tvDetailHeaderTitle.setText(isEnglish ? "PROMOTION DETAILS" : "CHI TIẾT ƯU ĐÃI");
                binding.tvDetailCategoryTag.setText(isEnglish ? "OFFER" : "ƯU ĐÃI");
                binding.tvDetailLabelRow1.setText(isEnglish ? "SUMMARY:" : "TÓM TẮT ƯU ĐÃI:");
                binding.tvDetailValueRow1.setText(summary);
                binding.tvDetailLabelRow2.setText(isEnglish ? "TERMS & CONDITIONS:" : "ĐIỀU KIỆN ÁP DỤNG:");
                binding.tvDetailValueRow2.setText(isEnglish ? "Applies for direct bookings on CinePass app" : "Áp dụng cho giao dịch trực tiếp trên app CinePass");
                binding.btnDetailAction.setText(isEnglish ? "SAVE TO WALLET" : "LƯU VÀO VÍ CỦA TÔI");

                binding.btnDetailAction.setOnClickListener(v -> {
                    if (activity.getCurrentUser() == null) {
                        Toast.makeText(getContext(), isEnglish ? "Please log in to save offers!" : "Vui lòng đăng nhập để lưu ưu đãi!", Toast.LENGTH_SHORT).show();
                        activity.navigateTo(new LoginFragment(), false);
                        return;
                    }
                    activity.savePromotionToWallet(title);
                    Toast.makeText(getContext(), isEnglish ? "Saved promotion to wallet successfully!" : "Đã lưu mã khuyến mãi vào ví của bạn thành công!", Toast.LENGTH_SHORT).show();
                });
            } else { // COMING_SOON
                binding.tvDetailHeaderTitle.setText(isEnglish ? "COMING SOON DETAILS" : "CHI TIẾT PHIM SẮP CHIẾU");
                binding.tvDetailCategoryTag.setText(isEnglish ? "COMING SOON" : "SẮP CHIẾU");
                binding.tvDetailLabelRow1.setText(isEnglish ? "EXPECTED RELEASE DATE:" : "NGÀY KHỞI CHIẾU DỰ KIẾN:");
                binding.tvDetailValueRow1.setText(summary);
                binding.tvDetailLabelRow2.setText(isEnglish ? "GENRE:" : "THỂ LOẠI:");
                binding.tvDetailValueRow2.setText(args.getString("genre", isEnglish ? "Drama/Action" : "Hành động/Kịch tính"));
                binding.btnDetailAction.setText(isEnglish ? "NOTIFY ME ON RELEASE" : "NHẬN THÔNG BÁO KHI CÓ VÉ");

                binding.btnDetailAction.setOnClickListener(v -> {
                    Toast.makeText(getContext(), isEnglish ? "We will notify you when ticket bookings open!" : "Hệ thống sẽ gửi thông báo cho bạn khi phim bắt đầu mở bán vé!", Toast.LENGTH_SHORT).show();
                });
            }
        }

        binding.btnDetailBack.setOnClickListener(v -> {
            activity.navigateTo(new HomeFragment(), true);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
