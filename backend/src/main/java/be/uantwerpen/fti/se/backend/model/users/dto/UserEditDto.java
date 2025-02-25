package be.uantwerpen.fti.se.backend.model.users.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserEditDto {
    String firstName;
    String lastName;
    String email;
    String password;
    String repeatPassword;
    int imagineCoinBalance;

    public UserEditDto() {
    }
}
