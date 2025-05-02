package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.repository.BatchRepository;
import be.uantwerpen.fti.se.backend.repository.StockLogRepository;
import be.uantwerpen.fti.se.backend.service.BatchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BatchServiceTest {

    @Mock
    private BatchRepository batchRepository;

    @InjectMocks
    private BatchService batchService;
    @Mock
    private StockLogRepository logRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetBatchesByProductId() {
        when(batchRepository.findByProductIdOrderByPurchaseDateAsc(1L)).thenReturn(List.of(new Batch()));
        assertEquals(1, batchService.getBatchesByProductId(1L).size());
    }

    @Test
    void testCreateBatch_Valid() {
        Batch b = new Batch();
        b.setQuantity(10);
        Product dummyProduct = new Product();
        dummyProduct.setId(1L);
        dummyProduct.setName("Test Product");
        b.setProduct(dummyProduct);
        when(logRepository.save(any())).thenReturn(null);

        when(batchRepository.save(b)).thenReturn(b);

        assertEquals(b, batchService.createBatch(b));
    }


    @Test
    void testCreateBatch_InvalidQuantity() {
        Batch b = new Batch();
        b.setQuantity(0);
        assertThrows(IllegalArgumentException.class, () -> batchService.createBatch(b));
    }

    @Test
    void testWithdrawStock_SufficientQuantity() {
        Batch b = new Batch();
        b.setQuantity(10);
        Product dummyProduct = new Product();
        dummyProduct.setId(1L);
        dummyProduct.setName("Test Product");
        b.setProduct(dummyProduct);
        when(logRepository.save(any())).thenReturn(null);
        when(batchRepository.findByProductIdOrderByPurchaseDateAsc(1L)).thenReturn(List.of(b));
        when(batchRepository.save(any())).thenReturn(b);

        Batch result = batchService.withdrawFromStock(1L, 5);
        assertEquals(5, result.getQuantity());
    }

    @Test
    void testWithdrawStock_InsufficientQuantity() {
        assertThrows(IllegalArgumentException.class, () -> batchService.withdrawFromStock(1L, -5));

        Batch b = new Batch();
        b.setQuantity(3);
        Product dummyProduct = new Product();
        dummyProduct.setId(1L);
        dummyProduct.setName("Test Product");
        b.setProduct(dummyProduct);
        when(logRepository.save(any())).thenReturn(null);
        when(batchRepository.findByProductIdOrderByPurchaseDateAsc(1L)).thenReturn(List.of(b));
        assertThrows(IllegalArgumentException.class, () -> batchService.withdrawFromStock(1L, 5));
    }

    @Test
    void testGetBatchById() {
        Batch b = new Batch();
        when(batchRepository.findById(1L)).thenReturn(Optional.of(b));
        when(batchRepository.findById(2L)).thenReturn(Optional.empty());

        assertEquals(b, batchService.getBatchById(1L));
        assertThrows(IllegalArgumentException.class, () -> batchService.getBatchById(2L));
    }

    @Test
    void testDeleteBatch() {
        Batch b = new Batch();
        when(batchRepository.findById(1L)).thenReturn(Optional.of(b));
        when(batchRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> batchService.deleteBatch(2L));

        batchService.deleteBatch(1L);
        verify(batchRepository, times(1)).findById(1L);
        verify(batchRepository, times(1)).findById(2L);
        verify(batchRepository, times(1)).delete(any());
    }

}