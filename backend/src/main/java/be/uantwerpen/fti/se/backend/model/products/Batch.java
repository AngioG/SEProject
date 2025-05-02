package be.uantwerpen.fti.se.backend.model.products;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
@Getter
@Setter
@Entity
@Table(name = "batches")
public class Batch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"batches", "tags", "description", "imageUrl"})
    private Product product;


    private int quantity;

    private int initialQuantity;

    private double purchasePrice;

    private LocalDateTime purchaseDate;

    private LocalDate expirationDate;

    public Batch() {}

    public Batch(Product product, int quantity, double purchasePrice, LocalDateTime purchaseDate, LocalDate expirationDate) {
        this.product = product;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.purchaseDate = purchaseDate;
        this.expirationDate = expirationDate;
        this.initialQuantity = quantity;
    }

}