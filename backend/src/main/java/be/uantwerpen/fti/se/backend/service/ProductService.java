package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.repository.BatchRepository;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BatchRepository batchRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + id));
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product newProduct) {
        Product existingProduct = getProductById(id);
        existingProduct.setName(newProduct.getName());
        existingProduct.setDescription(newProduct.getDescription());
        return productRepository.save(existingProduct);
    }

    public boolean deleteProduct(Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }

    //Get the price from the oldest batch avaiable
    public double getCurrentPrice(Long productId) {
        List<Batch> batches = batchRepository.findByProductIdOrderByPurchaseDateAsc(productId);
        return batches.isEmpty() ? 0.0 : batches.get(0).getPurchasePrice();
    }
}