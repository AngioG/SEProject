package be.uantwerpen.fti.se.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class BatchRequest {

    @NotNull(message = "Product ID cannot be null")
    private Long productId;

    @Min(value = 1, message = "Quantity must be greater than 0")
    private int quantity;

    @Min(value = 0, message = "Purchase price must be non-negative")
    private double purchasePrice;

    private LocalDate expirationDate;

    public BatchRequest() {}

    public BatchRequest(Long productId, int quantity, double purchasePrice, LocalDate expirationDate) {
        this.productId = productId;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.expirationDate = expirationDate;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }

    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }
}