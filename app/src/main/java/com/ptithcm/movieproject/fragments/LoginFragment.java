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
import com.ptithcm.movieproject.databinding.FragmentLoginBinding;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;

    public LoginFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        applyLanguage(activity.isEnglishActive);

        Bundle args = getArguments();
        if (args != null) {
            String prefilledEmail = args.getString("prefilled_email");
            String prefilledPassword = args.getString("prefilled_password");
            if (prefilledEmail != null) binding.etLoginEmail.setText(prefilledEmail);
            if (prefilledPassword != null) binding.etLoginPassword.setText(prefilledPassword);
        }

        binding.tvGoRegister.setOnClickListener(v -> activity.navigateTo(new RegisterFragment(), false));
        binding.btnLoginSubmit.setOnClickListener(v -> performLogin(activity));
        binding.btnLoginGuest.setOnClickListener(v -> performGuestAccess(activity));
    }

    private void applyLanguage(boolean isEnglish) {
        binding.tvLoginSubtitle.setText(isEnglish ? "Log in to your account" : "Đăng nhập tài khoản của bạn");
        binding.tilLoginEmail.setHint(isEnglish ? "Email" : "Email");
        binding.tilLoginPassword.setHint(isEnglish ? "Password" : "Mật khẩu");
        binding.btnLoginSubmit.setText(isEnglish ? "LOGIN" : "ĐĂNG NHẬP");
        binding.tvLoginDontHaveAcc.setText(isEnglish ? "Don't have an account? " : "Chưa có tài khoản? ");
        binding.tvGoRegister.setText(isEnglish ? "Register now" : "Đăng ký ngay");
        binding.btnLoginGuest.setText(isEnglish ? "Continue as Guest" : "Trải nghiệm trước với tư cách Khách");
    }

    private void performLogin(MainActivity activity) {
        String email = binding.etLoginEmail.getText().toString().trim();
        String password = binding.etLoginPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Please enter complete email and password!" : "Vui lòng nhập đầy đủ email và mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        String emailLower = email.toLowerCase();
        boolean isValidGmail = emailLower.matches("^[a-z0-9.]+@gmail\\.com$");
        if (!isValidGmail) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Email is not correct format (@gmail.com) or contains special characters!" : "Email không đúng định dạng (@gmail.com) hoặc chứa ký tự đặc biệt!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 8) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Password must contain at least 8 characters!" : "Mật khẩu phải chứa ít nhất 8 ký tự!", Toast.LENGTH_SHORT).show();
            return;
        }

        MainActivity.User found = null;
        for (MainActivity.User u : activity.mockUsers) {
            if (u.email.equalsIgnoreCase(email) && u.password.equals(password)) {
                found = u;
                break;
            }
        }

        if (found != null) {
            activity.currentUser = found;
            Toast.makeText(getContext(), activity.isEnglishActive ? "Login successful!" : "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
            activity.loadUserData();
            if (activity.isBookingPending) {
                activity.isBookingPending = false;
                activity.navigateTo(new BookingFragment(), false);
            } else if (activity.loginRedirectFragment != null) {
                Fragment target = activity.loginRedirectFragment;
                activity.loginRedirectFragment = null;
                boolean showShell = (target instanceof TicketsFragment || target instanceof ProfileFragment);
                activity.navigateTo(target, showShell);
                if (target instanceof TicketsFragment) {
                    activity.updateBottomNavigationFocus(activity.binding.navBtnTickets);
                } else if (target instanceof ProfileFragment) {
                    activity.updateBottomNavigationFocus(activity.binding.navBtnProfile);
                }
            } else {
                activity.navigateTo(new HomeFragment(), true);
                activity.updateBottomNavigationFocus(activity.binding.navBtnHome);
            }
        } else {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Login failed. Incorrect email or password!" : "Đăng nhập thất bại. Tài khoản hoặc mật khẩu không chính xác!", Toast.LENGTH_SHORT).show();
        }
    }

    private void performGuestAccess(MainActivity activity) {
        activity.currentUser = null;
        Toast.makeText(getContext(), activity.isEnglishActive ? "Browsing as Guest!" : "Trải nghiệm rạp phim với tư cách Khách!", Toast.LENGTH_SHORT).show();
        activity.loadUserData();
        activity.loginRedirectFragment = null;
        if (activity.isBookingPending) {
            activity.isBookingPending = false;
            activity.navigateTo(new BookingFragment(), false);
        } else {
            activity.navigateTo(new HomeFragment(), true);
            activity.updateBottomNavigationFocus(activity.binding.navBtnHome);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
