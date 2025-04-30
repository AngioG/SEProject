package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.ShoppingList;
import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import be.uantwerpen.fti.se.backend.model.products.dto.ShoppingListDTO;
import be.uantwerpen.fti.se.backend.model.products.dto.ThirdPartyProductDTO;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import be.uantwerpen.fti.se.backend.repository.ShoppingListProductRepository;
import be.uantwerpen.fti.se.backend.repository.ShoppingListRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.PayPalService;
import be.uantwerpen.fti.se.backend.service.ProductService;
import be.uantwerpen.fti.se.backend.service.ShoppingListService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class ShoppingListTests {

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
    private ProductService productService;

    @Mock
    private PayPalService payPalService;

    @Mock
    private UserRepository userRepository;

    @BeforeEach
    void setup() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setImagineCoinBalance(100.0);

        testShoppingList = new ShoppingList(testUser);
        testShoppingList.setId(1L);
        testShoppingList.setProducts(new ArrayList<>());

        testProduct = new Product();
        testProduct.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    }

    @Test
    void testNewListCreated() {
        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(shoppingListRepository.save(any())).thenReturn(testShoppingList);

        ShoppingListDTO dto = shoppingListService.getOrCreateShoppingList(1L);

        assertNotNull(dto);
        assertEquals(1L, dto.getId());
        verify(shoppingListRepository, times(1)).save(any());
    }

    @Test
    void testExistingList() {
        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));

        ShoppingListDTO dto = shoppingListService.getOrCreateShoppingList(1L);

        assertNotNull(dto);
        assertEquals(1L, dto.getId());
        verify(shoppingListRepository, never()).save(any());
    }

    @Test
    void testAddNewProduct() {
        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        shoppingListService.addProductToShoppingList(1L, 1L);

        verify(shoppingListProductRepository, times(1)).save(argThat(savedProduct ->
                savedProduct.getProduct().getId().equals(1L)
                        && savedProduct.getQuantity() == 1
        ));
    }

    @Test
    void testAddExistingProduct() {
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
    void testRemoveProduct() {
        ShoppingListProduct shoppingListProduct = addProduct(testProduct, 2);

        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListProductRepository.save(any())).thenReturn(shoppingListProduct);

        shoppingListService.removeProductFromShoppingList(1L, 10L);

        assertEquals(1, shoppingListProduct.getQuantity());
        verify(shoppingListProductRepository, times(1)).save(any());
    }

    @Test
    void testDeleteProduct() {
        ShoppingListProduct shoppingListProduct = addProduct(testProduct, 2);

        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListProductRepository.save(any())).thenReturn(shoppingListProduct);

        shoppingListService.deleteProductFromShoppingList(1L, 10L);

        assertEquals(0, testShoppingList.getProducts().size());
        verify(shoppingListProductRepository, times(1)).delete(any());
    }

    @Test
    void testDeleteThirdPartyProduct() {
        ShoppingListProduct shoppingListProduct = addProduct(new Product(new ThirdPartyProductDTO("Name", "Anything", 10.00f)), 15);

        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListProductRepository.save(any())).thenReturn(shoppingListProduct);

        shoppingListService.deleteProductFromShoppingList(1L, 10L);

        assertEquals(0, testShoppingList.getProducts().size());
        verify(productRepository, times(1)).delete(any());
        verify(shoppingListProductRepository, times(1)).delete(any());
    }

    @Test
    void testRemoveLastProduct() {
        ShoppingListProduct shoppingListProduct = addProduct(testProduct, 1);

        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));

        shoppingListService.removeProductFromShoppingList(1L, 10L);

        assertFalse(testShoppingList.getProducts().contains(shoppingListProduct));
        verify(shoppingListProductRepository, times(1)).delete(any());
    }

    @Test
    void testRemoveLastThirdPartyProduct() {
        ShoppingListProduct shoppingListProduct = addProduct(new Product(new ThirdPartyProductDTO("Name", "Anything", 10.00f)), 1);

        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));

        shoppingListService.removeProductFromShoppingList(1L, 10L);

        assertFalse(testShoppingList.getProducts().contains(shoppingListProduct));
        verify(productRepository, times(1)).delete(any());
        verify(shoppingListProductRepository, times(1)).delete(any());
    }

    private ShoppingListProduct addProduct(Product product, int quantity) {
        ShoppingListProduct shoppingListProduct = new ShoppingListProduct(testShoppingList, product);
        shoppingListProduct.setId(10L);
        shoppingListProduct.setQuantity(quantity);
        testShoppingList.getProducts().add(shoppingListProduct);

        return shoppingListProduct;
    }

    @Test
    void testCheckout() {
        when(payPalService.getConversionRate()).thenReturn(1d);
        // Setup: list with one product, user with enough balance
        int quantity = 2;
        ShoppingListProduct item = addProduct(testProduct, quantity);
        Product thirdParty = new Product(new ThirdPartyProductDTO("Name", "Anything", 10.00f));
        thirdParty.setId(2L);
        ShoppingListProduct item2 = addProduct(thirdParty, quantity);


        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));
        when(productService.getPrice(testProduct.getId(), quantity)).thenReturn(30.0);
        when(productService.getPrice(thirdParty.getId(), quantity)).thenReturn(20.0);

        testUser.setImagineCoinBalance(50.0);

        shoppingListService.checkout(1L);

        assertEquals(0.0, testUser.getImagineCoinBalance(), 0.01);
        verify(shoppingListProductRepository, times(1)).delete(item);
        verify(shoppingListRepository, times(1)).save(testShoppingList);
        verify(productRepository, times(1)).delete(any());
    }

    @Test
    void testCheckout_Poor() {
        when(payPalService.getConversionRate()).thenReturn(1d);
        // Setup: list with one product, user with enough balance
        int quantity = 2;
        ShoppingListProduct item = addProduct(testProduct, quantity);


        when(shoppingListRepository.findByUserId(1L)).thenReturn(Optional.of(testShoppingList));
        when(shoppingListRepository.findById(1L)).thenReturn(Optional.of(testShoppingList));
        when(productService.getPrice(testProduct.getId(), quantity)).thenReturn(40.0);

        testUser.setImagineCoinBalance(30.0);

        assertThrows(ResponseStatusException.class, () -> { shoppingListService.checkout(1L);});

        assertEquals(30.0, testUser.getImagineCoinBalance(), 0.01);
        verify(shoppingListProductRepository, times(0)).delete(item);
        verify(shoppingListRepository, times(0)).save(testShoppingList);
        verify(productRepository, times(0)).delete(any());
    }
}