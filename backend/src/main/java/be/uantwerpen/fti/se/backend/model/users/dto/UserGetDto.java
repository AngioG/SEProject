package be.uantwerpen.fti.se.backend.model.users.dto;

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
    boolean isVisibleInProjects;
    boolean isVisibleInEvents;

    public UserGetDto() {
    }
}
