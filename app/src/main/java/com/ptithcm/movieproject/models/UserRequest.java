package com.ptithcm.movieproject.models;

public class UserRequest {
    private String email;
    private String phone;
    private String password;
    private String fullName;
    private String avatarUrl;
    private String dateOfBirth; // date format, e.g., "YYYY-MM-DD"
    private String gender;      // "MALE", "FEMALE", "OTHER"
    private Integer roleId;
    private Boolean isActive;

    public UserRequest() {}

    public UserRequest(String email, String phone, String password, String fullName) {
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.fullName = fullName;
        this.isActive = true;
    }

    // Getters and Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Integer getRoleId() { return roleId; }
    public void setRoleId(Integer roleId) { this.roleId = roleId; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
