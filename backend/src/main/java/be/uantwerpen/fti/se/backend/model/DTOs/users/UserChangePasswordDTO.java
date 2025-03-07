package be.uantwerpen.fti.se.backend.model.DTOs.users;

public class UserChangePasswordDTO {
    String oldPassword;
    String newPassword;
    String confirmPassword;

    public UserChangePasswordDTO() {}

    public UserChangePasswordDTO(String oldPassword, String newPassword) {}

    public String getOldPassword() {
        return oldPassword;
    }
    public String getNewPassword() {
        return newPassword;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }
}
