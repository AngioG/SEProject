package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.ShoppingList;
import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import be.uantwerpen.fti.se.backend.model.products.dto.ShoppingListDTO;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import be.uantwerpen.fti.se.backend.repository.ShoppingListProductRepository;
import be.uantwerpen.fti.se.backend.repository.ShoppingListRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.ShoppingListService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class ShoppingListTests
{
    private User testUser;
    private ShoppingList testShoppingList;
    private Product testProduct;

    @Mock
    private ShoppingListRepository shoppingListRepository;
    @InjectMocks
    private ShoppingListService shoppingListService;
    @Mock
    private ShoppingListProductRepository shoppingListProductRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private UserRepository userRepository;

    @BeforeEach
    void setup()
    {
        testUser = new User();
        testUser.setId(1L);

        testShoppingList = new ShoppingList(testUser);
        testShoppingList.setId(1L);
        testShoppingList.setProducts(new ArrayList<>());

        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setPrice(10.0);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    }

    @Test
    void testNewListCreated()
    {
        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(shoppingListRepository.save(any())).thenReturn(testShoppingList);

        ShoppingListDTO dto = shoppingListService.getOrCreateShoppingList(1L);

        assertNotNull(dto);
        assertEquals(1L, dto.getId());
        // save() should be called once
        verify(shoppingListRepository, times(1)).save(any());

    }

    @Test
    void testExistingList()
    {
        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));

        ShoppingListDTO dto = shoppingListService.getOrCreateShoppingList(1L);

        assertNotNull(dto);
        assertEquals(1L, dto.getId());
        // save() should never be called
        verify(shoppingListRepository, never()).save(any());
    }

    @Test
    void testAddNewProduct()
    {
        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        shoppingListService.addProductToShoppingList(1L, 1L);

        verify(shoppingListProductRepository, times(1)).save(argThat(savedProduct ->
                // Check if the correct product has been added
                savedProduct.getProduct().getId().equals(1L)
                // Check if the quantity is one
                && savedProduct.getQuantity() == 1
                ));
    }

    @Test
    void testAddExistingProduct()
    {
        // Create existing product
        ShoppingListProduct existingProduct = new ShoppingListProduct(testShoppingList, testProduct);
        existingProduct.setQuantity(2);
        testShoppingList.getProducts().add(existingProduct);

        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        shoppingListService.addProductToShoppingList(1L, 1L);

        assertEquals(3, existingProduct.getQuantity());
        verify(shoppingListProductRepository, times(1)).save(existingProduct);
    }

    @Test
    void testRemoveProduct()
    {
        ShoppingListProduct shoppingListProduct = new ShoppingListProduct(testShoppingList, testProduct);
        shoppingListProduct.setId(10L);
        shoppingListProduct.setQuantity(2);
        testShoppingList.getProducts().add(shoppingListProduct);

        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListProductRepository.save(any())).thenReturn(shoppingListProduct);

        shoppingListService.removeProductFromShoppingList(1L, 10L);

        assertEquals(1, shoppingListProduct.getQuantity());
        verify(shoppingListProductRepository, times(1)).save(any());

    }

    @Test
    void testRemoveLastProduct()
    {
        ShoppingListProduct shoppingListProduct = new ShoppingListProduct(testShoppingList, testProduct);
        shoppingListProduct.setId(10L);
        shoppingListProduct.setQuantity(1);
        testShoppingList.getProducts().add(shoppingListProduct);

        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));

        shoppingListService.removeProductFromShoppingList(1L, 10L);

        assertFalse(testShoppingList.getProducts().contains(shoppingListProduct));
        verify(shoppingListProductRepository, times(1)).delete(any());

    }
}
