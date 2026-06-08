package com.ptithcm.movieproject.fragments;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.databinding.FragmentProfileBinding;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;

    private final ActivityResultLauncher<Intent> avatarPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    Uri selectedAvatarUri = result.getData().getData();
                    MainActivity activity = (MainActivity) getActivity();
                    if (activity != null && activity.getCurrentUser() != null) {
                        activity.getCurrentUser().avatarUriString = selectedAvatarUri.toString();
                        activity.saveMockUsersToPrefs();
                        loadUserData(activity);
                        Toast.makeText(getContext(), activity.isEnglishActive ? "Avatar updated successfully!" : "Cập nhật ảnh đại diện thành công!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    public ProfileFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        if (activity.getCurrentUser() == null) {
            activity.loginRedirectFragment = this;
            activity.navigateTo(new LoginFragment(), true);
            return;
        }

        applyLanguage(activity.isEnglishActive);
        loadUserData(activity);
    }

    private void applyLanguage(boolean isEnglish) {
        binding.tvProfileHeader.setText(isEnglish ? "MY PROFILE" : "HỒ SƠ CỦA TÔI");
        binding.btnProfileChangePass.setText(isEnglish ? "Change Password" : "Thay Đổi Mật Khẩu");
        binding.btnProfileLogout.setText(isEnglish ? "Log Out" : "Đăng xuất");
    }

    private void loadUserData(MainActivity activity) {
        MainActivity.User currentUser = activity.getCurrentUser();
        boolean isEnglish = activity.isEnglishActive;

        if (currentUser == null) {
            binding.tvProfileName.setText(isEnglish ? "Login / Sign Up" : "Đăng nhập");
            View.OnClickListener loginRedirect = v -> {
                activity.isBookingPending = false;
                activity.navigateTo(new LoginFragment(), false);
            };
            binding.tvProfileName.setOnClickListener(loginRedirect);

            binding.panelProfileAvatarContainer.setCardBackgroundColor(Color.parseColor("#E4E6EB"));
            binding.panelProfileAvatarContainer.setOnClickListener(loginRedirect);
            binding.panelProfileAvatarContainer.setClickable(true);

            binding.imgProfileAvatar.setOnClickListener(loginRedirect);
            binding.imgProfileAvatar.setClickable(true);
            binding.imgProfileAvatar.setColorFilter(Color.parseColor("#8A8D91"));
            binding.imgProfileAvatar.setImageResource(R.drawable.ic_profile);
            int paddingDp = (int)(12 * getResources().getDisplayMetrics().density);
            binding.imgProfileAvatar.setPadding(paddingDp, paddingDp, paddingDp, paddingDp);
            binding.imgProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_INSIDE);

            binding.tvProfileMembership.setVisibility(View.GONE);
            binding.tvProfileDetails.setVisibility(View.GONE);
            binding.btnProfileChangePass.setVisibility(View.GONE);
            binding.btnProfileLogout.setVisibility(View.GONE);
        } else {
            binding.tvProfileName.setText(currentUser.name);
            binding.tvProfileName.setOnClickListener(null);
            binding.tvProfileName.setClickable(false);

            View.OnClickListener selectAvatarListener = v -> {
                Intent selectImageIntent = new Intent(Intent.ACTION_GET_CONTENT);
                selectImageIntent.setType("image/*");
                avatarPickerLauncher.launch(Intent.createChooser(selectImageIntent, isEnglish ? "Select avatar photo" : "Chọn hình ảnh đại diện từ điện thoại"));
            };

            binding.panelProfileAvatarContainer.setCardBackgroundColor(Color.parseColor("#E11D48"));
            binding.panelProfileAvatarContainer.setOnClickListener(selectAvatarListener);
            binding.panelProfileAvatarContainer.setClickable(true);

            binding.imgProfileAvatar.setOnClickListener(selectAvatarListener);
            binding.imgProfileAvatar.setClickable(true);

            if (currentUser.avatarUriString != null) {
                try {
                    Uri avatarUri = Uri.parse(currentUser.avatarUriString);
                    binding.imgProfileAvatar.clearColorFilter();
                    binding.imgProfileAvatar.setPadding(0, 0, 0, 0);
                    binding.imgProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    binding.imgProfileAvatar.setImageURI(avatarUri);
                } catch (Exception e) {
                    e.printStackTrace();
                    int paddingDp = (int)(12 * getResources().getDisplayMetrics().density);
                    binding.imgProfileAvatar.setPadding(paddingDp, paddingDp, paddingDp, paddingDp);
                    binding.imgProfileAvatar.setImageResource(R.drawable.ic_profile);
                    binding.imgProfileAvatar.setColorFilter(Color.parseColor("#FFFFFF"));
                    binding.imgProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                }
            } else {
                int paddingDp = (int)(12 * getResources().getDisplayMetrics().density);
                binding.imgProfileAvatar.setPadding(paddingDp, paddingDp, paddingDp, paddingDp);
                binding.imgProfileAvatar.setImageResource(R.drawable.ic_profile);
                binding.imgProfileAvatar.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.imgProfileAvatar.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            }

            binding.tvProfileMembership.setVisibility(View.VISIBLE);
            binding.tvProfileMembership.setText(currentUser.rank + " • " + currentUser.points + " CP");

            binding.tvProfileDetails.setVisibility(View.VISIBLE);
            binding.tvProfileDetails.setText(isEnglish ?
                ("Email: " + currentUser.email + "\nPhone: " + currentUser.phone + "\nGender: Male") :
                ("Email: " + currentUser.email + "\nSố điện thoại: " + currentUser.phone + "\nGiới tính: Nam")
            );

            binding.btnProfileChangePass.setVisibility(View.VISIBLE);
            binding.btnProfileChangePass.setOnClickListener(v -> {
                activity.navigateTo(new ChangePasswordFragment(), false);
            });

            binding.btnProfileLogout.setVisibility(View.VISIBLE);
            binding.btnProfileLogout.setOnClickListener(v -> {
                activity.setCurrentUser(null);
                activity.saveMockUsersToPrefs();
                activity.loadUserData();
                Toast.makeText(getContext(), isEnglish ? "Logged out successfully!" : "Đăng xuất thành công!", Toast.LENGTH_SHORT).show();
                activity.navigateTo(new HomeFragment(), true);
                activity.updateBottomNavigationFocus(activity.binding.navBtnHome);
            });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
