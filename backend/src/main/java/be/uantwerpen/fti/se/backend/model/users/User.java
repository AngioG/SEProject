package be.uantwerpen.fti.se.backend.model.users;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
@Table(name = "se_user")
public class User {
    private static final String DEFAULT_EMAIL = "default@default.com";
    private static final String DEFAULT_PASSWORD = "default_password";
    private static final String DEFAULT_FIRSTNAME = "default_firstname";
    private static final String DEFAULT_LASTNAME = "default_lastname";

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column(nullable = false)
    @JsonIgnore
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    @Column
    private String firstName;

    @Column
    private String lastName;

    @Column
    private int imagineCoinBalance;

    public User(String email, String password, String firstName, String lastName) {
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.imagineCoinBalance = 0; //A user always starts with an imagine coin balance of 0
    }

    public User() {
        this(User.DEFAULT_EMAIL, User.DEFAULT_PASSWORD, User.DEFAULT_FIRSTNAME, User.DEFAULT_LASTNAME);
    }
}
