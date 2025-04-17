package be.uantwerpen.fti.se.backend.model.products;

import be.uantwerpen.fti.se.backend.model.users.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class ShoppingList
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @OneToMany(mappedBy = "shoppingList", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("addedAt ASC")
    private List<ShoppingListProduct> products;

    public ShoppingList() {
        this.products = new ArrayList<>();
    }

    public ShoppingList(User user) {
        this.user = user;
        this.products = new ArrayList<>();
    }
}
