package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.repository.BatchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class BatchService {
    @Autowired
    private BatchRepository batchRepository;

    public List<Batch> getBatchesByProductId(Long productId) {
        return batchRepository.findByProductIdOrderByPurchaseDateAsc(productId);
    }

    public Batch getBatchById(Long id) {
        return batchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Batch not found with ID: " + id));
    }

    public Batch createBatch(Batch batch) {
        if (batch.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        boolean isNew = (batch.getId() == null);

        if (isNew && batch.getExpirationDate() != null && batch.getExpirationDate().isBefore(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("Expiration date must not be in the past for new batches");
        }

        return batchRepository.save(batch);
    }

    public void deleteBatch(Long id) {
        Batch batch = batchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Batch not found with ID: " + id));

        batchRepository.delete(batch);
    }

    public Batch withdrawFromStock(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        List<Batch> batches = batchRepository.findByProductIdOrderByPurchaseDateAsc(productId).stream()
                .filter(batch -> batch.getExpirationDate() == null || !batch.getExpirationDate().isBefore(java.time.LocalDate.now()))
                .toList();

        for (Batch batch : batches) {
            if (batch.getQuantity() >= quantity) {
                batch.setQuantity(batch.getQuantity() - quantity);
                return batchRepository.save(batch);
            } else {
                quantity -= batch.getQuantity();
                batch.setQuantity(0);
                batchRepository.delete(batch);
            }
        }

        throw new IllegalArgumentException("Not enough valid stock available for product ID: " + productId);
        throw new IllegalArgumentException("Not enough valid stock available for product ID: " + productId);
        throw new IllegalArgumentException("Not enough valid stock available for product ID: " + productId);
    }

    public List<Batch> getBatchesExpiringWithin(int daysAhead) {
        LocalDate threshold = LocalDate.now().plusDays(daysAhead);
        return batchRepository.findByExpirationDateBefore(threshold);
    }
}