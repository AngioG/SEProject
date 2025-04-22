package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BatchRepository extends JpaRepository<Batch, Long> {
    List<Batch> findByProductId(Long productId);
    List<Batch> findByProductIdOrderByPurchaseDateAsc(Long productId);
    List<Batch> findByProductIdAndQuantityGreaterThanOrderByPurchaseDateAsc(Long productId, int quantity);
    List<Batch> findByExpirationDateBefore(LocalDate date);
}