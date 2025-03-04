package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}