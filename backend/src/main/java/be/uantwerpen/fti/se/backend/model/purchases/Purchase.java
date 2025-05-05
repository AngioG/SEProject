package be.uantwerpen.fti.se.backend.model.purchases;


import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import be.uantwerpen.fti.se.backend.model.users.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@Entity
public class Purchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private LocalDateTime date;

    @ElementCollection
    @CollectionTable(name = "purchase_products", joinColumns = @JoinColumn(name = "purchase_id"))
    private List<PurchasedProduct> productList = new ArrayList<>();


    private double euroPrice;

    private double imagineCoinPrice;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    public Purchase() {
        this.date = LocalDateTime.now();
        this.euroPrice = 0.0;
        this.imagineCoinPrice = 0.0;
    }

    public Purchase(List<PurchasedProduct> products, Double total) {
        this.date = LocalDateTime.now();
        for (PurchasedProduct product : products) {
            this.euroPrice = this.euroPrice + product.getPrice() * product.getQuantity();
        }
        this.productList = products;
        this.imagineCoinPrice = total;
    }
}
