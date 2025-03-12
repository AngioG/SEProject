package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.Batch;
import be.uantwerpen.fti.se.backend.service.BatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
public class BatchController {
    @Autowired
    private BatchService batchService;

    @GetMapping("/product/{productId}")
    public List<Batch> getBatchesByProduct(@PathVariable Long productId) {
        return batchService.getBatchesByProductId(productId);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<Batch> createBatch(@RequestBody Batch batch) {
        return new ResponseEntity<>(batchService.createBatch(batch), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<?> deleteBatch(@PathVariable Long id) {
        batchService.deleteBatch(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/withdraw/{productId}")
    @PreAuthorize("hasAuthority('manage_batches')")
    public ResponseEntity<Batch> withdrawStock(@PathVariable Long productId, @RequestParam int quantity) {
        try {
            Batch batch = batchService.withdrawFromStock(productId, quantity);
            return ResponseEntity.ok(batch);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }
}