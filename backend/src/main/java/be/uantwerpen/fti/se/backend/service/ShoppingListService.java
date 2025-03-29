package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.ShoppingList;
import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import be.uantwerpen.fti.se.backend.model.products.dto.ShoppingListDTO;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import be.uantwerpen.fti.se.backend.repository.ShoppingListProductRepository;
import be.uantwerpen.fti.se.backend.repository.ShoppingListRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class ShoppingListService {
    @Autowired
    private ShoppingListRepository shoppingListRepository;
    @Autowired
    private ShoppingListProductRepository shoppingListProductRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private UserRepository userRepository;

    public ShoppingListDTO getOrCreateShoppingList(Long userId)
    {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        ShoppingList shoppingList = shoppingListRepository.findByUserId(userId)
                .orElseGet(() ->
                {
                    ShoppingList newList = new ShoppingList(user);
                    return shoppingListRepository.save(newList);
                });
        return new ShoppingListDTO(shoppingList.getProducts(), shoppingList.getId());
    }

    public void addProductToShoppingList(Long userId, Long productId)
    {
        ShoppingListDTO dto = getOrCreateShoppingList(userId);
        ShoppingList shoppingList = shoppingListRepository.findById(dto.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shopping list not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Optional<ShoppingListProduct> existingProduct = shoppingList.getProducts().stream()
                .filter(p -> p.getProduct().getId().equals(productId))
                .findFirst();

        ShoppingListProduct shoppingListProduct;
        if (existingProduct.isPresent())
        {
            shoppingListProduct = existingProduct.get();
            shoppingListProduct.setQuantity(shoppingListProduct.getQuantity() + 1);
        }
        else shoppingListProduct = new ShoppingListProduct(shoppingList, product);

        shoppingListProductRepository.save(shoppingListProduct);
    }

    public void removeProductFromShoppingList(Long userId, Long productId)
    {
        ShoppingListDTO dto = getOrCreateShoppingList(userId);
        ShoppingList shoppingList = shoppingListRepository.findById(dto.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shopping list not found"));

        Optional<ShoppingListProduct> existingProduct = shoppingList.getProducts().stream()
                .filter(p -> p.getId().equals(productId))
                .findFirst();

        if (existingProduct.isPresent()) {
            ShoppingListProduct shoppingListProduct = existingProduct.get();
            if (shoppingListProduct.getQuantity() > 1)
            {
                shoppingListProduct.setQuantity(shoppingListProduct.getQuantity() - 1);
                shoppingListProductRepository.save(shoppingListProduct);
            }
            else
            {
                shoppingList.getProducts().remove(shoppingListProduct);
                shoppingListProductRepository.delete(shoppingListProduct);
            }
        }
        else throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found in shopping list");

    }

    public void removeAll() {
        shoppingListProductRepository.deleteAll();
    }
}

