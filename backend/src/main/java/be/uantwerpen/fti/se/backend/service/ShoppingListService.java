package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.ShoppingList;
import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import be.uantwerpen.fti.se.backend.model.products.dto.ShoppingListDTO;
import be.uantwerpen.fti.se.backend.model.purchases.Purchase;
import be.uantwerpen.fti.se.backend.model.purchases.PurchasedProduct;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import be.uantwerpen.fti.se.backend.repository.ShoppingListProductRepository;
import be.uantwerpen.fti.se.backend.repository.ShoppingListRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.MailService.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

    @Autowired
    private ProductService productService;

    @Autowired
    private MailService mailService;

    @Autowired
    private PayPalService payPalService;

    public ShoppingListDTO getOrCreateShoppingList(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        ShoppingList shoppingList = shoppingListRepository.findByUserId(userId)
                .orElseGet(() -> {
                    ShoppingList newList = new ShoppingList(user);
                    return shoppingListRepository.save(newList);
                });

        return new ShoppingListDTO(shoppingList.getProducts(), shoppingList.getId());
    }

    public void addProductToShoppingList(Long userId, Long productId) {
        ShoppingListDTO dto = getOrCreateShoppingList(userId);
        ShoppingList shoppingList = shoppingListRepository.findById(dto.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shopping list not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        Optional<ShoppingListProduct> existingProduct = shoppingList.getProducts().stream()
                .filter(p -> p.getProduct().getId().equals(productId))
                .findFirst();

        ShoppingListProduct shoppingListProduct;
        if (existingProduct.isPresent()) {
            shoppingListProduct = existingProduct.get();
            shoppingListProduct.setQuantity(shoppingListProduct.getQuantity() + 1);
        } else {
            shoppingListProduct = new ShoppingListProduct(shoppingList, product);
        }

        shoppingListProductRepository.save(shoppingListProduct);
    }

    public void removeProductFromShoppingList(Long userId, Long productId) {
        ShoppingListDTO dto = getOrCreateShoppingList(userId);
        ShoppingList shoppingList = shoppingListRepository.findById(dto.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shopping list not found"));

        Optional<ShoppingListProduct> existingProduct = shoppingList.getProducts().stream()
                .filter(p -> p.getId().equals(productId))
                .findFirst();

        if (existingProduct.isPresent()) {
            ShoppingListProduct shoppingListProduct = existingProduct.get();
            if (shoppingListProduct.getQuantity() > 1) {
                shoppingListProduct.setQuantity(shoppingListProduct.getQuantity() - 1);
                shoppingListProductRepository.save(shoppingListProduct);
            } else {
                shoppingList.getProducts().remove(shoppingListProduct);
                shoppingListProductRepository.delete(shoppingListProduct);
                if(shoppingListProduct.getProduct().isThirdParty())
                    productRepository.delete(shoppingListProduct.getProduct());
            }
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found in shopping list");
        }
    }

    public void deleteProductFromShoppingList(Long userId, Long productId) {
        ShoppingListDTO dto = getOrCreateShoppingList(userId);
        ShoppingList shoppingList = shoppingListRepository.findById(dto.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shopping list not found"));

        Optional<ShoppingListProduct> existingProduct = shoppingList.getProducts().stream()
                .filter(p -> p.getId().equals(productId))
                .findFirst();

        if (existingProduct.isPresent()) {
            ShoppingListProduct shoppingListProduct = existingProduct.get();
            shoppingList.getProducts().remove(shoppingListProduct);
            shoppingListProductRepository.delete(shoppingListProduct);
            if(shoppingListProduct.getProduct().isThirdParty())
                productRepository.delete(shoppingListProduct.getProduct());
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found in shopping list");
        }
    }

    /**
     * Atomically completes the checkout process for a user:
     * - deducts the total cost from the user's ImagineCoin balance
     * - clears all items from the user's shopping list
     * - adds purchase to the purchase list of the user
     *
     * If any step fails, the transaction is rolled back to ensure consistency.
     */
    @Transactional
    public void checkout(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        ShoppingListDTO dto = getOrCreateShoppingList(userId);
        ShoppingList shoppingList = shoppingListRepository.findById(dto.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shopping list not found"));
        double totalAmount = 0;
        for (ShoppingListProduct product : shoppingList.getProducts()) {
            totalAmount += productService.getPrice(product.getProduct().getId(), product.getQuantity());
        }
        totalAmount = totalAmount * payPalService.getConversionRate();

        if (user.getImagineCoinBalance() < totalAmount) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }

        List<ShoppingListProduct> bought = new ArrayList<>();
        for (ShoppingListProduct product : shoppingList.getProducts()) {
            bought.add(product);
            shoppingListProductRepository.delete(product);
            if(product.getProduct().isThirdParty())
                productRepository.delete(product.getProduct());
        }

        user.setImagineCoinBalance(user.getImagineCoinBalance() - totalAmount);
        shoppingList.getProducts().clear();
        userRepository.save(user);
        shoppingListRepository.save(shoppingList);

        try{
            mailService.sendOrderEmail(user, bought, totalAmount);
        }
        catch(Exception e){

        }

        // Add the purchase to the users purchase list
        List<PurchasedProduct> purchasedProducts = new ArrayList<>();
        for (ShoppingListProduct p : bought) {
            PurchasedProduct purchasedProduct = new PurchasedProduct(p.getProduct().getName(),
                    p.getQuantity(),
                    productService.getCurrentPrice(p.getProduct().getId()));
            purchasedProducts.add(purchasedProduct);
        }
        Purchase purchase = new Purchase(purchasedProducts, totalAmount);
        purchase.setUser(user);
        user.addPurchase(purchase);
        userRepository.save(user);
    }
}