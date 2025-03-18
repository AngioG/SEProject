package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.ShoppingList;
import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import be.uantwerpen.fti.se.backend.repository.ShoppingListProductRepository;
import be.uantwerpen.fti.se.backend.repository.ShoppingListRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class ShoppingListService {
    private final ShoppingListRepository shoppingListRepository;
    private final ShoppingListProductRepository shoppingListProductRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ShoppingListService(ShoppingListRepository shoppingListRepository,
                               ShoppingListProductRepository shoppingListProductRepository,
                               ProductRepository productRepository,
                               UserRepository userRepository) {
        this.shoppingListRepository = shoppingListRepository;
        this.shoppingListProductRepository = shoppingListProductRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public ShoppingList getOrCreateShoppingList(Long userId) {
        return shoppingListRepository.findByUserId(userId)
                .orElseGet(() -> {
                    ShoppingList newList = new ShoppingList();
                    newList.setUser(userRepository.findById(userId).orElseThrow());
                    return shoppingListRepository.save(newList);
                });
    }

    public void addProductToShoppingList(Long userId, Long productId) {
        ShoppingList shoppingList = getOrCreateShoppingList(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        ShoppingListProduct shoppingListProduct = new ShoppingListProduct();
        shoppingListProduct.setShoppingList(shoppingList);
        shoppingListProduct.setProduct(product);
        shoppingListProductRepository.save(shoppingListProduct);
    }

    public void removeProductFromShoppingList(Long shoppingListProductId) {
        shoppingListProductRepository.deleteById(shoppingListProductId);
    }
}

