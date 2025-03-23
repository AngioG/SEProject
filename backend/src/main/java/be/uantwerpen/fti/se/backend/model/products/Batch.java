package be.uantwerpen.fti.se.backend.model.products;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Setter
@Getter
@Entity
@Table(name = "batches")
public class Batch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    @JsonBackReference
    private Product product;

    private int quantity;
    private double purchasePrice;
    private LocalDateTime purchaseDate;

    public Batch() {}

    public Batch(Product product, int quantity, double purchasePrice, LocalDateTime purchaseDate) {
        this.product = product;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.purchaseDate = purchaseDate;
    }
}