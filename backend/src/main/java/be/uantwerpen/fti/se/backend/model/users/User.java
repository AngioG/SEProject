package be.uantwerpen.fti.se.backend.model.users;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import be.uantwerpen.fti.se.backend.model.Role;

import java.util.HashSet;
import java.util.Set;


@Getter
@Setter
@Entity
@Table(name = "\"users\"")
public class User {
    private static final String DEFAULT_EMAIL = "default@default.com";
    private static final String DEFAULT_PASSWORD = "default_password";
    private static final String DEFAULT_FIRSTNAME = "default_firstname";
    private static final String DEFAULT_LASTNAME = "default_lastname";
    private static final Set<Role> DEFAULT_ROLES = new HashSet<>();

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    @Column
    private String firstName;

    @Column
    private String lastName;

    @Column
    private int imagineCoinBalance;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "USER_ROLE",
            joinColumns = {@JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)},
            inverseJoinColumns = {@JoinColumn(name = "role_id", referencedColumnName = "id", nullable = false)}
    )
    private Set<Role> roles;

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
