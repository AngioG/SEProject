package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.products.ShoppingList;
import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import be.uantwerpen.fti.se.backend.model.products.dto.ShoppingListDTO;
import be.uantwerpen.fti.se.backend.service.ShoppingListService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/shopping-list")
public class ShoppingListController
{
    @Autowired
    private ShoppingListService shoppingListService;

    Logger logger = LoggerFactory.getLogger(ShoppingListController.class);

    @GetMapping
    public ShoppingListDTO getShoppingList() {
        return shoppingListService.getOrCreateShoppingList();
    }

    @PostMapping("/add/{productId}")
    public void addProduct(@PathVariable Long productId) {
        shoppingListService.addProductToShoppingList(productId);
    }

    @DeleteMapping("/remove/{shoppingListProductId}")
    public void removeProduct(@PathVariable Long shoppingListProductId) {
        shoppingListService.removeProductFromShoppingList(shoppingListProductId);
    }

    @DeleteMapping("/removeAll")
    public void removeAllProducts() {
        logger.info("DELETE: /shopping-list/removeALl");
        shoppingListService.removeAll();
    }
}

