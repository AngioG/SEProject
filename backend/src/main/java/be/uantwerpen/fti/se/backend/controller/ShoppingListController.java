package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import be.uantwerpen.fti.se.backend.service.ShoppingListService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/shopping-list")
public class ShoppingListController {
    private final ShoppingListService shoppingListService;

    public ShoppingListController(ShoppingListService shoppingListService) {
        this.shoppingListService = shoppingListService;
    }

    @GetMapping
    public List<ShoppingListProduct> getShoppingList(@RequestParam Long userId) {
        return shoppingListService.getOrCreateShoppingList(userId).getProducts();
    }

    @PostMapping("/add")
    public void addProduct(@RequestParam Long userId, @RequestParam Long productId) {
        shoppingListService.addProductToShoppingList(userId, productId);
    }

    @DeleteMapping("/remove/{shoppingListProductId}")
    public void removeProduct(@PathVariable Long shoppingListProductId) {
        shoppingListService.removeProductFromShoppingList(shoppingListProductId);
    }
}

