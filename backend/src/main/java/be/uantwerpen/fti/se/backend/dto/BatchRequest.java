package be.uantwerpen.fti.se.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class BatchRequest {

    @NotNull(message = "Product ID cannot be null")
    private Long productId;

    @Min(value = 1, message = "Quantity must be greater than 0")
    private int quantity;

    @Min(value = 0, message = "Purchase price must be non-negative")
    private double purchasePrice;

    private LocalDate expirationDate;

    public BatchRequest() {
    }

    public BatchRequest(Long productId, int quantity, double purchasePrice, LocalDate expirationDate) {
        this.productId = productId;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.expirationDate = expirationDate;
    }

    public BatchRequest(Long productId, int quantity, double purchasePrice) {
        this.productId = productId;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.expirationDate = LocalDate.now().plusMonths(1);
    }
}