package be.uantwerpen.fti.se.backend.model.users.dto;

import lombok.Getter;

@Getter
public class UserIdDTO {

    private long id;

    public UserIdDTO(long id) {
        this.id = id;
    }
}
