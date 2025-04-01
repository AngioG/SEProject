package be.uantwerpen.fti.se.backend.model.users.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegisterNewDTO {
    String firstName;
    String lastName;
    String email;
    String password;
    String repeatPassword;

    public UserRegisterNewDTO() {}
}
