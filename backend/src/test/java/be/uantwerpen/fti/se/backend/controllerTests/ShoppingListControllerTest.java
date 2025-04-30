package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.ShoppingList;
import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import be.uantwerpen.fti.se.backend.model.products.dto.ShoppingListDTO;
import be.uantwerpen.fti.se.backend.model.products.dto.ThirdPartyProductDTO;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.ProductRepository;
import be.uantwerpen.fti.se.backend.service.DatabaseLoaderDev;
import be.uantwerpen.fti.se.backend.service.ShoppingListService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class ShoppingListControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ShoppingListService shoppingListService;
    @MockBean
    private ProductRepository productRepository;
    @MockBean
    private DatabaseLoaderDev db;

    @MockBean
    private GroupRepository groupRepository;

    private User user;


    @BeforeEach
    void setup() throws ServletException, IOException {
        // Create test user
        user = new User();
        user.setId(1L);
        user.setFirstName("Test");
        user.setLastName("User");

        clearInvocations(productRepository);
    }

    @Test
    public void testGet() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("buy_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(shoppingListService.getOrCreateShoppingList(user.getId())).thenReturn(getShoppingDTO());

        mockMvc.perform(get("/shopping-list/"+user.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products[0].product.name").value("Test1"))
                .andExpect(jsonPath("$.id").value(getShoppingDTO().getId()));
        verify(shoppingListService, times(1)).getOrCreateShoppingList(user.getId());
    }

    @Test
    public void testAdd() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("buy_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(post("/shopping-list/add/"+user.getId()+"/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        verify(shoppingListService, times(1)).addProductToShoppingList(user.getId(), 1L);
    }

    @Test
    public void testRemoveProduct() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("buy_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(delete("/shopping-list/remove/"+user.getId()+"/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        verify(shoppingListService, times(1)).removeProductFromShoppingList(user.getId(), 1L);
    }

    @Test
    public void testDeleteProduct() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("buy_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(delete("/shopping-list/delete/"+user.getId()+"/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        verify(shoppingListService, times(1)).deleteProductFromShoppingList(user.getId(), 1L);
    }

    @Test
    public void testCheckout() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("buy_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(post("/shopping-list/checkout/"+user.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        verify(shoppingListService, times(1)).checkout(user.getId());
    }

    @Test
    public void testGetUsersShoppingLists() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_shopping_list"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User u1 = new User();
        User u2 = new User();
        Group users = new Group();
        users.setUsers(List.of(u1, u2));
        when(groupRepository.findByName("Users")).thenReturn(Optional.of(users));

        mockMvc.perform(get("/shopping-list").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    public void testAddThirdPartyProd() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_shopping_list"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        ThirdPartyProductDTO newProd = new ThirdPartyProductDTO("Test", "", 5f);
        Product prod = new Product(newProd);
        prod.setId(1L);
        when(productRepository.save(any(Product.class))).thenReturn(prod);

        mockMvc.perform(post("/shopping-list/thirdParty/"+user.getId()).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newProd)))
                .andExpect(status().isOk());

        verify(productRepository, times(1)).save(any(Product.class));
        verify(shoppingListService, times(1)).addProductToShoppingList(user.getId(), prod.getId());
    }

    private ShoppingListDTO getShoppingDTO()
    {
        ShoppingList shoppingList = new ShoppingList(user);
        shoppingList.setId(1L);
        ShoppingListProduct product1 = new ShoppingListProduct(shoppingList,new Product("Test1", ""));
        ShoppingListProduct product2 = new ShoppingListProduct(shoppingList,new Product("Test2", ""));
        shoppingList.setProducts(List.of(product1, product2));
        return new ShoppingListDTO(shoppingList.getProducts(), shoppingList.getId());
    }
}
