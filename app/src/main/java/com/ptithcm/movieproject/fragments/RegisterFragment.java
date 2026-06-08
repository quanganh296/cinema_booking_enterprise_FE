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
import com.ptithcm.movieproject.databinding.FragmentRegisterBinding;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;

    public RegisterFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setVisibility(View.VISIBLE);
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) return;

        applyLanguage(activity.isEnglishActive);

        binding.tvGoLogin.setOnClickListener(v -> activity.navigateTo(new LoginFragment(), false));
        binding.btnRegSubmit.setOnClickListener(v -> performRegistration(activity));
    }

    private void applyLanguage(boolean isEnglish) {
        binding.tvRegisterSubtitle.setText(isEnglish ? "Register new account" : "Đăng ký tài khoản mới");
        binding.tilRegName.setHint(isEnglish ? "Full Name" : "Họ và Tên");
        binding.tilRegPhone.setHint(isEnglish ? "Phone Number" : "Số điện thoại");
        binding.tilRegEmail.setHint(isEnglish ? "Email" : "Email");
        binding.tilRegPassword.setHint(isEnglish ? "Password" : "Mật khẩu");
        binding.tilRegConfirmPassword.setHint(isEnglish ? "Confirm password" : "Xác nhận mật khẩu");
        binding.cbRegTerms.setText(isEnglish ? "I agree to the Terms and Conditions of CinePass" : "Tôi đồng ý với các Điều khoản và Chế độ sử dụng của CinePass");
        binding.btnRegSubmit.setText(isEnglish ? "REGISTER" : "ĐĂNG KÝ");
        binding.tvRegisterAlreadyHaveAcc.setText(isEnglish ? "Already have an account? " : "Đã có tài khoản? ");
        binding.tvGoLogin.setText(isEnglish ? "Login now" : "Đăng nhập ngay");
    }

    private void performRegistration(MainActivity activity) {
        String name = binding.etRegName.getText().toString().trim();
        String phone = binding.etRegPhone.getText().toString().trim();
        String email = binding.etRegEmail.getText().toString().trim();
        String password = binding.etRegPassword.getText().toString();
        String confirmPassword = binding.etRegConfirmPassword.getText().toString();
        boolean termsChecked = binding.cbRegTerms.isChecked();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Please fill in all information fields!" : "Vui lòng điền đầy đủ các thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        String emailLower = email.toLowerCase();
        boolean isValidGmail = emailLower.matches("^[a-z0-9.]+@gmail\\.com$");
        if (!isValidGmail) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Invalid email! Gmail must end with @gmail.com and contain no special characters." : "Email không hợp lệ! Gmail phải đúng định dạng (có đuôi @gmail.com ở sau và không chứa ký tự lạ/đặc biệt).", Toast.LENGTH_LONG).show();
            return;
        }

        if (password.length() < 8) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Password must contain at least 8 characters!" : "Mật khẩu phải từ 8 ký tự trở lên!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Passwords do not match!" : "Mật khẩu và ô xác nhận mật khẩu không trùng khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isValidPhone = phone.length() >= 10 && phone.matches("^[0-9]+$");
        if (!isValidPhone) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "Phone number must be at least 10 digits and contain numbers only!" : "Số điện thoại phải bao gồm từ 10 chữ số trở lên và không chứa ký tự khác!", Toast.LENGTH_LONG).show();
            return;
        }

        if (!termsChecked) {
            Toast.makeText(getContext(), activity.isEnglishActive ? "You must agree to the CinePass terms and conditions!" : "Bạn phải tích vào ô đồng ý với các điều khoản để đăng ký thành công!", Toast.LENGTH_LONG).show();
            return;
        }

        MainActivity.User newUser = new MainActivity.User(name, email, phone, password);
        activity.mockUsers.add(newUser);
        activity.saveMockUsersToPrefs();

        Toast.makeText(getContext(), activity.isEnglishActive ? "Registration successful!" : "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
        
        LoginFragment loginFrag = new LoginFragment();
        activity.navigateTo(loginFrag, false);
        
        // Pre-fill fields on the login screen if loaded successfully
        getView().post(() -> {
            // Note: because fragments are re-created, the view is different. We can pass it or simply let user type or pass Bundle.
            // Let's pass args to LoginFragment
            Bundle args = new Bundle();
            args.putString("prefilled_email", email);
            args.putString("prefilled_password", password);
            loginFrag.setArguments(args);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
