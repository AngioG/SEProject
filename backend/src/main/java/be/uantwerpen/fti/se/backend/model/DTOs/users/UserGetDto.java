package be.uantwerpen.fti.se.backend.model.DTOs.users;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserGetDto {
    long id;
    String firstName;
    String lastName;
    String email;
    int imagineCoinBalance;

    public UserGetDto() {
    }
}
