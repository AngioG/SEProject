package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.products.dto.ShoppingListDTO;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserShoppingDTO;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.ShoppingListService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/shopping-list")
public class ShoppingListController
{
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

    @DeleteMapping("/removeAll")
    public void removeAllProducts() {
        logger.info("DELETE: /shopping-list/removeALl");
        shoppingListService.removeAll();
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

