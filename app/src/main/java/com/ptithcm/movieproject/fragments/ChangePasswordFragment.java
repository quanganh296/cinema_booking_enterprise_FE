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
import com.ptithcm.movieproject.databinding.FragmentChangePasswordBinding;

public class ChangePasswordFragment extends Fragment {

    private FragmentChangePasswordBinding binding;

    public ChangePasswordFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChangePasswordBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        applyLanguage(activity.isEnglishActive);

        binding.btnCpBack.setOnClickListener(v -> {
            activity.navigateTo(new ProfileFragment(), true);
            activity.updateBottomNavigationFocus(activity.binding.navBtnProfile);
        });
        
        binding.btnCpSubmit.setOnClickListener(v -> performChangePassword(activity));
    }

    private void applyLanguage(boolean isEnglish) {
        binding.tvCpHeader.setText(isEnglish ? "CHANGE PASSWORD" : "THAY ĐỔI MẬT KHẨU");
        binding.tilCpOld.setHint(isEnglish ? "Current password" : "Mật khẩu hiện tại");
        binding.tilCpNew.setHint(isEnglish ? "New password (Minimum 6 characters)" : "Mật khẩu mới (Tối thiểu 6 ký tự)");
        binding.tilCpConfirm.setHint(isEnglish ? "Confirm new password" : "Xác nhận mật khẩu mới");
        binding.btnCpSubmit.setText(isEnglish ? "SAVE CHANGES" : "LƯU THAY ĐỔI");
    }

    private void performChangePassword(MainActivity activity) {
        if (activity.currentUser == null) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Invalid user session!" : "Trạng thái người dùng không hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        String oldPass = binding.etCpOld.getText().toString();
        String newPass = binding.etCpNew.getText().toString();
        String confirmPass = binding.etCpConfirm.getText().toString();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Please enter complete passwords!" : "Vui lòng nhập đầy đủ mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!oldPass.equals(activity.currentUser.password)) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Current password is incorrect!" : "Mật khẩu hiện tại không chính xác!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPass.length() < 6) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "New password must be at least 6 characters!" : "Mật khẩu mới tối thiểu 6 ký tự!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Confirm password does not match!" : "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        activity.currentUser.password = newPass;
        for (MainActivity.User u : activity.mockUsers) {
            if (u.email.equalsIgnoreCase(activity.currentUser.email)) {
                u.password = newPass;
                break;
            }
        }
        activity.saveMockUsersToPrefs();
        Toast.makeText(getContext(), activity.isEnglishActive ? "Password changed successfully!" : "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
        
        activity.navigateTo(new ProfileFragment(), true);
        activity.updateBottomNavigationFocus(activity.binding.navBtnProfile);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
