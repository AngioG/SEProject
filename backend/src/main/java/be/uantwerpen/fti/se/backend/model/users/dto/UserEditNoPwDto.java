package be.uantwerpen.fti.se.backend.model.users.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserEditNoPwDto {
    String firstName;
    String lastName;
    String email;
    int imagineCoinBalance;

    public UserEditNoPwDto(String firstName, String lastName, String email, int imagineCoinBalance) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.imagineCoinBalance = imagineCoinBalance;
    }
}
