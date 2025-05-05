package be.uantwerpen.fti.se.backend.model.users;

import be.uantwerpen.fti.se.backend.exceptions.InsufficientCoinsException;
import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.products.ShoppingList;
import be.uantwerpen.fti.se.backend.model.purchases.Purchase;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    @Column
    private String firstName;

    @JsonIgnore
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private ShoppingList shoppingList;

    @JsonIgnore
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private SecureToken token;

    @Column
    private String lastName;

    @Column
    private LocalDateTime registeredOn;

    @Column
    private boolean verified;

    @Column
    private double imagineCoinBalance;

    @Column
    private boolean isVisibleInProjects;

    @Column
    private boolean isVisibleInEvents;

    @Column(nullable = false)
    private boolean gdprAccepted = false;

    @Column
    private LocalDateTime gdprAcceptedAt;

    @ElementCollection(fetch = FetchType.EAGER)
    //It is now necessary to save groups a user were in before modifying its email address
    private Set<Long> previousGroups;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "USER_GROUP",
            joinColumns = {@JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)},
            inverseJoinColumns = {@JoinColumn(name = "group_id", referencedColumnName = "id", nullable = false)}
    )
    private Set<Group> groups;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Purchase> purchases = new ArrayList<>();

    public User(String email, String password, String firstName, String lastName){
        this(email, password, firstName, lastName, true);
    }

    public User(String email, String password, String firstName, String lastName, boolean verified) {
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.groups = new HashSet<Group>();
        this.verified = verified;
        this.registeredOn = LocalDateTime.now();
        this.previousGroups = new HashSet<Long>();
        this.imagineCoinBalance = 0; //A user always starts with an imagine coin balance of 0
        this.isVisibleInProjects = true;
        this.isVisibleInEvents = true;
    }
    public User() {
        this(User.DEFAULT_EMAIL, User.DEFAULT_PASSWORD, User.DEFAULT_FIRSTNAME, User.DEFAULT_LASTNAME);
    }

    public void removeGroup(Group group) {
        groups.remove(group);
    }

    public void addGroup(Group group) {
        groups.add(group);
    }

    public void addCoins(double amount) {
        this.imagineCoinBalance += amount;
    }

    public void removeCoins(double amount) throws InsufficientCoinsException {
        if (this.imagineCoinBalance - amount < 0) {
            throw new InsufficientCoinsException();
        }
        this.imagineCoinBalance -= amount;
    }

    public void addPurchase(Purchase purchase) {
        this.purchases.add(purchase);
    }
}
