package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    private Product product;
    private User user;

    @BeforeEach
    void setup() throws ServletException, IOException {
        // Create test user
        user = new User();
        user.setId(1L);
        user.setFirstName("Test");
        user.setLastName("User");

        product = new Product();
        product.setId(1L);
        product.setName("Test");

        // Manually set authentication
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Test
    void testGetAllProducts() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Product p = new Product("Banana", "A sweet yellow fruit");
        p.setId(1L);

        when(productService.getAllProducts()).thenReturn(List.of(p));

        mockMvc.perform(get("/products").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Banana"))
                .andExpect(jsonPath("$[0].description").value("A sweet yellow fruit"));
    }

    @Test
    void testGetProductPrice() throws Exception {
        when(productService.getCurrentPrice(1L)).thenReturn(3.99);

        mockMvc.perform(get("/products/1/price"))
                .andExpect(status().isOk())
                .andExpect(content().string("3.99"));
    }

    @Test
    void testProductById() throws Exception {
        product.setThirdParty(false);
        when(productService.getProductById(1L)).thenReturn(product);

        mockMvc.perform(get("/products/"+product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(product.getName()));
    }

    @Test
    void testThirdPartyProductById() throws Exception {
        product.setThirdParty(true);
        when(productService.getProductById(1L)).thenReturn(product);

        mockMvc.perform(get("/products/"+product.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testProductByIdNotFound() throws Exception {
        product.setThirdParty(false);
        when(productService.getProductById(1L)).thenReturn(null);

        mockMvc.perform(get("/products/"+product.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testCreateProduct() throws Exception {
        when(productService.createProduct(any(), any())).thenReturn(product);

        MockMultipartFile metadata =
                new MockMultipartFile(
                        "product",
                        "product",
                        MediaType.APPLICATION_JSON_VALUE,
                        objectMapper.writeValueAsBytes(new Product()));


        mockMvc.perform(multipart("/products")
                        .file(metadata))
                .andExpect(status().isCreated());

        verify(productService, times(1)).createProduct(any(), any());
    }

    @Test
    public void testUpdateProduct() throws Exception {
        when(productService.updateProduct(eq(product.getId()), any(), any())).thenReturn(product);

        MockMultipartHttpServletRequestBuilder builder =
                MockMvcRequestBuilders.multipart("/products/"+product.getId());
        builder.with(new RequestPostProcessor() {
            @Override
            public MockHttpServletRequest postProcessRequest(MockHttpServletRequest request) {
                request.setMethod("PUT");
                return request;
            }
        });
        MockMultipartFile metadata =
                new MockMultipartFile(
                        "product",
                        "product",
                        MediaType.APPLICATION_JSON_VALUE,
                        objectMapper.writeValueAsBytes(new Product()));
        mockMvc.perform(builder.file(metadata))
                .andExpect(status().isOk());

        verify(productService, times(1)).updateProduct(eq(product.getId()), any(), any());
    }

    @Test
    public void testUpdateProductError() throws Exception {
        when(productService.updateProduct(eq(product.getId()), any(), any())).thenReturn(null);

        MockMultipartHttpServletRequestBuilder builder =
                MockMvcRequestBuilders.multipart("/products/"+product.getId());
        builder.with(new RequestPostProcessor() {
            @Override
            public MockHttpServletRequest postProcessRequest(MockHttpServletRequest request) {
                request.setMethod("PUT");
                return request;
            }
        });
        MockMultipartFile metadata =
                new MockMultipartFile(
                        "product",
                        "product",
                        MediaType.APPLICATION_JSON_VALUE,
                        objectMapper.writeValueAsBytes(new Product()));
        mockMvc.perform(builder.file(metadata))
                .andExpect(status().isNotFound());

        verify(productService, times(1)).updateProduct(eq(product.getId()), any(), any());
    }

    @Test
    void testDeleteProductById() throws Exception {
        when(productService.deleteProduct(1L)).thenReturn(true);
        when(productService.deleteProduct(2L)).thenReturn(false);

        mockMvc.perform(delete("/products/"+product.getId()))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/products/2"))
                .andExpect(status().isNotFound());

        verify(productService, times(1)).deleteProduct(eq(product.getId()));
        verify(productService, times(1)).deleteProduct(2L);
    }

    @Test
    void testPurchase() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("buy_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(productService.processPurchase(1L, 5)).thenReturn(5d);

        mockMvc.perform(post("/products/"+product.getId()+"/purchase")
                        .param("quantity", String.valueOf(5)))
                .andExpect(status().isOk())
                .andExpect(content().string("5.0"));

        verify(productService, times(1)).processPurchase(1L, 5);
    }

    @Test
    void tesGetBatches() throws Exception {
        product.setBatches(List.of(new Batch(product, 5, 5f, LocalDateTime.now())));
        when(productService.getProductById(1L)).thenReturn(product);

        mockMvc.perform(get("/products/"+product.getId()+"/batches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].quantity").value(5))
                .andExpect(jsonPath("$[0].purchasePrice").value(5f));

        verify(productService, times(1)).getProductById(eq(product.getId()));
    }

    @Test
    void testDeleteEmptyBatches() throws Exception {
        mockMvc.perform(delete("/products/"+product.getId()+"/batches/empty"))
                .andExpect(status().isOk());

        verify(productService, times(1)).deleteEmptyBatches(eq(product.getId()));
    }
}