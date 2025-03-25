package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.products.ShoppingList;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface ShoppingListRepository extends CrudRepository<ShoppingList, Long> {
    Optional<ShoppingList> findByUserId(Long userId);
}