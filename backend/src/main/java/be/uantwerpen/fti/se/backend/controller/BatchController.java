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

    // GET batches by productId
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<Batch>> getBatchesByProduct(@PathVariable Long productId) {
        try {
            List<Batch> batches = batchService.getBatchesByProductId(productId);
            if (batches.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // 404 if no batches found
            }
            return ResponseEntity.ok(batches); // 200 OK with the batches data
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null); // 500 Internal Server Error
        }
    }

    // POST: Create a new batch
    @PostMapping
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<?> createBatch(@Valid @RequestBody BatchRequest batchRequest) {
        try {
            Product product = productService.getProductById(batchRequest.getProductId());
            if (product == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Product not found with ID: " + batchRequest.getProductId()); // 400 Bad Request if product is not found
            }
            if (batchRequest.getQuantity() <= 0 || batchRequest.getPurchasePrice() < 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid quantity or purchase price"); // 400 Bad Request for invalid data
            }
            Batch batch = new Batch(product, batchRequest.getQuantity(), batchRequest.getPurchasePrice(), LocalDateTime.now());
            Batch createdBatch = batchService.createBatch(batch);

            return ResponseEntity.status(HttpStatus.CREATED).body(createdBatch); // 201 Created with the batch data
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error occurred while creating batch: " + e.getMessage()); // 500 Internal Server Error
        }
    }

    // DELETE: Delete a batch by ID
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<?> deleteBatch(@PathVariable Long id) {
        try {
            batchService.deleteBatch(id);
            return ResponseEntity.ok("Batch deleted successfully"); // 200 OK on successful deletion
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Batch not found with ID: " + id); // 404 if batch is not found
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error occurred while deleting batch: " + e.getMessage()); // 500 Internal Server Error
        }
    }

    // PUT: Withdraw stock from batch
    @PutMapping("/withdraw/{productId}")
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<?> withdrawStock(@PathVariable Long productId, @RequestParam int quantity) {
        try {
            Batch batch = batchService.withdrawFromStock(productId, quantity);
            return ResponseEntity.ok(batch); // 200 OK with the updated batch
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage()); // 400 Bad Request if withdrawal fails
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error occurred while withdrawing stock: " + e.getMessage()); // 500 Internal Server Error
        }
    }

    // PUT: Update an existing batch
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<?> updateBatch(@PathVariable Long id, @RequestBody BatchRequest batchRequest) {
        try {
            Batch batch = batchService.getBatchById(id);
            if (batch == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Batch not found with ID: " + id); // 404 Not Found if batch is not found
            }
            batch.setQuantity(batchRequest.getQuantity());
            batch.setPurchasePrice(batchRequest.getPurchasePrice());
            Batch updatedBatch = batchService.createBatch(batch);

            return ResponseEntity.ok(updatedBatch); // 200 OK with updated batch
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Batch not found with ID: " + id); // 404 if batch is not found
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Failed to update batch: " + e.getMessage()); // 400 Bad Request if update fails
        }
    }
}
