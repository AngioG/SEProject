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
        return batchRepository.findByProductId(productId);
    }

    public Batch createBatch(Batch batch) {
        return batchRepository.save(batch);
    }

    public void deleteBatch(Long id) {
        batchRepository.deleteById(id);
    }
}