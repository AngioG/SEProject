package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.report.BatchModificationLog;
import be.uantwerpen.fti.se.backend.repository.StockLogRepository;
import be.uantwerpen.fti.se.backend.repository.BatchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BatchService {
    @Autowired
    private BatchRepository batchRepository;
    @Autowired
    private StockLogRepository logRepository;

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
        int quantity_change;
        int new_quantity;
        if(batch.getId()!=null && batchRepository.existsById(batch.getId())){
            Batch old = batchRepository.findById(batch.getId()).get();
            System.out.println("Old batch quantity: " + old.getQuantity());
            System.out.println("New batch quantity: " + batch.getQuantity());
            quantity_change = batch.getQuantity() - old.getQuantity();
            new_quantity = old.getQuantity() - batch.getQuantity();
        }else{
            quantity_change = batch.getQuantity();
            new_quantity = batch.getQuantity();
        }

        Batch saved = batchRepository.save(batch);

        if(quantity_change >= 0) {
            logRepository.save(new BatchModificationLog(
                    batch.getProduct().getId(),
                    saved.getId(),
                    batch.getProduct().getName(),
                    "ADD",
                    quantity_change,
                    new_quantity,
                    LocalDateTime.now()
            ));
        }else{
            logRepository.save(new BatchModificationLog(
                    batch.getProduct().getId(),
                    saved.getId(),
                    batch.getProduct().getName(),
                    "REMOVE",
                    quantity_change,
                    new_quantity,
                    LocalDateTime.now()
            ));
        }
        return saved;
    }

    public void deleteBatch(Long id) {
        Batch batch = batchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Batch not found with ID: " + id));

        logRepository.save(new BatchModificationLog(
                batch.getProduct().getId(),
                batch.getId(),
                batch.getProduct().getName(),
                "REMOVE",
                -batch.getQuantity(),
                0,
                LocalDateTime.now()
        ));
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
                int used = Math.min(quantity, batch.getQuantity());
                batch.setQuantity(batch.getQuantity() - quantity);
                logRepository.save(new BatchModificationLog(
                        productId,
                        batch.getId(),
                        batch.getProduct().getName(),
                        "REMOVE",
                        -used,
                        batch.getQuantity(),
                        LocalDateTime.now()
                ));
                return batchRepository.save(batch);
            } else {
                quantity -= batch.getQuantity();
                logRepository.save(new BatchModificationLog(
                        productId,
                        batch.getId(),
                        batch.getProduct().getName(),
                        "REMOVE",
                        -batch.getQuantity(),
                        0,
                        LocalDateTime.now()
                ));
                batch.setQuantity(0);
                batchRepository.delete(batch);

            }
        }

        throw new IllegalArgumentException("Not enough valid stock available for product ID: " + productId);
    }

    public List<Batch> getBatchesExpiringWithin(int daysAhead) {
        LocalDate threshold = LocalDate.now().plusDays(daysAhead);
        return batchRepository.findByExpirationDateBefore(threshold);
    }
}