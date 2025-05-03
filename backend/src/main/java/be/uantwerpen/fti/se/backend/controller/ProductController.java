package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.dto.ProductDTO;
import be.uantwerpen.fti.se.backend.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    Logger logger = LoggerFactory.getLogger(ProductController.class);

    @GetMapping
    @PreAuthorize("hasAuthority('see_products')")
    public List<Product> getAllProducts() {
        return productService.getAllProducts().stream()
                .filter(product -> !product.isThirdParty()).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_products')")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return product != null && !product.isThirdParty() ? ResponseEntity.ok(new ProductDTO(product)) : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('manage_products')")
    public ResponseEntity<Product> createProduct(@RequestPart("product") Product product, @RequestPart(value = "image", required = false) MultipartFile imageFile) throws IOException {
        return new ResponseEntity<>(productService.createProduct(product, imageFile), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_products')")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestPart("product") Product product, @RequestPart(value = "image", required = false) MultipartFile imageFile) throws IOException {
        Product updatedProduct = productService.updateProduct(id, product, imageFile);
        return updatedProduct != null ? ResponseEntity.ok(updatedProduct) : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_products')")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        boolean deleted = productService.deleteProduct(id);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping("/{id}/price")
    public ResponseEntity<Double> getProductPrice(@PathVariable Long id) {
        double price = productService.getCurrentPrice(id);
        return ResponseEntity.ok(price);
    }

    @PostMapping("/{id}/purchase")
    @PreAuthorize("hasAuthority('buy_products')")
    public ResponseEntity<Double> purchaseProduct(@PathVariable Long id, @RequestParam int quantity) {
        logger.info("POST: /"+id+"/purchase");
        double totalPrice = productService.processPurchase(id, quantity);
        return ResponseEntity.ok(totalPrice);
    }

    @GetMapping("/{id}/batches")
    @PreAuthorize("hasAuthority('manage_products')")
    public ResponseEntity<List<Batch>> getProductBatches(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(product.getBatches());
    }

    @DeleteMapping("/{id}/batches/empty")
    @PreAuthorize("hasAuthority('manage_products')")
    public ResponseEntity<?> deleteEmptyBatches(@PathVariable Long id) {
        productService.deleteEmptyBatches(id);
        return ResponseEntity.ok().build();
    }
}