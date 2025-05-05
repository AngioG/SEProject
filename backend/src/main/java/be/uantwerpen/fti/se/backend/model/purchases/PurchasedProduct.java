package be.uantwerpen.fti.se.backend.model.purchases;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class PurchasedProduct {
    private String name;

    private int quantity;

    private double price;

    public PurchasedProduct() {}

    public PurchasedProduct(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }
}
