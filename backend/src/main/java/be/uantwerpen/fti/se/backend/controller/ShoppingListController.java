package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.products.dto.ShoppingListDTO;
import be.uantwerpen.fti.se.backend.service.ShoppingListService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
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

    @GetMapping("{id}")
    public ShoppingListDTO getShoppingList(@PathVariable Long id) {
        return shoppingListService.getOrCreateShoppingList(id);
    }

    @PostMapping("/add/{id}/{productId}")
    public void addProduct(@PathVariable Long id, @PathVariable Long productId) {
        shoppingListService.addProductToShoppingList(id, productId);
    }

    @DeleteMapping("/remove/{id}/{shoppingListProductId}")
    public void removeProduct(@PathVariable Long id, @PathVariable Long shoppingListProductId) {
        shoppingListService.removeProductFromShoppingList(id, shoppingListProductId);
    }

    /**
     * Performs a transactional checkout for the given user.
     * Deducts ImagineCoins and clears the shopping list in one atomic operation.
     */
    @PostMapping("/checkout/{userId}")
    public ResponseEntity<?> checkout(@PathVariable Long userId, @RequestParam double total) {
        try {
            shoppingListService.checkout(userId, total);
            return ResponseEntity.ok("Checkout completed successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public List<UserShoppingDTO> getShoppingLists() {
        logger.info("GET: /shopping-list");
        List<UserShoppingDTO> result = new ArrayList<>();
        Group users = groupRepository.findByName("Users").orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Users group no longer exists"));
        for(User user : users.getUsers())
        {
            result.add(new UserShoppingDTO(user));
        }

        return result;
    }
}