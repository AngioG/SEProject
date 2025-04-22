package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.Tag;
import be.uantwerpen.fti.se.backend.repository.BatchRepository;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import be.uantwerpen.fti.se.backend.repository.TagRepository;
import be.uantwerpen.fti.se.backend.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.server.ResponseStatusException;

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

    @InjectMocks
    private ProductService productService;

    private Product existing;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        existing = new Product();
        existing.setId(1L);
        existing.setName("Product");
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
}