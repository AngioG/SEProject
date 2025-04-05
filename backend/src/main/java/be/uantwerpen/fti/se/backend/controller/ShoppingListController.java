package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.products.dto.ShoppingListDTO;
import be.uantwerpen.fti.se.backend.service.ShoppingListService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/shopping-list")
public class ShoppingListController
{
    @Autowired
    private ShoppingListService shoppingListService;

    Logger logger = LoggerFactory.getLogger(ShoppingListController.class);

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

    @DeleteMapping("/removeAll")
    @PreAuthorize("hasAuthority('buy_products')")
    public void removeAllProducts() {
        logger.info("DELETE: /shopping-list/removeALl");
        shoppingListService.removeAll();
    }
}

