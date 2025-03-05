package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.Batch;
import be.uantwerpen.fti.se.backend.model.Product;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.BatchRepository;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DatabaseLoader {
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BatchRepository batchRepository;

    public DatabaseLoader(UserRepository userRepository, ProductRepository productRepository, BatchRepository batchRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.batchRepository = batchRepository;
    }

    @PostConstruct
    private void initDatabase() {
        // Add users
        User u1 = new User("john.doe@uantwerpen.be", passwordEncoder.encode("password"), "John", "Doe");
        userRepository.save(u1);
        User u2 = new User("dieter.balemans@uantwerpen.be", passwordEncoder.encode("password"), "Dieter", "Balemans");
        userRepository.save(u2);

        // Add products
        Product p1 = new Product("Laptop", "Powerful gaming laptop", 1299.99);
        Product p2 = new Product("Smartphone", "Latest model with AMOLED display", 899.99);
        Product p3 = new Product("Wireless Headphones", "Noise cancelling over-ear headphones", 199.99);
        productRepository.save(p1);
        productRepository.save(p2);
        productRepository.save(p3);

        // Add batches for products
        Batch b1 = new Batch(p1, 50, 1200.00, LocalDateTime.now().minusDays(10));
        Batch b2 = new Batch(p2, 100, 850.00, LocalDateTime.now().minusDays(5));
        Batch b3 = new Batch(p3, 75, 180.00, LocalDateTime.now().minusDays(2));
        batchRepository.save(b1);
        batchRepository.save(b2);
        batchRepository.save(b3);
    }
}