package be.uantwerpen.fti.se.backend.model.users.dto;

import lombok.Getter;

@Getter
public class UserChangePasswordDTO {
    String oldPassword;
    String newPassword;
    String confirmPassword;

    public UserChangePasswordDTO(String oldPassword, String newPassword,String confirmPassword) {
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
        this.confirmPassword = confirmPassword;
    }

    public UserChangePasswordDTO() {}
}
