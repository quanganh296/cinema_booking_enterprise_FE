package com.ptithcm.movieproject.fragments;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.MainActivity;
import com.ptithcm.movieproject.R;

public class ProfileFragment extends Fragment {

    private MainActivity activity;

    private final androidx.activity.result.ActivityResultLauncher<String> getContentLauncher =
        registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.GetContent(), uri -> {
            if (uri != null && activity != null && activity.currentUser != null) {
                handleSelectedAvatarUri(uri);
            }
        });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        activity = (MainActivity) getActivity();
        if (activity != null) {
            View view = activity.getTabProfileView();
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
        if (view.getParent() instanceof android.view.View && ((android.view.View) view.getParent()).getId() == com.ptithcm.movieproject.R.id.tab_container) {
            view.setVisibility(View.VISIBLE);
        } else {
            view.setVisibility(View.GONE);
        }
        activity = (MainActivity) getActivity();
        if (activity == null && view.getContext() instanceof MainActivity) {
            activity = (MainActivity) view.getContext();
        }
        if (activity == null) return;

        View layoutLoggedIn = view.findViewById(R.id.layout_profile_logged_in);
        View layoutGuest = view.findViewById(R.id.layout_profile_guest);

        if (activity.currentUser == null) {
            if (layoutLoggedIn != null) layoutLoggedIn.setVisibility(View.GONE);
            if (layoutGuest != null) layoutGuest.setVisibility(View.VISIBLE);

            TextView tvGuestTitle = view.findViewById(R.id.tv_profile_guest_title);
            TextView tvGuestMsg = view.findViewById(R.id.tv_profile_guest_msg);
            Button btnGuestLogin = view.findViewById(R.id.btn_profile_guest_login);

            if (tvGuestTitle != null) {
                tvGuestTitle.setText(activity.isEnglishActive ? "Login" : "Đăng nhập");
            }
            if (tvGuestMsg != null) {
                tvGuestMsg.setText(activity.isEnglishActive ? 
                    "Log in is required to view your profile." : 
                    "Yêu cầu đăng nhập để xem hồ sơ.");
            }
            if (btnGuestLogin != null) {
                btnGuestLogin.setText(activity.isEnglishActive ? "LOG IN NOW" : "ĐĂNG NHẬP NGAY");
                btnGuestLogin.setOnClickListener(v -> {
                    activity.loginRedirectFragment = this;
                    activity.binding.layoutAppContent.setVisibility(View.GONE);
                    activity.binding.layoutLogin.setVisibility(View.VISIBLE);
                    activity.binding.layoutRegister.setVisibility(View.GONE);
                });
            }
            return;
        }

        if (layoutLoggedIn != null) layoutLoggedIn.setVisibility(View.VISIBLE);
        if (layoutGuest != null) layoutGuest.setVisibility(View.GONE);
        
        TextView tvProfileName = view.findViewById(R.id.tv_profile_name);
        TextView tvProfileMembership = view.findViewById(R.id.tv_profile_membership);
        TextView tvProfileDetails = view.findViewById(R.id.tv_profile_details);
        Button btnLogout = view.findViewById(R.id.btn_profile_logout);
        Button btnChangePass = view.findViewById(R.id.btn_profile_change_pass);
        
        if (tvProfileName != null) {
            tvProfileName.setText(activity.currentUser.name != null ? activity.currentUser.name : "");
        }
        if (tvProfileMembership != null) {
            String membershipText = activity.currentUser.rank + " • " + activity.currentUser.points + " CP\n" + (activity.isEnglishActive ? "(Tap avatar to change)" : "(Bấm vào ảnh đại diện để thay đổi)");
            tvProfileMembership.setText(membershipText);
        }
        if (tvProfileDetails != null) {
            String details = (activity.isEnglishActive ? "Email: " : "Email: ") + (activity.currentUser.email != null ? activity.currentUser.email : "") + 
                             (activity.isEnglishActive ? "\nPhone: " : "\nSố điện thoại: ") + (activity.currentUser.phone != null ? activity.currentUser.phone : "") + 
                             (activity.isEnglishActive ? "\nGender: Male" : "\nGiới tính: Nam");
            tvProfileDetails.setText(details);
        }

        // Setup Avatar clicks and retrieve from DB
        if (activity.currentUser.avatarUriString == null || activity.currentUser.avatarUriString.isEmpty()) {
            if (activity.movieDbHelper != null) {
                activity.currentUser.avatarUriString = activity.movieDbHelper.getUserAvatar(activity.currentUser.email);
            }
        }
        displayAvatar(activity.currentUser.avatarUriString);

        View avatarContainer = view.findViewById(R.id.panel_profile_avatar_container);
        if (avatarContainer != null) {
            avatarContainer.setClickable(true);
            avatarContainer.setFocusable(true);
            avatarContainer.setOnClickListener(v -> {
                getContentLauncher.launch("image/*");
            });
        }
        
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                // Change current user status
                activity.currentUser = null;
                
                // Clear active authentication token
                com.ptithcm.movieproject.api.ApiClient.getInstance().setAuthToken(null);
                
                // Clear persistent SharedPreferences login session
                activity.clearUserSession();
                
                // Reset layouts safely
                activity.binding.layoutAppContent.setVisibility(View.VISIBLE);
                activity.binding.layoutLogin.setVisibility(View.GONE);
                activity.binding.layoutRegister.setVisibility(View.GONE);
                
                // Redirect user to Home tab as guest
                activity.navigateTo(new HomeFragment(), true);
                activity.updateBottomNavigationFocus(activity.binding.navBtnHome);
                
                android.widget.Toast.makeText(activity, 
                    activity.isEnglishActive ? "Logged out successfully" : "Đăng xuất thành công", 
                    android.widget.Toast.LENGTH_SHORT).show();
            });
        }
        
        if (btnChangePass != null) {
            btnChangePass.setOnClickListener(v -> {
                // Show change password Layout
                activity.binding.layoutChangePassword.setVisibility(View.VISIBLE);
                
                // Clear any edits
                activity.binding.etCpOld.setText("");
                activity.binding.etCpNew.setText("");
                activity.binding.etCpConfirm.setText("");
                
                activity.binding.btnCpBack.setOnClickListener(vBack -> {
                    activity.binding.layoutChangePassword.setVisibility(View.GONE);
                });
                
                activity.binding.btnCpSubmit.setOnClickListener(vSubmit -> {
                    String oldPass = activity.binding.etCpOld.getText().toString().trim();
                    String newPass = activity.binding.etCpNew.getText().toString().trim();
                    String confPass = activity.binding.etCpConfirm.getText().toString().trim();
                    
                    if (oldPass.isEmpty()) {
                        activity.binding.etCpOld.setError(activity.isEnglishActive ? "Please enter current password" : "Vui lòng nhập mật khẩu hiện tại");
                        return;
                    }
                    if (!oldPass.equals(activity.currentUser.password)) {
                        activity.binding.etCpOld.setError(activity.isEnglishActive ? "Incorrect current password" : "Mật khẩu hiện tại không chính xác");
                        return;
                    }
                    if (newPass.isEmpty()) {
                        activity.binding.etCpNew.setError(activity.isEnglishActive ? "Please enter new password" : "Vui lòng nhập mật khẩu mới");
                        return;
                    }
                    if (newPass.length() < 6) {
                        activity.binding.etCpNew.setError(activity.isEnglishActive ? "Password must consist of at least 6 characters" : "Mật khẩu mới tối thiểu 6 ký tự");
                        return;
                    }
                    if (!newPass.equals(confPass)) {
                        activity.binding.etCpConfirm.setError(activity.isEnglishActive ? "Passwords do not match" : "Mật khẩu xác nhận không khớp");
                        return;
                    }
                    
                    // Update password
                    activity.currentUser.password = newPass;
                    activity.saveMockUsersToPrefs();
                    
                    Toast.makeText(getContext(), activity.isEnglishActive ? "Password updated successfully" : "Thay đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                    activity.binding.layoutChangePassword.setVisibility(View.GONE);
                });
            });
        }
    }

    private void handleSelectedAvatarUri(Uri uri) {
        try {
            if (getContext() == null || activity == null || activity.currentUser == null) return;
            java.io.InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
            if (inputStream != null) {
                java.io.File avatarDir = new java.io.File(getContext().getFilesDir(), "avatars");
                if (!avatarDir.exists()) {
                    avatarDir.mkdirs();
                }
                // Use email as unique file name
                String safeEmail = activity.currentUser.email.replaceAll("[^a-zA-Z0-9]", "_");
                java.io.File destinationFile = new java.io.File(avatarDir, "avatar_" + safeEmail + ".png");
                java.io.FileOutputStream outputStream = new java.io.FileOutputStream(destinationFile);
                
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.close();
                inputStream.close();
                
                String path = destinationFile.getAbsolutePath();
                
                // Save to SQLite Database
                if (activity.movieDbHelper != null) {
                    activity.movieDbHelper.saveUserAvatar(activity.currentUser.email, path);
                }
                
                // Also update memory state
                activity.currentUser.avatarUriString = path;
                activity.saveUserSession(activity.currentUser, com.ptithcm.movieproject.api.ApiClient.getInstance().getAuthToken());
                
                // Refresh UI
                displayAvatar(path);
                
                Toast.makeText(getContext(), 
                    activity.isEnglishActive ? "Avatar updated successfully!" : "Cập nhật ảnh đại diện thành công!", 
                    Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), 
                activity.isEnglishActive ? "Failed to update avatar: " + e.getMessage() : "Lỗi cập nhật ảnh đại diện: " + e.getMessage(), 
                Toast.LENGTH_LONG).show();
        }
    }

    private void displayAvatar(String path) {
        if (getView() == null) return;
        android.widget.ImageView imgAvatar = getView().findViewById(R.id.img_profile_avatar);
        if (imgAvatar == null) return;
        
        if (path != null && !path.isEmpty()) {
            java.io.File file = new java.io.File(path);
            if (file.exists()) {
                try {
                    android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeFile(file.getAbsolutePath());
                    if (bitmap != null) {
                        imgAvatar.setImageBitmap(bitmap);
                        imgAvatar.setPadding(0, 0, 0, 0); 
                        imgAvatar.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                    } else {
                        imgAvatar.setImageResource(R.drawable.ic_profile);
                        imgAvatar.setPadding(12, 12, 12, 12);
                        imgAvatar.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    imgAvatar.setImageResource(R.drawable.ic_profile);
                    imgAvatar.setPadding(12, 12, 12, 12);
                    imgAvatar.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
                }
            } else {
                imgAvatar.setImageResource(R.drawable.ic_profile);
                imgAvatar.setPadding(12, 12, 12, 12);
                imgAvatar.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
            }
        } else {
            imgAvatar.setImageResource(R.drawable.ic_profile);
            imgAvatar.setPadding(12, 12, 12, 12);
            imgAvatar.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
        }
    }
}
