package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.Tag;
import be.uantwerpen.fti.se.backend.repository.BatchRepository;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import be.uantwerpen.fti.se.backend.repository.TagRepository;
import be.uantwerpen.fti.se.backend.service.BatchService;
import be.uantwerpen.fti.se.backend.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BatchRepository batchRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private BatchService batchService;

    @InjectMocks
    private ProductService productService;

    private Product existing;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        existing = new Product();
        existing.setId(1L);
        existing.setName("Product");
        existing.setThirdParty(false);
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
    }

    @Test
    void testGetAllProducts() {
        List<Product> mockList = Arrays.asList(new Product(), new Product());
        when(productRepository.findAll()).thenReturn(mockList);

        List<Product> result = productService.getAllProducts();
        assertEquals(2, result.size());
    }

    @Test
    void testGetProductById_ValidId() {
        Product mockProduct = new Product();
        when(productRepository.findById(1L)).thenReturn(Optional.of(mockProduct));

        Product result = productService.getProductById(1L);
        assertEquals(mockProduct, result);
    }

    @Test
    void testGetProductById_InvalidId() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> productService.getProductById(99L));
    }

    @Test
    void testCreateProduct_WithTags() throws IOException {
        Tag tag = new Tag();
        tag.setId(1L);

        Product product = new Product();
        product.setTags(Set.of(tag));

        Tag resolvedTag = new Tag();
        resolvedTag.setId(1L);

        when(tagRepository.findById(1L)).thenReturn(Optional.of(resolvedTag));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product saved = productService.createProduct(product, null);
        assertEquals(1, saved.getTags().size());
    }

    @Test
    void testUpdateProduct() throws IOException {
        existing.setName("Old");

        Product updated = new Product();
        updated.setName("New");

        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenReturn(existing);

        Product result = productService.updateProduct(1L, updated, null);
        assertEquals("New", result.getName());
    }

    @Test
    void testDeleteProduct_Existing() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));

        boolean result = productService.deleteProduct(1L);

        assertTrue(result);
        verify(productRepository).delete(existing);
    }

    @Test
    void testDeleteProduct_NotExisting() {
        when(productRepository.existsById(2L)).thenReturn(false);

        boolean result = productService.deleteProduct(2L);

        assertFalse(result);
        verify(productRepository, never()).deleteById(any());
    }

    @Test
    void testGetCurrentPrice_WithBatches() {
        Batch b = new Batch();
        b.setPurchasePrice(9.99);

        when(batchRepository.findByProductIdAndQuantityGreaterThanOrderByPurchaseDateAsc(1L, 0)).thenReturn(List.of(b));

        double price = productService.getCurrentPrice(1L);
        assertEquals(9.99, price);
    }

    @Test
    void testGetCurrentPrice_NoBatches() {
        when(batchRepository.findByProductIdAndQuantityGreaterThanOrderByPurchaseDateAsc(1L, 0)).thenReturn(Collections.emptyList());

        double price = productService.getCurrentPrice(1L);
        assertEquals(0.0, price);
    }

    @Test
    void testDeleteEmptyBatches(){
        Product product = new Product();
        product.setId(1L);
        Batch b1 = new Batch(product, 0, 5f, LocalDateTime.now());
        Batch b2 = new Batch(product, 4, 5f, LocalDateTime.now());
        Batch b3 = new Batch(product, 0, 5f, LocalDateTime.now());
        Batch b4 = new Batch(product, 5, 5f, LocalDateTime.now());
        product.setBatches(Arrays.asList(b1, b2, b3, b4));
        assertEquals(4, product.getBatches().size());

        when(batchRepository.findByProductId(1L)).thenReturn(List.of(b1, b2, b3, b4));
        productService.deleteEmptyBatches(1L);
        verify(batchRepository).deleteAll(List.of(b1, b3));
    }

    @Test
    void testProcessPurchaseThirdParty() {
        Product product = new Product();
        product.setId(1L);
        product.setName("ThirdParty");
        product.setThirdParty(true);
        product.setPrice(5f);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        int qt = 3;
        assertEquals(product.getPrice()*qt, productService.processPurchase(1L, qt));

        product.setPrice(-3f);
        assertEquals(product.getPrice()*qt, productService.processPurchase(1L, qt));

        verify(productRepository, times(2)).findById(1L);
        verifyNoInteractions(batchRepository);
    }

    @Test
    void testProcessPurchase1() {
        List<Batch> batches = setBatches();
        assertEquals(batches.get(0).getPurchasePrice()*2, productService.processPurchase(1L, 2));
        doNothing().when(batchService).generateStockLog(anyLong(), anyLong(), anyString(), anyInt(), anyInt());
        verify(batchRepository, times(1)).saveAll(batches);
        assertEquals(0, batches.get(0).getQuantity());
        assertEquals(3, batches.get(1).getQuantity());
    }

    @Test
    void testProcessPurchase2() {
        List<Batch> batches = setBatches();
        doNothing().when(batchService).generateStockLog(anyLong(), anyLong(), anyString(), anyInt(), anyInt());
        assertEquals(batches.get(0).getPurchasePrice()*2 + 3*batches.get(1).getPurchasePrice(), productService.processPurchase(1L, 5));

        verify(batchRepository, times(1)).saveAll(batches);
        assertEquals(0, batches.get(0).getQuantity());
        assertEquals(0, batches.get(1).getQuantity());
    }

    @Test
    void testProcessPurchase3() {
        List<Batch> batches = setBatches();
        assertThrows(IllegalArgumentException.class, () -> productService.processPurchase(1L, 6));
        doNothing().when(batchService).generateStockLog(anyLong(), anyLong(), anyString(), anyInt(), anyInt());
        verify(batchRepository, times(0)).saveAll(any());
    }

    private List<Batch> setBatches() {
        Batch b1 = new Batch(existing, 2, 2f, LocalDateTime.now());
        Batch b2 = new Batch(existing, 3, 3f, LocalDateTime.now());
        when(batchRepository.findByProductIdAndQuantityGreaterThanOrderByPurchaseDateAsc(1L, 0)).thenReturn(List.of(b1, b2));
        existing.setBatches(Arrays.asList(b1, b2));

        return List.of(b1, b2);
    }


    @Test
    void testGetPriceThirdParty() {
        Product product = new Product();
        product.setId(1L);
        product.setName("ThirdParty");
        product.setThirdParty(true);
        product.setPrice(5f);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        int qt = 3;
        assertEquals(product.getPrice()*qt, productService.getPrice(1L, qt));

        product.setPrice(-3f);
        assertEquals(product.getPrice()*qt, productService.getPrice(1L, qt));

        verify(productRepository, times(2)).findById(1L);
        verifyNoInteractions(batchRepository);
    }

    @Test
    void testGetPrice1() {
        List<Batch> batches = setBatches();
        doNothing().when(batchService).generateStockLog(anyLong(), anyLong(), anyString(), anyInt(), anyInt());
        assertEquals(batches.get(0).getPurchasePrice()*2, productService.getPrice(1L, 2));

        verify(batchRepository, times(0)).saveAll(any());
    }

    @Test
    void testGetPrice2() {
        List<Batch> batches = setBatches();
        doNothing().when(batchService).generateStockLog(anyLong(), anyLong(), anyString(), anyInt(), anyInt());
        assertEquals(batches.get(0).getPurchasePrice()*2 + 3*batches.get(1).getPurchasePrice(), productService.getPrice(1L, 5));

        verify(batchRepository, times(0)).saveAll(any());
    }

    @Test
    void testGetPrice3() {
        List<Batch> batches = setBatches();
        doNothing().when(batchService).generateStockLog(anyLong(), anyLong(), anyString(), anyInt(), anyInt());
        assertThrows(IllegalArgumentException.class, () -> productService.getPrice(1L, 6));

        verify(batchRepository, times(0)).saveAll(any());
    }


}