package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.dto.BatchRequest;
import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.service.BatchService;
import be.uantwerpen.fti.se.backend.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/batches")
public class BatchController {

    @Autowired
    private BatchService batchService;

    @Autowired
    private ProductService productService;

    Logger logger = LoggerFactory.getLogger(BatchController.class);

    @GetMapping("/product/{productId}")
    public ResponseEntity<?> getBatchesByProduct(@PathVariable Long productId) {
        try {
            logger.info("GET : /product/"+productId);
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
        try {
            logger.info("POST : /");
            Product product = productService.getProductById(batchRequest.getProductId());
            if (product == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found with ID: " + batchRequest.getProductId());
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

            Batch savedBatch = batchService.createBatch(batch);
            batchService.generateStockLog(
                    product.getId(),
                    savedBatch.getId(),
                    product.getName(),
                    batchRequest.getQuantity(),
                    batchRequest.getQuantity()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(batchService.createBatch(batch));
        }catch (RuntimeException e){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create the new batch.", e);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<?> deleteBatch(@PathVariable Long id) {
        try {
            logger.info("DELETE : /"+id);
            Batch batch = batchService.getBatchById(id);
            Long productId = batch.getProduct().getId();
            String productName = batch.getProduct().getName();
            int quantityChange = -batch.getQuantity();
            batchService.generateStockLog(productId,id,productName,quantityChange,0);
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
            logger.info("PUT: /withdraw/" + productId);
            Batch batch = batchService.withdrawFromStock(productId, quantity);
            // We call the generateStockLog function inside the withdraw function here,
            // because the function can withdraw from multiple batches.
            return ResponseEntity.ok(batch);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<?> updateBatch(@PathVariable Long id, @RequestBody BatchRequest batchRequest) {
        try {
            logger.info("PUT: /"+id);
            Batch batch = batchService.getBatchById(id);
            int quantityChange = batchRequest.getQuantity() - batch.getQuantity();
            batch.setQuantity(batchRequest.getQuantity());
            batch.setPurchasePrice(batchRequest.getPurchasePrice());
            batch.setExpirationDate(batchRequest.getExpirationDate());
            batchService.createBatch(batch);
            Long productId = batch.getProduct().getId();
            String productName = batch.getProduct().getName();
            int newQuantity = batch.getQuantity();
            batchService.generateStockLog(productId,id,productName,quantityChange,newQuantity);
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