package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import org.springframework.data.repository.CrudRepository;

public interface ShoppingListProductRepository extends CrudRepository<ShoppingListProduct, Long> {
}
