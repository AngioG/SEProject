package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.dto.ShoppingListDTO;
import be.uantwerpen.fti.se.backend.model.products.dto.ThirdPartyProductDTO;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserShoppingDTO;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.ShoppingListService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/shopping-list")
public class ShoppingListController {

    @Autowired
    private ShoppingListService shoppingListService;

    Logger logger = LoggerFactory.getLogger(ShoppingListController.class);
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private ProductRepository productRepository;

    @GetMapping("{id}")
    @PreAuthorize("hasAuthority('buy_products')")
    public ShoppingListDTO getShoppingList(@PathVariable Long id) {
        return shoppingListService.getOrCreateShoppingList(id);
    }

    @PostMapping("/add/{id}/{productId}")
    @PreAuthorize("hasAuthority('buy_products')")
    public void addProduct(@PathVariable Long id, @PathVariable Long productId) {
        shoppingListService.addProductToShoppingList(id, productId);
    }

    @DeleteMapping("/remove/{id}/{shoppingListProductId}")
    @PreAuthorize("hasAuthority('buy_products')")
    public void removeProduct(@PathVariable Long id, @PathVariable Long shoppingListProductId) {
        shoppingListService.removeProductFromShoppingList(id, shoppingListProductId);
    }

    @DeleteMapping("/delete/{id}/{shoppingListProductId}")
    @PreAuthorize("hasAuthority('buy_products')")
    public void deleteProduct(@PathVariable Long id, @PathVariable Long shoppingListProductId) {
        logger.info("DELETE: /shopping-list/delete/" + id + "/" + shoppingListProductId);
        shoppingListService.deleteProductFromShoppingList(id, shoppingListProductId);
    }

    /**
     * Performs a transactional checkout for the given user.
     * Deducts ImagineCoins and clears the shopping list in one atomic operation.
     */
    @PostMapping("/checkout/{userId}")
    public ResponseEntity<?> checkout(@PathVariable Long userId) {
        logger.info("POST: /checkout/{userId}");
        try {
            shoppingListService.checkout(userId);
            return ResponseEntity.ok("Checkout completed successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public List<UserShoppingDTO> getShoppingLists() {
        logger.info("GET: /shopping-list");
        List<UserShoppingDTO> result = new ArrayList<>();
        Group users = groupRepository.findByName("Users").orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Users group no longer exists"));
        for (User user : users.getUsers()) {
            result.add(new UserShoppingDTO(user));
        }

        return result;
    }

    @PostMapping("/thirdParty/{userId}")
    @PreAuthorize("hasAuthority('manage_shopping_list')")
    public void addThirdPartyProduct(@PathVariable Long userId, @RequestBody ThirdPartyProductDTO prod) {
        logger.info("POST: /shopping-list/third-party/"+userId);
        Product product = new Product(prod);
        product = productRepository.save(product);
        shoppingListService.addProductToShoppingList(userId, product.getId());
    }
}