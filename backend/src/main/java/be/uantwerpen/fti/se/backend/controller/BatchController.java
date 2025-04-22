package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.dto.BatchRequest;
import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.service.BatchService;
import be.uantwerpen.fti.se.backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/batches")
public class BatchController {

    @Autowired
    private BatchService batchService;

    @Autowired
    private ProductService productService;

    @GetMapping("/product/{productId}")
    public ResponseEntity<?> getBatchesByProduct(@PathVariable Long productId) {
        try {
            List<Batch> batches = batchService.getBatchesByProductId(productId);
            System.out.println("Product ID: " + productId + " → " + batches.size() + " batches found");

            if (batches.isEmpty()) {
                return ResponseEntity.ok(List.of()); // 👈 evita 404
            }

            return ResponseEntity.ok(batches);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + e.getMessage());
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<?> createBatch(@Valid @RequestBody BatchRequest batchRequest) {
        Product product = productService.getProductById(batchRequest.getProductId());
        if (product == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Product not found with ID: " + batchRequest.getProductId());
        }
        if (batchRequest.getQuantity() <= 0 || batchRequest.getPurchasePrice() < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid quantity or purchase price");
        }
        Batch batch = new Batch(
                product,
                batchRequest.getQuantity(),
                batchRequest.getPurchasePrice(),
                LocalDateTime.now(),
                batchRequest.getExpirationDate()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(batchService.createBatch(batch));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<?> deleteBatch(@PathVariable Long id) {
        try {
            batchService.deleteBatch(id);
            return ResponseEntity.ok("Batch deleted successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Batch not found with ID: " + id);
        }
    }

    @PutMapping("/withdraw/{productId}")
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<?> withdrawStock(@PathVariable Long productId, @RequestParam int quantity) {
        try {
            Batch batch = batchService.withdrawFromStock(productId, quantity);
            return ResponseEntity.ok(batch);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<?> updateBatch(@PathVariable Long id, @RequestBody BatchRequest batchRequest) {
        try {
            Batch batch = batchService.getBatchById(id);
            batch.setQuantity(batchRequest.getQuantity());
            batch.setPurchasePrice(batchRequest.getPurchasePrice());
            batch.setExpirationDate(batchRequest.getExpirationDate());
            batchService.createBatch(batch);
            return ResponseEntity.ok(batch);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Batch not found with ID: " + id);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to update batch");
        }
    }
    //
    @GetMapping("/expiring-soon")
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<List<Batch>> getExpiringBatches(@RequestParam(defaultValue = "7") int daysAhead) {
        return ResponseEntity.ok(batchService.getBatchesExpiringWithin(daysAhead));
    }
}