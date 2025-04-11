package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.controller.BatchController;
import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.service.BatchService;
import be.uantwerpen.fti.se.backend.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = BatchController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "be\\.uantwerpen\\.fti\\.se\\.backend\\.security\\..*"
        )
)
@AutoConfigureMockMvc(addFilters = false)
class BatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BatchService batchService;

    @MockBean
    private ProductService productService;

    @Test
    void testGetBatchesByProduct() throws Exception {
        Product product = new Product("TestProduct", "TestDesc");

        Batch batch = new Batch();
        batch.setId(1L);
        batch.setQuantity(10);
        batch.setPurchasePrice(2.99);
        batch.setProduct(product);

        when(batchService.getBatchesByProductId(1L)).thenReturn(List.of(batch));

        mockMvc.perform(get("/api/batches/product/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].quantity").value(10))
                .andExpect(jsonPath("$[0].purchasePrice").value(2.99));
    }
}