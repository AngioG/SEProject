package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.report.BatchModificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockLogRepository extends JpaRepository<BatchModificationLog, Long> {

    List<BatchModificationLog> findByProductId(Long productId);

    List<BatchModificationLog> findByBatchId(Long batchId);

    List<BatchModificationLog> findByProductIdAndBatchId(Long productId, Long batchId);

    List<BatchModificationLog> findByTimestampBetween(LocalDateTime startDate, LocalDateTime endDate);
}
