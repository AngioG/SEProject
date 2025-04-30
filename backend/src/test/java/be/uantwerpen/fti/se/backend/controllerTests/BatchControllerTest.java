package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.dto.BatchRequest;
import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.service.BatchService;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class BatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BatchService batchService;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    private User user;
    private Product product;
    private Batch batch;

    @BeforeEach
    void setup() throws ServletException, IOException {
        product = new Product("TestProduct", "TestDesc");
        product.setId(1L);

        batch = new Batch();
        batch.setId(1L);
        batch.setQuantity(10);
        batch.setPurchasePrice(2.99);
        batch.setProduct(product);

        // Create test user
        user = new User();
        user.setId(1L);
        user.setFirstName("Test");
        user.setLastName("User");

        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_batches"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

    }

    @Test
    void testGetBatchesByProduct() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(batchService.getBatchesByProductId(1L)).thenReturn(List.of(batch));

        mockMvc.perform(get("/api/batches/product/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].quantity").value(10))
                .andExpect(jsonPath("$[0].purchasePrice").value(2.99));
    }

    @Test
    void testGetNoBatches() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(batchService.getBatchesByProductId(1L)).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/batches/product/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateBatch() throws Exception {
        when(productService.getProductById(1L)).thenReturn(product);
        when(batchService.createBatch(any())).thenReturn(batch);

        mockMvc.perform(post("/api/batches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BatchRequest(1L, batch.getQuantity(),batch.getPurchasePrice()))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(batch.getQuantity()))
                .andExpect(jsonPath("$.purchasePrice").value(batch.getPurchasePrice()));

        mockMvc.perform(post("/api/batches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BatchRequest(1L, -1,batch.getPurchasePrice()))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/batches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BatchRequest(1L, batch.getQuantity(), -1))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testNotExistingProduct() throws Exception {
        when(productService.getProductById(1L)).thenReturn(null);

        mockMvc.perform(post("/api/batches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BatchRequest(1L, batch.getQuantity(),batch.getPurchasePrice()))))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteBatch() throws Exception {
        when(batchService.getBatchById(batch.getId())).thenReturn(batch);

        mockMvc.perform(delete("/api/batches/"+batch.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(batchService, times(1)).deleteBatch(batch.getId());
    }

    @Test
    void testDeleteBatchError() throws Exception {
        when(batchService.getBatchById(batch.getId())).thenReturn(batch);
        doThrow(new IllegalArgumentException()).when(batchService).deleteBatch(batch.getId());

        mockMvc.perform(delete("/api/batches/"+batch.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(batchService, times(1)).deleteBatch(batch.getId());
    }

    @Test
    void testWithdraw() throws Exception {
        when(batchService.withdrawFromStock(product.getId(), 5)).thenReturn(batch);

        mockMvc.perform(put("/api/batches/withdraw/"+product.getId()).accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("quantity", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(batch.getQuantity()))
                .andExpect(jsonPath("$.purchasePrice").value(batch.getPurchasePrice()));

        verify(batchService, times(1)).withdrawFromStock(product.getId(), 5);
    }

    @Test
    void testWithdrawError() throws Exception {
        doThrow(new IllegalArgumentException()).when(batchService).withdrawFromStock(batch.getId(), 15);

        mockMvc.perform(put("/api/batches/withdraw/"+batch.getId()).accept(MediaType.APPLICATION_JSON)
                .param("quantity", "15"))
                .andExpect(status().isBadRequest());

        verify(batchService, times(1)).withdrawFromStock(batch.getId(), 15);
    }

    @Test
    public void testUpdateBatch() throws Exception {
        when(batchService.getBatchById(batch.getId())).thenReturn(batch);
        Batch batch2 = new Batch(product, 8, 4f, LocalDateTime.now());

        mockMvc.perform(put("/api/batches/"+batch.getId()).accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BatchRequest(batch2.getId(), batch2.getQuantity(), batch2.getPurchasePrice()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(batch.getQuantity()))
                .andExpect(jsonPath("$.purchasePrice").value(batch.getPurchasePrice()));

        verify(batchService, times(1)).createBatch(batch);
    }

    @Test
    public void testUpdateBatchNotFound() throws Exception {
        when(batchService.getBatchById(batch.getId())).thenThrow(new IllegalArgumentException());
        Batch batch2 = new Batch(product, 8, 4f, LocalDateTime.now());

        mockMvc.perform(put("/api/batches/"+batch.getId()).accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BatchRequest(batch2.getId(), batch2.getQuantity(), batch2.getPurchasePrice()))))
                .andExpect(status().isNotFound());

        verify(batchService, times(0)).createBatch(batch);
    }
    @Test
    public void testUpdateBatchBadRequest() throws Exception {
        when(batchService.getBatchById(batch.getId())).thenReturn(batch);
        doThrow(new IllegalArgumentException()).when(batchService).createBatch(batch);
        Batch batch2 = new Batch(product, 8, 4f, LocalDateTime.now());

        mockMvc.perform(put("/api/batches/"+batch.getId()).accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BatchRequest(batch2.getId(), batch2.getQuantity(), batch2.getPurchasePrice()))))
                .andExpect(status().isNotFound());

        verify(batchService, times(1)).createBatch(batch);
    }


}