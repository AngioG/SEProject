package be.uantwerpen.fti.se.backend.model.users.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserChangePasswordDTO {
    String oldPassword;
    String newPassword;
    String confirmPassword;

    public UserChangePasswordDTO() {}

    public UserChangePasswordDTO(String oldPassword, String newPassword) {}
}
