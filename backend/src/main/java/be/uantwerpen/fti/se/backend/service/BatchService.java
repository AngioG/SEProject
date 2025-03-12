package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.Batch;
import be.uantwerpen.fti.se.backend.repository.BatchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BatchService {
    @Autowired
    private BatchRepository batchRepository;

    public List<Batch> getBatchesByProductId(Long productId) {
        return batchRepository.findByProductIdOrderByPurchaseDateAsc(productId);
    }

    public Batch createBatch(Batch batch) {
        if (batch.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        return batchRepository.save(batch);
    }

    public void deleteBatch(Long id) {
        Batch batch = batchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Batch not found with ID: " + id));

        if (batch.getQuantity() > 0) {
            throw new IllegalStateException("Cannot delete a batch with remaining stock");
        }

        batchRepository.delete(batch);
    }

    public Batch withdrawFromStock(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        List<Batch> batches = batchRepository.findByProductIdOrderByPurchaseDateAsc(productId);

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

        throw new IllegalArgumentException("Not enough stock available for product ID: " + productId);
    }
}