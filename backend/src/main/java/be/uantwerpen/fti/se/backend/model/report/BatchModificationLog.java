package be.uantwerpen.fti.se.backend.model.report;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class BatchModificationLog {

    @jakarta.persistence.Id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;
    private Long batchId;

    private String productName;
    private String modificationType; // "ADD", "REMOVE"
    private int quantityChange;
    private int newQuantity;

    private LocalDateTime timestamp;

    public BatchModificationLog() {
    }

    public BatchModificationLog(Long productId, Long batchId, String productName, String modificationType, int quantityChange, int newQuantity, LocalDateTime timestamp) {
        this.productId = productId;
        this.batchId = batchId;
        this.productName = productName;
        this.modificationType = modificationType;
        this.quantityChange = quantityChange;
        this.newQuantity = newQuantity;
        this.timestamp = timestamp;
    }

}

