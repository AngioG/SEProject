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

        return batchRepository.save(batch);
    }

    public void deleteBatch(Long id) {
        Batch batch = batchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Batch not found with ID: " + id));
        batchRepository.delete(batch);
    }

    public Batch withdrawFromStock(Long productId, int quantity) {
        System.out.println("Withdraw stock method called");
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        List<Batch> batches = batchRepository.findByProductIdOrderByPurchaseDateAsc(productId).stream()
                .filter(batch -> batch.getExpirationDate() == null || !batch.getExpirationDate().isBefore(java.time.LocalDate.now()))
                .toList();

        Long batchId;
        String productName;
        int newQuantity;
        int quantityChange;
        for (Batch batch : batches) {
            batchId = batch.getId();
            productName = batch.getProduct().getName();
            if (batch.getQuantity() >= quantity) {
                quantityChange = -quantity;
                newQuantity = batch.getQuantity() - quantity;
                batch.setQuantity(newQuantity);
                System.out.println("Generating stock log ...");
                generateStockLog(productId,batchId,productName,quantityChange,newQuantity);
                return batchRepository.save(batch);
            } else {
                quantityChange = -batch.getQuantity();
                newQuantity = 0;
                quantity -= batch.getQuantity();
                System.out.println("Generating stock log ...");
                generateStockLog(productId,batchId,productName,quantityChange,newQuantity);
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
    public void generateStockLog(Long productId, Long batchId, String productName, int quantityChange, int newQuantity){
        logRepository.save(new BatchModificationLog(
                productId,
                batchId,
                productName,
                quantityChange > 0 ? "ADD" : "REMOVE",
                quantityChange,
                newQuantity,
                LocalDateTime.now()
        ));
    }
}